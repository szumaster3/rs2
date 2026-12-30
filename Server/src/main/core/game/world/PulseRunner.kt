package core.game.world

import core.ServerConstants
import core.api.log
import core.game.system.task.Pulse
import core.integration.grafana.Grafana
import core.tools.Log
import java.util.concurrent.LinkedBlockingQueue

class PulseRunner {
    private val pulses = LinkedBlockingQueue<Pulse>()

    val currentPulses: Array<Pulse> get() = pulses.toTypedArray()

    fun submit(pulse: Pulse) {
        pulses.add(pulse)
    }

    fun updateAll() {
        val pulseCount = pulses.size

        var totalTimeNanos = 0L

        for (i in 0 until pulseCount) {
            val pulse = pulses.take()

            val elapsedNanos =
                measure {
                    try {
                        if (!pulse.update() && pulse.isRunning) {
                            pulses.add(pulse)
                        }
                    } catch (e: Exception) {
                        log(this::class.java, Log.ERR, "Pulse execution error - ${pulse.diagnosticName}. Stack trace below.")
                        e.printStackTrace()
                    }
                }

            val pulseName = pulse.diagnosticName
            val elapsedTime = elapsedNanos / 1_000_000L

            totalTimeNanos += elapsedNanos

            Grafana.addPulseLength(pulseName, elapsedTime.toInt())
            Grafana.countPulse(pulseName)

            notifyIfTooLong(pulseName, elapsedTime)
        }

        if (ServerConstants.GRAFANA_LOGGING) {
            Grafana.otherPulseTime = (totalTimeNanos / 1_000_000L).toInt()
        }
    }

    private inline fun measure(logic: () -> Unit): Long {
        val startTime = System.nanoTime()
        logic()
        return System.nanoTime() - startTime
    }

    private fun notifyIfTooLong(pulseName: String, elapsedTime: Long) {
        if (elapsedTime >= 100) {
            log(
                this::class.java,
                Log.WARN,
                "CRITICALLY long running pulse - $pulseName took $elapsedTime ms",
            )
        } else if (elapsedTime >= 30) {
            log(
                this::class.java,
                Log.WARN,
                "Long running pulse - $pulseName took $elapsedTime ms",
            )
        }
    }
}