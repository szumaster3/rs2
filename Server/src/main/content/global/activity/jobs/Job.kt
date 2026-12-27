package content.global.activity.jobs

import content.global.activity.jobs.impl.Employers
import core.tools.RandomFunction

/**
 * A job definition shared by all employers offering it.
 */
interface Job {
    val name: String
    val type: JobType
    val saveKey: String get() = "${type.name}:$name"
    val lower: Int
    val upper: Int

    val employers: Set<Employers>

    fun getAmount(): Int = RandomFunction.random(lower, upper + 1)
}
