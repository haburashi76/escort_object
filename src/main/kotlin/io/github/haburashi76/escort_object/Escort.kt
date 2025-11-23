package io.github.haburashi76.escort_object

import io.github.haburashi76.kt_master.math.round
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.title.Title
import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.plugin.Plugin
import org.bukkit.scheduler.BukkitRunnable
import org.bukkit.util.Vector
import kotlin.math.floor
import kotlin.math.roundToInt

class Escort(
    val obj: Object,
    val path: Path,
    val name: String,
    val respawns: MutableList<Location> = mutableListOf()
) {
    private var isRemoved = false
    val remove: Unit
        get() {
            obj.remove
            isRemoved = true
        }
    fun setVisible(boolean: Boolean) {
        obj.display.list.forEach {
            it.key.setVisible(boolean)
        }
    }
    var respawnLocation: Location? = null

    fun start(plugin: Plugin): BukkitRunnable? {
        if (plugin !is EscortObjectPlugin) return null
        plugin.running = this
        obj.teleport(path[0].location)
        setVisible(true)

        val tick = (path.length * 30).roundToInt()

        val runnable = object : BukkitRunnable() {
            var index = 1
            private var currentTick = 0

            override fun run() {
                currentTick++
                path.forEach {
                    it.location.world.spawnParticle(Particle.HAPPY_VILLAGER, it.location, 2)
                    if (it.isStopover) it.location.world.spawnParticle(Particle.FLAME, it.location, 5, 0.0, 0.0, 0.0, 0.01)
                }

                plugin.attack.toMutableList().apply { addAll(plugin.defence) }.forEach {
                    it.sendActionBar(
                        Component.text(
                            "남은 시간: ${
                                if (tick - currentTick > 1200) {
                                    "${floor((tick - currentTick).toDouble() / 1200.0).roundToInt()}:" +
                                            "${(((tick - currentTick).toDouble() % 1200.0) / 20.0).round(1)}"
                                } else "${(((tick - currentTick).toDouble() % 1200.0) / 20.0).round(1)}sec"
                            }"
                        ).color(
                            if (tick - currentTick < 600) NamedTextColor.RED
                            else NamedTextColor.AQUA
                        )
                    )
                }

                if (currentTick > tick) {
                    setVisible(false)
                    var sub = Component.text("")
                    plugin.defence.forEach { sub = sub.append(Component.text(it.name + " ")) }
                    plugin.server.onlinePlayers.forEach {
                        it.showTitle(Title.title(
                            Component.text("수비 승리!"),
                            sub
                        ))
                    }
                    cancel()
                }
                if (plugin.running != this@Escort) {
                    setVisible(false)
                    cancel()
                }
                if (index >= path.size) {
                    setVisible(false)
                    var sub = Component.text("")
                    plugin.attack.forEach { sub = sub.append(Component.text(it.name + " ")) }
                    plugin.server.onlinePlayers.forEach {
                        it.showTitle(Title.title(
                            Component.text("공격 승리!"),
                            sub
                        ))
                    }
                    cancel()
                }
                if (isRemoved) {
                    if (plugin.running == this@Escort) plugin.running = null
                    plugin.escorts.remove(this@Escort)
                    cancel()
                }
                if (plugin.attack.any { it.location.distance(obj.location) < 4 }
                    && plugin.defence.none { it.location.distance(obj.location) < 4 }) {
                    val direction =
                        path.getOrNull(index)?.location?.clone()?.subtract(obj.location)?.toVector()?.normalize()

                    if (obj.location.distance(path.getOrNull(index)?.location ?: path.last().location) <= 0.065) {
                        obj.teleport(path.getOrNull(index)?.location ?: path.last().location)
                        index++
                        if (path.getOrNull(index)?.isStopover == true) {
                            val filtered = path.toMutableList().filter { it.isStopover }
                            val index = filtered.indexOf(path[index])
                            respawnLocation = respawns[index]
                        }
                    } else obj.move(direction?.clone()?.multiply(0.065) ?: Vector(0, 0, 0))
                }
            }
        }
        runnable.runTaskTimer(plugin, 0L, 1L)
        return runnable
    }
}