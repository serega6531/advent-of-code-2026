import java.util.PriorityQueue
import kotlin.collections.ArrayDeque

object Day10 {
    private fun parseRegion(input: String): Region {
        return input.lines().map { line -> line.map { Tile.parse(it) } }
    }

    private fun parseRegions(input: String): List<Region> {
        return input.split("\n\n").map { region -> parseRegion(region) }
    }

    private fun findShortestPath(region: Region, start: YX): Long {
        val queue = ArrayDeque<YX>()
        val distances = mutableMapOf(start to 0L)

        queue.add(start)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val currentDistance = distances.getValue(current)

            if (region[current] == Tile.SHELTER) {
                return currentDistance
            }

            DirectionOffset.cardinals
                .map { current + it }
                .filter { it.isInside(region) }
                .filter { region[it] != Tile.CRYSTAL }
                .filter { !distances.containsKey(it) }
                .forEach {
                    val distance = currentDistance + 1
                    distances[it] = distance
                    queue.add(it)
                }
        }

        throw IllegalStateException("No path found")
    }

    private fun part1(input: String): Distance {
        fun processRegion(region: Region): Distance {
            val robots = region.indices().filter { region[it] == Tile.ROBOT }
            return robots.sumOf { findShortestPath(region, it) }
        }

        val regions = parseRegions(input)
        return regions.productOf { processRegion(it) }
    }

    private fun part2(input: String): Distance {
        fun processRegion(region: Region): Distance {
            val distancesToShelter = region.indices()
                .filter { region[it] != Tile.CRYSTAL }
                .associateWith { findShortestPath(region, it) }

            fun step(tile: YX, direction: DirectionOffset): YX {
                return if (tile + direction in distancesToShelter) tile + direction else tile
            }

            fun nextPositions(current: PositionSet, direction: DirectionOffset): PositionSet {
                return current.map { step(it, direction) }
            }

            fun distancesForSet(current: PositionSet): DistanceSet {
                return current.map { distancesToShelter.getValue(it) }
            }

            fun heuristic(positions: PositionSet): Distance = distancesForSet(positions).max()

            fun findShortestInstructions(starts: PositionSet): Long {
                val neededInstructions = mutableMapOf<PositionSet, Long>(starts to 0)
                val queue = PriorityQueue(
                    compareBy<QueueItem> { it.heuristic }
                        .thenByDescending { it.instructions }
                )
                queue.add(QueueItem(starts, 0, heuristic(starts)))

                while (queue.isNotEmpty()) {
                    val [current, currentInstructions] = queue.remove()
                    if (currentInstructions > neededInstructions.getValue(current)) continue

                    if (current.all { region[it] == Tile.SHELTER }) {
                        return currentInstructions
                    }

                    val nextInstructions = currentInstructions + 1
                    DirectionOffset.cardinals.forEach { direction ->
                        val next = nextPositions(current, direction)

                        if (neededInstructions[next]?.let { seen -> seen <= nextInstructions } != true) {
                            neededInstructions[next] = nextInstructions
                            queue.add(QueueItem(next, nextInstructions, nextInstructions + heuristic(next)))
                        }
                    }
                }

                throw IllegalStateException("No solution found")
            }

            val startingPositions: PositionSet = region.indices().filter { region[it] == Tile.ROBOT }
            return checkNotNull(findShortestInstructions(startingPositions))
        }

        val regions = parseRegions(input)
        return regions.productOf { processRegion(it) }
    }

    fun main() {
        val input = readEntireInput("Day10")
        val testInput = readEntireInput("Day10_test")
        checkAnswer(part1(testInput), 48384L)
        println(part1(input))

        checkAnswer(part2(testInput), 21 * 16 * 34)
        println(part2(input))
    }

    private typealias Region = List<List<Tile>>
    private typealias Distance = Long
    private typealias PositionSet = List<YX>
    private typealias DistanceSet = List<Distance>

    private data class QueueItem(val positions: PositionSet, val instructions: Long, val heuristic: Long)

    private enum class Tile {
        PATH, CRYSTAL, ROBOT, SHELTER;

        companion object {
            fun parse(c: Char) = when (c) {
                '.' -> PATH
                '#' -> CRYSTAL
                '@' -> ROBOT
                'S' -> SHELTER
                else -> throw IllegalArgumentException("Invalid tile: $c")
            }
        }
    }

}

fun main() = Day10.main()