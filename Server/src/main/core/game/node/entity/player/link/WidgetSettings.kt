package core.game.node.entity.player.link

import core.cache.def.impl.IfaceDefinition
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.InterfaceManager.ActiveProperties
import core.net.packet.PacketRepository
import core.net.packet.out.Encoders578
import core.net.packet.out.PacketContext.AccessMaskContext

internal class WidgetSettings {
    private data class PropertyRange(val first: Int, val last: Int, val value: Int)
    private val eventOverrides = mutableMapOf<Int, List<PropertyRange>>()
    private val paramOverrides = mutableMapOf<Int, List<PropertyRange>>()

    // Replace only the covered interval, preserving the other ranges and the other field.
    // Static components use slot -1; created children use non-negative slot indices.
    fun set(hash: Int, first: Int, last: Int, value: Int, targetParam: Boolean) {
        require(first in -1..65534 && last in first..65534)
        val overrides = if (targetParam) paramOverrides else eventOverrides
        val updated = mutableListOf<PropertyRange>()
        for (range in overrides[hash].orEmpty()) {
            if (range.last < first || range.first > last) {
                updated.add(range)
            } else {
                if (range.first < first) updated.add(range.copy(last = first - 1))
                if (range.last > last) updated.add(range.copy(first = last + 1))
            }
        }
        updated.add(PropertyRange(first, last, value))
        overrides[hash] = updated
    }

    fun get(hash: Int, slot: Int): ActiveProperties {
        if (slot !in -1..65534) return ActiveProperties(0, -1)
        // Protocol SET_INTERFACE_SETTINGS / WIDGETSTRUCT_SETTING: a new created child
        // starts at (events=0, targetParam=-1); static components inherit cache defaults.
        val definition = if (slot == -1) IfaceDefinition.forId(hash ushr 16, hash and 65535) else null
        val events = eventOverrides[hash]?.firstOrNull { slot in it.first..it.last }?.value
            ?: definition?.events ?: 0
        val param = paramOverrides[hash]?.firstOrNull { slot in it.first..it.last }?.value
            ?: definition?.targetParam ?: -1
        return ActiveProperties(events, param)
    }

    fun clearGroup(group: Int) {
        eventOverrides.keys.removeAll { it ushr 16 == group }
        paramOverrides.keys.removeAll { it ushr 16 == group }
    }

    fun clear() {
        eventOverrides.clear()
        paramOverrides.clear()
    }

    // Updates replace whole range lists, so a shallow copy survives close and replay.
    fun snapshot(groups: Set<Int>): WidgetSettings = WidgetSettings().also { copy ->
        eventOverrides.filterKeys { it ushr 16 in groups }.forEach { (key, ranges) -> copy.eventOverrides[key] = ranges }
        paramOverrides.filterKeys { it ushr 16 in groups }.forEach { (key, ranges) -> copy.paramOverrides[key] = ranges }
    }

    fun replay(player: Player) {
        for ((encoder, properties) in listOf(
            Encoders578.SET_INTERFACE_SETTINGS to eventOverrides,
            Encoders578.WIDGETSTRUCT_SETTING to paramOverrides,
        )) {
            for ((hash, ranges) in properties) {
                for (range in ranges) {
                    PacketRepository.send(encoder, AccessMaskContext(player, range.value,
                        hash and 65535, hash ushr 16, range.first, range.last))
                }
            }
        }
    }
}
