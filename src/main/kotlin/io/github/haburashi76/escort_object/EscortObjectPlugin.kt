package io.github.haburashi76.escort_object


import io.github.haburashi76.display.DisplayManager
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.util.Vector

class EscortObjectPlugin : JavaPlugin() {
    val escorts: MutableList<Escort> = mutableListOf()
    val key = NamespacedKey("escort", "item")
    var running: Escort? = null
    val attack = arrayListOf<Player>()
    val defence = arrayListOf<Player>()
    override fun onEnable() {
        EventListener(this).register()
        getCommand("escort")?.setTabCompleter { _, _, _, strings ->
            if (strings.size == 1) return@setTabCompleter listOf("create", "remove", "modify", "start")
            if (strings.size == 2) {
                if (strings[0] in listOf("remove", "modify", "start"))
                    return@setTabCompleter escorts.map { it.name }
            }
            return@setTabCompleter listOf()
        }
        getCommand("escort")?.setExecutor { commandSender, _, _, strings ->
            if (commandSender !is Player) return@setExecutor false
            if (strings.size >= 2) {
                when(strings[0]) {
                    "create" -> if (escorts.none { it.name == strings[1] }) escorts.add(
                        Escort(
                            Object(DisplayManager.grouping(
                                commandSender.location,
                                DisplayManager.blockDisplay(Material.IRON_BLOCK, commandSender.location.apply {
                                    pitch = 0f
                                    yaw = 0f
                                }) {} to Vector(
                                    0.0,
                                    0.0,
                                    0.0
                                )
                            )),
                            Path(),
                            strings[1]
                        )
                    )
                    "remove" -> run {
                        val target = escorts.first{ it.name == strings[1] }
                        target.remove
                        escorts.remove(target)
                    }
                    "modify" -> run {
                        commandSender.give(
                            ItemStack(Material.STICK).apply {
                                editMeta { meta ->
                                    meta.displayName(Component.text("목표 생성"))
                                    meta.persistentDataContainer.set(key, PersistentDataType.STRING, strings[1])
                                }
                            },
                            ItemStack(Material.BLAZE_ROD).apply {
                                editMeta { meta ->
                                    meta.displayName(Component.text("목표(경유지 포함) 제거"))
                                    meta.persistentDataContainer.set(key, PersistentDataType.STRING, strings[1])
                                }
                            },
                            ItemStack(Material.BREEZE_ROD).apply {
                                editMeta { meta ->
                                    meta.displayName(Component.text("경유지 생성"))
                                    meta.persistentDataContainer.set(key, PersistentDataType.STRING, strings[1])
                                }
                            },
                            ItemStack(Material.IRON_SWORD).apply {
                                editMeta { meta ->
                                    meta.displayName(Component.text("경유지 부활 위치 생성"))
                                    meta.persistentDataContainer.set(key, PersistentDataType.STRING, strings[1])
                                }
                            },
                            ItemStack(Material.DIAMOND_SWORD).apply {
                                editMeta { meta ->
                                    meta.displayName(Component.text("부활위치 제거"))
                                    meta.persistentDataContainer.set(key, PersistentDataType.STRING, strings[1])
                                }
                            }
                        )
                    }
                    "start" -> run {
                        escorts.first {it.name == strings[1]}.start(this)
                    }
                }
            }
            return@setExecutor false
        }
        getCommand("attack")?.setTabCompleter { _, _, _, strings ->
            if (strings.size == 1) return@setTabCompleter listOf("list", "attach", "detach")
            if (strings.size == 2) {
                if (strings[0] == "detach")
                    return@setTabCompleter attack.map { it.name }
                if (strings[0] == "attach")
                    return@setTabCompleter server.onlinePlayers.filter { it !in attack }.map { it.name }
            }
            return@setTabCompleter listOf()
        }
        getCommand("defence")?.setTabCompleter { _, _, _, strings ->
            if (strings.size == 1) return@setTabCompleter listOf("list", "attach", "detach")
            if (strings.size == 2) {
                if (strings[0] == "detach")
                    return@setTabCompleter defence.map { it.name }
                if (strings[0] == "attach")
                    return@setTabCompleter server.onlinePlayers.filter { it !in defence }.map { it.name }
            }
            return@setTabCompleter listOf()
        }
        getCommand("attack")?.setExecutor { sender, _, _, strings ->
            if (sender !is Player) return@setExecutor false
            if (strings.size == 1) {
                when (strings[0]) {
                    "list" -> run {
                        attack.forEach { sender.sendMessage(it.name) }
                        return@setExecutor true
                    }
                }
            }
            if (strings.size >= 2) {
                when (strings[0]) {
                    "attach" -> if (strings[1] !in attack.map { it.name } && server.getPlayer(strings[1]) != null) attack.add(
                        server.getPlayer(strings[1])!!
                    )
                    "detach" -> if (strings[1] in attack.map { it.name } && server.getPlayer(strings[1]) != null) attack.remove(
                        server.getPlayer(strings[1])!!
                    )
                }
            }
            return@setExecutor false
        }
        getCommand("defence")?.setExecutor { sender, _, _, strings ->
            if (sender !is Player) return@setExecutor false
            if (strings.size == 1) {
                when (strings[0]) {
                    "list" -> run {
                        defence.forEach { sender.sendMessage(it.name) }
                        return@setExecutor true
                    }
                }
            }
            if (strings.size >= 2) {
                when (strings[0]) {
                    "attach" -> if (strings[1] !in defence.map { it.name } && server.getPlayer(strings[1]) != null) defence.add(
                        server.getPlayer(strings[1])!!
                    )
                    "detach" -> if (strings[1] in defence.map { it.name } && server.getPlayer(strings[1]) != null) defence.remove(
                        server.getPlayer(strings[1])!!
                    )
                }
            }
            return@setExecutor false
        }
    }
}
