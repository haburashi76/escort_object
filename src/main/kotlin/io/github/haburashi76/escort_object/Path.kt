package io.github.haburashi76.escort_object

class Path(vararg points: Point): MutableList<Point> by points.toMutableList() {
    val length: Double
        get() {
            return zipWithNext { a, b ->
                a.location.distance(b.location)
            }.sum()
        }
}