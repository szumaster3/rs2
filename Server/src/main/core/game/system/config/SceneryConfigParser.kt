package core.game.system.config

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import core.ServerConstants
import core.api.log
import core.cache.def.impl.SceneryDefinition
import core.tools.Log
import java.io.FileReader

class SceneryConfigParser {
    private val gson = Gson()

    fun load() {
        val type = object : TypeToken<List<Map<String, Any>>>() {}.type
        val configList: List<Map<String, Any>> = FileReader("${ServerConstants.CONFIG_PATH}object_configs.json").use { reader ->
            gson.fromJson(reader, type)
        }

        var count = 0

        configList.forEach { config ->
            val tokens = (config["ids"] as String).split(",")
            val ids = IntArray(tokens.size) { tokens[it].toInt() }
            val examine = (config["examine"] as? String)?.takeIf { it.isNotBlank() && it != "null" }
            val animation = (config["render_anim"] as? Number)?.toInt()
            ids.forEach { id ->
                val def = SceneryDefinition.forId(id)
                val handlers = def.handlers

                if (examine != null) handlers["examine"] = examine
                if (animation != null) def.animationId = animation

                count++
            }
        }

        log(this::class.java, Log.INFO, "Parsed $count object configs.")
    }
}
