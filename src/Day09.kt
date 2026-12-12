import Day09.Tile.*
import Day09.Tile.Trace.*

object Day09 {
    private fun getDirectionsFilters(
        field: List<List<Tile>>,
        location: YX
    ): Pair<List<DirectionOffset>, List<DirectionOffset>> {
        val requiredDirections = mutableListOf<DirectionOffset>()
        val bannedDirections = mutableListOf<DirectionOffset>()

        DirectionOffset.cardinals.forEach { direction ->
            val neighborLocation = location + direction

            if (neighborLocation.isInside(field)) {
                when (val neighbor = field[neighborLocation]) {
                    is Obstruction -> bannedDirections.add(direction)
                    is Trace -> if (neighbor.connectedTo.contains(direction.negate())) {
                        requiredDirections.add(direction)
                    } else {
                        bannedDirections.add(direction)
                    }

                    else -> {}
                }
            } else {
                bannedDirections.add(direction)
            }
        }

        return Pair(requiredDirections, bannedDirections)
    }

    private fun possibleTiles(field: List<List<Tile>>, location: YX): List<Trace> {
        val (requiredDirections, bannedDirections) = getDirectionsFilters(field, location)

        val possibilities = listOf(Vertical, Horizontal, DownRight, DownLeft, UpRight, UpLeft)
            .filter { tile -> tile.connectedTo.containsAll(requiredDirections) && bannedDirections.none { it in tile.connectedTo } }

        return possibilities
    }

    private fun closedLoopSize(field: List<List<Tile>>, start: YX): Int? {
        var direction = (field[start] as Trace).connectedTo.first()
        var current = start
        var size = 0

        while (true) {
            val next = current + direction
            if (!next.isInside(field)) return null

            val nextTile = field[next] as? Trace ?: return null
            if (direction.negate() !in nextTile.connectedTo) return null

            size++
            if (next == start) return size

            direction = nextTile.connectedTo.first { it != direction.negate() }
            current = next
        }
    }

    private fun placeAndValidate(field: List<List<Tile>>, placements: Map<YX, Trace>): List<List<Tile>>? {
        val updated = field.with(placements)

        if (placements.any { (location, tile) -> tile !in possibleTiles(updated, location) }) {
            return null
        }

        for (location in placements.keys) {
            val loopSize = closedLoopSize(updated, location) ?: continue
            val tiles = updated.flatten()
            if (loopSize != tiles.count { it is Trace } || tiles.any { it == DamagedTrace }) {
                return null
            }
        }

        return updated
    }

    private fun fillForcedTiles(field: List<List<Tile>>): List<List<Tile>>? {
        val options = field.indices()
            .filter { field[it] == DamagedTrace }
            .associateWith { possibleTiles(field, it) }

        if (options.any { it.value.isEmpty() }) {
            return null
        }

        val forced = options.filterValues { it.size == 1 }.mapValues { it.value.single() }
        if (forced.isEmpty()) {
            return field
        }

        val updated = placeAndValidate(field, forced) ?: return null

        return fillForcedTiles(updated)
    }

    private fun solve(field: List<List<Tile>>): List<List<Tile>>? {
        val filled = fillForcedTiles(field) ?: return null

        val options = filled.indices()
            .filter { filled[it] == DamagedTrace }
            .associateWith { possibleTiles(filled, it) }

        if (options.isEmpty()) {
            return filled
        }

        val (location, tiles) = options.entries.minBy { it.value.size }
        return tiles.firstNotNullOfOrNull { placeAndValidate(filled, mapOf(location to it))?.let(::solve) }
    }

    private fun getPrintingTime(tile: Trace, location: YX): Long {
        return tile.printTime * (1 + location.y + (1000 * location.x))
    }

    private fun getPrintingTime(field: List<List<Tile>>): Long {
        return field.withIndex().sumOf { (y, row) ->
            row.withIndex().sumOf { (x, tile) -> if (tile is Trace) getPrintingTime(tile, YX(y, x)) else 0 }
        }
    }

    private fun part1(input: List<String>): Long {
        val field = input.map { line -> line.map { Tile.parse(it) } }
        val filled = checkNotNull(fillForcedTiles(field))
        println(filled.formatted())
        return getPrintingTime(filled)
    }

    private fun part2(input: List<String>): Long {
        val field = input.map { line -> line.map { Tile.parse(it) } }
        val filled = checkNotNull(solve(field))
        println(filled.formatted())
        return getPrintingTime(filled)
    }

    fun main() {
        val input = readInput("Day09")
        val testInput = readInput("Day09_test")
        val testInput2 = readInput("Day09_test2")
        checkAnswer(part1(testInput), 290521)
        checkAnswer(part1(testInput2), 1853455)
        println(part1(input))

        checkAnswer(part2(testInput), 662985)
        checkAnswer(part2(testInput2), 2663193)
        println(part2(input))
    }

    private fun List<List<Tile>>.formatted(): String {
        return joinToString("\n") {
            it.joinToString("") { tile ->
                when (tile) {
                    Obstruction -> "#"
                    DamagedTrace -> "."
                    Vertical -> "│"
                    Horizontal -> "─"
                    UpRight -> "└"
                    UpLeft -> "┘"
                    DownRight -> "┌"
                    DownLeft -> "┐"
                }
            }
        }
    }

    private sealed interface Tile {
        data object Obstruction : Tile
        data object DamagedTrace : Tile
        sealed class Trace(val printTime: Long, val connectedTo: Set<DirectionOffset>) : Tile {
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
}

fun main() = Day09.main()

