package core.net.registry

import java.sql.Date

/**
 * Represents details of an account to register.
 *
 * @author Vexia
 */
open class RegistryDetails(
    open val username: String,
    open val password: String,
    open val birth: Date,
    open val country: Int
)
