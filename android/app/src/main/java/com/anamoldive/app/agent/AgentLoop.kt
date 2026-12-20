package com.anamoldive.app.agent

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlin.math.min
import kotlin.random.Random

/** A redacted view of what's on screen. Never contains password/secret field contents. */
data class ScreenObservation(
    val packageName: String,
    val elements: List<UiElement>,
    val summary: String = ""
)

data class UiElement(
    val label: String,
    val className: String = "",
    val clickable: Boolean = false,
    val editable: Boolean = false,
    val isPassword: Boolean = false,
    val bounds: List<Int> = emptyList() // left, top, right, bottom
)

/** Actions the agent can take. */
sealed class AgentAction {
    data class Tap(val x: Int, val y: Int, val reason: String = "") : AgentAction()
    data class Type(val text: String, val reason: String = "") : AgentAction()
    data class Swipe(val startX: Int, val startY: Int, val endX: Int, val endY: Int, val reason: String = "") : AgentAction()
    data class OpenApp(val packageName: String) : AgentAction()
    data object GoBack : AgentAction()
    data class AskUser(val question: String) : AgentAction()
    data object Done : AgentAction()
}

enum class StepKind { OBSERVE, THINK, PLAN, ACT, VERIFY, INFO, ERROR }

data class AgentStep(
    val index: Int,
    val kind: StepKind,
    val message: String,
    val action: AgentAction? = null,
    val success: Boolean? = null,
    val ts: Long = System.currentTimeMillis()
)

/** Result of executing a single action on the device. */
data class ActionResult(val action: AgentAction, val success: Boolean, val message: String = "")

/** Abstraction over the real device controller (Accessibility/Shizuku/Demo). */
interface DeviceController {
    suspend fun observe(): ScreenObservation
    suspend fun perform(action: AgentAction): ActionResult
}

/** Pluggable brain that turns a goal + observation into actions. */
fun interface AgentPlanner {
    suspend fun plan(goal: String, observation: ScreenObservation, history: List<AgentStep>): List<AgentAction>
}

/**
 * Core agent loop: OBSERVE → THINK → PLAN → ACT → VERIFY.
 * - max-steps guard
 * - per-action retry with exponential backoff
 * - parallel batch actions (independent actions executed together)
 * - sensitive-action guard via [ConfirmationGuard]
 * - step log callback for UI
 */
class AgentLoop(
    private val controller: DeviceController,
    private val planner: AgentPlanner,
    private val guard: ConfirmationGuard = ConfirmationGuard(),
    private val maxSteps: Int = 20,
    private val maxRetries: Int = 2,
    private val onStep: (AgentStep) -> Unit = {}
) {
    @Volatile private var stopped = false

    fun stop() { stopped = true }

    suspend fun run(goal: String, confirm: suspend (AgentAction, String) -> Boolean = { _, _ -> false }): List<AgentStep> {
        val log = mutableListOf<AgentStep>()
        var index = 0
        fun emit(kind: StepKind, message: String, action: AgentAction? = null, success: Boolean? = null) {
            val step = AgentStep(index = index++, kind = kind, message = message, action = action, success = success)
            log += step
            onStep(step)
        }

        emit(StepKind.INFO, "Starting: ${goal.take(120)}")

        var iterations = 0
        while (!stopped && iterations < maxSteps) {
            iterations++

            // OBSERVE
            val observation = try {
                controller.observe()
            } catch (t: Throwable) {
                emit(StepKind.ERROR, "Observe failed: ${t.message}")
                break
            }
            emit(StepKind.OBSERVE, "Screen: ${observation.packageName.ifBlank { "unknown" }} | ${observation.elements.size} elements")

            // THINK / PLAN
            emit(StepKind.THINK, "Planning next actions…")
            val actions = try {
                planner.plan(goal, observation, log)
            } catch (t: Throwable) {
                emit(StepKind.ERROR, "Planning failed: ${t.message}")
                break
            }
            if (actions.isEmpty()) {
                emit(StepKind.INFO, "No actions returned. Finishing.")
                break
            }
            emit(StepKind.PLAN, "Plan: ${actions.joinToString { describe(it) }}")

            if (actions.any { it is AgentAction.Done }) {
                emit(StepKind.INFO, "Goal marked done.")
                break
            }

            // ACT (batch parallel) with confirmation + retry
            val results = executeBatch(actions, confirm) { kind, msg, action, ok -> emit(kind, msg, action, ok) }

            // VERIFY
            val allOk = results.all { it.success }
            emit(StepKind.VERIFY, if (allOk) "All actions succeeded." else "Some actions failed; will adapt.")
            if (results.any { it.action is AgentAction.AskUser }) break
        }

        if (iterations >= maxSteps && !stopped) {
            emit(StepKind.INFO, "Stopped: max steps ($maxSteps) reached.")
        }
        if (stopped) emit(StepKind.INFO, "Stopped by user.")
        return log
    }

    private suspend fun executeBatch(
        actions: List<AgentAction>,
        confirm: suspend (AgentAction, String) -> Boolean,
        emit: (StepKind, String, AgentAction?, Boolean?) -> Unit
    ): List<ActionResult> = coroutineScope {
        actions.map { action ->
            async {
                val sensitiveReason = guard.reasonIfSensitive(action)
                if (sensitiveReason != null) {
                    val allowed = confirm(action, sensitiveReason)
                    if (!allowed) {
                        emit(StepKind.INFO, "Skipped (needs confirmation): ${describe(action)}", action, false)
                        return@async ActionResult(action, false, "User did not confirm")
                    }
                }
                performWithRetry(action, emit)
            }
        }.awaitAll()
    }

    private suspend fun performWithRetry(
        action: AgentAction,
        emit: (StepKind, String, AgentAction?, Boolean?) -> Unit
    ): ActionResult {
        var attempt = 0
        var last: ActionResult? = null
        while (attempt <= maxRetries) {
            if (stopped) return ActionResult(action, false, "Stopped")
            try {
                val res = controller.perform(action)
                emit(StepKind.ACT, "${describe(action)} -> ${if (res.success) "ok" else "fail"}", action, res.success)
                if (res.success) return res
                last = res
            } catch (t: Throwable) {
                last = ActionResult(action, false, t.message ?: "error")
                emit(StepKind.ERROR, "${describe(action)} error: ${t.message}", action, false)
            }
            attempt++
            if (attempt <= maxRetries) {
                val backoff = (300L * (1 shl min(attempt - 1, 4)))
                delay(backoff + Random.nextLong(0, 120))
                emit(StepKind.INFO, "Retrying ${describe(action)} (attempt ${attempt + 1})")
            }
        }
        return last ?: ActionResult(action, false, "Unknown failure")
    }

    private fun describe(action: AgentAction): String = when (action) {
        is AgentAction.Tap -> "Tap(${action.x},${action.y})"
        is AgentAction.Type -> "Type(${guard.maskForLog(action.text)})"
        is AgentAction.Swipe -> "Swipe(${action.startX},${action.startY}->${action.endX},${action.endY})"
        is AgentAction.OpenApp -> "OpenApp(${action.packageName})"
        AgentAction.GoBack -> "Back"
        is AgentAction.AskUser -> "AskUser(${action.question.take(40)})"
        AgentAction.Done -> "Done"
    }
}
