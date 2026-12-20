package com.anamoldive.app.agent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel driving the Home screen. Runs the AgentLoop in demo/simulated mode by default.
 * A real DeviceController (Accessibility/Shizuku) can be injected later.
 */
class AgentViewModel : ViewModel() {

    var goal by mutableStateOf("")
        private set
    var isRunning by mutableStateOf(false)
        private set
    var status by mutableStateOf("Idle")
        private set
    val stepLog = mutableStateListOf<AgentStep>()

    private var job: Job? = null
    private var loop: AgentLoop? = null

    fun onGoalChange(value: String) { goal = value }

    fun start() {
        val g = goal.trim()
        if (g.isBlank() || isRunning) return
        stepLog.clear()
        isRunning = true
        status = "Running"
        val controller = DemoDeviceController()
        val planner = DemoPlanner()
        val agentLoop = AgentLoop(
            controller = controller,
            planner = planner,
            guard = ConfirmationGuard(),
            maxSteps = 12,
            maxRetries = 1,
            onStep = { step -> stepLog.add(step) }
        )
        loop = agentLoop
        job = viewModelScope.launch {
            try {
                agentLoop.run(g) { _, _ -> false }
                status = "Finished"
            } catch (t: Throwable) {
                stepLog.add(AgentStep(stepLog.size, StepKind.ERROR, "Error: ${t.message}"))
                status = "Error"
            } finally {
                isRunning = false
            }
        }
    }

    fun stop() {
        loop?.stop()
        job?.cancel()
        isRunning = false
        status = "Stopped"
        stepLog.add(AgentStep(stepLog.size, StepKind.INFO, "Stopped by user."))
    }
}

/** Simulated controller for demo mode. */
class DemoDeviceController : DeviceController {
    private var ticks = 0
    override suspend fun observe(): ScreenObservation {
        delay(350)
        ticks++
        return ScreenObservation(
            packageName = "com.android.launcher",
            elements = listOf(
                UiElement("Search", "android.widget.EditText", clickable = true, editable = true),
                UiElement("Settings", "android.widget.TextView", clickable = true),
                UiElement("Chrome", "android.widget.TextView", clickable = true)
            ),
            summary = "Home screen with search and apps"
        )
    }

    override suspend fun perform(action: AgentAction): ActionResult {
        delay(450)
        // Simulate an occasional recoverable failure for realism.
        val ok = !(action is AgentAction.Swipe && ticks % 7 == 0)
        return ActionResult(action, ok, if (ok) "done" else "gesture missed")
    }
}

/** Simple deterministic planner used for demo/simulated runs. */
class DemoPlanner : AgentPlanner {
    override suspend fun plan(goal: String, observation: ScreenObservation, history: List<AgentStep>): List<AgentAction> {
        delay(500)
        val actCount = history.count { it.kind == StepKind.ACT }
        return when {
            actCount == 0 -> listOf(AgentAction.Tap(540, 1200, reason = "Open search"))
            actCount == 1 -> listOf(AgentAction.Type(goal.take(60), reason = "Enter goal"))
            actCount == 2 -> listOf(AgentAction.Tap(980, 1200, reason = "Submit"))
            actCount == 3 -> listOf(AgentAction.Swipe(540, 1600, 540, 600, reason = "Scroll results"))
            else -> listOf(AgentAction.Done)
        }
    }
}
