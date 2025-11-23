package io.github.haburashi76.escort_object

import io.github.haburashi76.display.displays.DisplayGroup
import org.bukkit.Location
import org.bukkit.util.Vector

class Object(
    val display: DisplayGroup
) {
    val location
        get() = display.center

    fun move(v: Vector) = display.move(v)

    fun teleport(loc: Location) = display.teleport(loc)

    val remove
        get() = display.remove()

}