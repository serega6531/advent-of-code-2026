import Tile.Trace
import Tile.Trace.*

fun main() {
    fun deduceTile(field: List<List<Tile>>, location: YX): Trace? {
        val connectable = listOf(Vertical, Horizontal, DownRight, DownLeft, UpRight, UpLeft).filter { trace ->
            trace.connectedTo.all { direction ->
                val neighborLocation = location + direction

                if (neighborLocation.isInside(field)) {
                    val neighbor = field[neighborLocation]
                    trace.canConnectTo(neighbor, direction)
                } else {
                    false
                }
            }
        }

        val connected = connectable.filter { trace ->
            trace.connectedTo.all { direction ->
                val neighbor = field[location + direction]
                neighbor !is Tile.DamagedTrace
            }
        }

        return when {
            connected.size == 1 -> connected.single()
            connected.size > 1 -> throw IllegalStateException("Multiple traces connected to $location")
            else -> connectable.singleOrNull()
        }
    }

    fun deduceTiles(field: List<List<Tile>>): List<List<Tile>> {
        return field.mapIndexed { y, row ->
            row.mapIndexed { x, tile ->
                when (tile) {
                    Tile.DamagedTrace -> {
                        val tile = deduceTile(field, YX(y, x))
                        tile ?: Tile.DamagedTrace
                    }

                    else -> tile
                }
            }
        }
    }

    fun deduceAllPossibleTiles(field: List<List<Tile>>): List<List<Tile>> {
        var last = field

        while (true) {
            val updated = deduceTiles(last)
            if (updated == last) {
                break
            }
            last = updated
        }

        return last
    }

    fun getPrintingTime(tile: Trace, location: YX): Long {
        return tile.printTime * (1 + location.y + (1000 * location.x))
    }

    fun getPrintingTime(field: List<List<Tile>>): Long {
        return field.withIndex().sumOf { (y, row) ->
            row.withIndex().sumOf { (x, tile) -> if (tile is Trace) getPrintingTime(tile, YX(y, x)) else 0 }
        }
    }

    fun part1(input: List<String>): Long {
        val field = input.map { line -> line.map { Tile.parse(it) } }
        val filled = deduceAllPossibleTiles(field)
        return getPrintingTime(filled)
    }

    fun part2(input: List<String>): Long = TODO()

    val input = readInput("Day09")
    val testInput = readInput("Day09_test")
    val testInput2 = readInput("Day09_test2")
    checkAnswer(part1(testInput), 290521)
    checkAnswer(part1(testInput2), 1853455)
    println(part1(input))
}

private sealed interface Tile {
    data object Obstruction : Tile
    data object DamagedTrace : Tile
    abstract class Trace(val printTime: Long, val connectedTo: Set<DirectionOffset>) : Tile {

        fun canConnectTo(other: Tile, offset: DirectionOffset): Boolean {
            return when (other) {
                Obstruction -> false
                DamagedTrace -> true
                is Trace -> other.connectedTo.contains(offset.negate())
            }
        }

        data object Vertical : Trace(2, setOf(DirectionOffset.UP, DirectionOffset.DOWN))
        data object Horizontal : Trace(3, setOf(DirectionOffset.LEFT, DirectionOffset.RIGHT))
        data object DownRight : Trace(5, setOf(DirectionOffset.DOWN, DirectionOffset.RIGHT))
        data object DownLeft : Trace(7, setOf(DirectionOffset.DOWN, DirectionOffset.LEFT))
        data object UpRight : Trace(11, setOf(DirectionOffset.UP, DirectionOffset.RIGHT))
        data object UpLeft : Trace(13, setOf(DirectionOffset.UP, DirectionOffset.LEFT))
    }

    companion object {
        fun parse(char: Char): Tile = when (char) {
            '#' -> Obstruction
            '.' -> DamagedTrace
            '|' -> Vertical
            '-' -> Horizontal
            'F' -> DownRight
            '7' -> DownLeft
            'L' -> UpRight
            'J' -> UpLeft
            else -> throw IllegalArgumentException("Invalid tile: $char")
        }
    }
}