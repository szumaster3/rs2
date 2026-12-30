package content.activity.evil_tree

import com.google.gson.JsonObject
import content.global.activity.evil_tree.EvilTreeEvent
import content.global.activity.evil_tree.EvilTreeSite
import core.game.world.map.Location

internal fun testTree(data: JsonObject, id: Long = 1L): EvilTreeEvent {
    val site = EvilTreeSite.values().first { it.displayName == data.get("location").asString }
    return EvilTreeEvent(data, site, Location.create(site.x, site.y, 0), site.hints.first().text, id)
}
