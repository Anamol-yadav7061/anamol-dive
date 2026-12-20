package com.anamoldive.app.agent

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentLoopTest {

    @Test
    fun `stops at max steps`() = runBlocking {
        val controller = object : DeviceController {
            override suspend fun observe(): ScreenObservation = ScreenObservation("pkg", emptyList(), "empty")
            override suspend fun perform(action: AgentAction): ActionResult = ActionResult(action, true)
        }
        val planner = AgentPlanner { _, _, _ -> listOf(AgentAction.Tap(1, 1, "tap")) }
        val steps = mutableListOf<AgentStep>()
        val loop = AgentLoop(controller, planner, maxSteps = 3, maxRetries = 0, onStep = { steps += it })

        val log = loop.run("do something")

        val actCount = log.count { it.kind == StepKind.ACT }
        assertEquals(3, actCount)
        assertTrue(log.any { it.message.contains("max steps") })
    }

    @Test
    fun `retries failing action then succeeds`() = runBlocking {
        var attempts = 0
        val controller = object : DeviceController {
            override suspend fun observe(): ScreenObservation = ScreenObservation("pkg", emptyList(), "empty")
            override suspend fun perform(action: AgentAction): ActionResult {
                attempts++
                return ActionResult(action, attempts >= 2)
            }
        }
        var planned = false
        val planner = AgentPlanner { _, _, _ ->
            if (!planned) { planned = true; listOf(AgentAction.Tap(10, 10, "tap")) } else listOf(AgentAction.Done)
        }
        val loop = AgentLoop(controller, planner, maxSteps = 5, maxRetries = 2)

        val log = loop.run("retry test")

        assertTrue(attempts >= 2)
        assertTrue(log.any { it.kind == StepKind.ACT && it.success == false })
        assertTrue(log.any { it.kind == StepKind.ACT && it.success == true })
    }

    @Test
    fun `runs parallel batch actions`() = runBlocking {
        val performed = mutableListOf<String>()
        val controller = object : DeviceController {
            override suspend fun observe(): ScreenObservation = ScreenObservation("pkg", emptyList(), "empty")
            override suspend fun perform(action: AgentAction): ActionResult {
                val name = when (action) {
                    is AgentAction.Tap -> "tap"
                    is AgentAction.Swipe -> "swipe"
                    else -> "other"
                }
                performed += name
                return ActionResult(action, true)
            }
        }
        var planned = false
        val planner = AgentPlanner { _, _, _ ->
            if (!planned) {
                planned = true
                listOf(AgentAction.Tap(1, 2, "a"), AgentAction.Swipe(0, 0, 10, 10, "b"))
            } else listOf(AgentAction.Done)
        }
        val loop = AgentLoop(controller, planner, maxSteps = 3, maxRetries = 0)

        loop.run("batch test")

        assertTrue(performed.contains("tap"))
        assertTrue(performed.contains("swipe"))
        assertEquals(2, performed.size)
    }

    @Test
    fun `sensitive action requires confirmation and is skipped when denied`() = runBlocking {
        val performed = mutableListOf<AgentAction>()
        val controller = object : DeviceController {
            override suspend fun observe(): ScreenObservation = ScreenObservation("pkg", emptyList(), "empty")
            override suspend fun perform(action: AgentAction): ActionResult {
                performed += action
                return ActionResult(action, true)
            }
        }
        var planned = false
        val planner = AgentPlanner { _, _, _ ->
            if (!planned) {
                planned = true
                // "pay" makes it sensitive via reason
                listOf(AgentAction.Tap(5, 5, reason = "pay now"))
            } else listOf(AgentAction.Done)
        }
        val loop = AgentLoop(controller, planner, ConfirmationGuard(), maxSteps = 2, maxRetries = 0)

        val log = loop.run("sensitive test") { _, _ -> false /* deny */ }

        assertTrue(performed.isEmpty())
        assertTrue(log.any { it.message.contains("needs confirmation") })
    }
}
