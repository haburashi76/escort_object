package io.github.haburashi76.escort_object

import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerRespawnEvent
import org.bukkit.persistence.PersistentDataType

class EventListener(private val plugin: EscortObjectPlugin): Listener {
    fun register() {
        plugin.server.pluginManager.registerEvents(this, plugin)
    }
    @EventHandler
    fun onInteract(event: PlayerInteractEvent) {
        val item = event.item?: return
        if (item.hasItemMeta() && item.itemMeta.persistentDataContainer.has(plugin.key)) {
            val escort = plugin.escorts.firstOrNull {
                it.name == item.itemMeta.persistentDataContainer.get(plugin.key, PersistentDataType.STRING)
            }?: return
            if (item.type == Material.STICK) {
                escort.path.add(Point(event.player.location, false))
            }
            if (item.type == Material.BLAZE_ROD) {
                escort.path.removeLast()
            }
            if (item.type == Material.BREEZE_ROD) {
                escort.path.add(Point(event.player.location, true))
            }
            if (item.type == Material.IRON_SWORD) {
                escort.respawns.add(event.player.location)
            }
            if (item.type == Material.DIAMOND_SWORD) {
                escort.respawns.removeLast()
            }
        }
    }
    @EventHandler
    fun onRespawn(event: PlayerRespawnEvent) {
        if (event.player in plugin.defence) {
            if (plugin.running != null) {
                plugin.running!!.respawnLocation?.let { event.respawnLocation = it }
            }
        }
    }
}