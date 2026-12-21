
import java.util.PriorityQueue
import kotlin.collections.ArrayDeque

object Day12 {
    private const val EXPANSIONS = 8
    private const val WORKSHOP: RoomName = 'T'

    private fun parseRoom(room: String): Room {
        val [name, recursiveLayout, mundaneLayout] = room.split("\n\n")
        return Room(
            name.removePrefix("Room \"").first(),
            recursiveLayout.lines().map { it.toList() },
            mundaneLayout.lines().map { line -> line.map { it == '.' } },
        )
    }

    private fun parseInput(input: String): List<Room> {
        return input.trim().split("\n\n\n").map { parseRoom(it) }
    }

    private fun roomTile(layout: List<List<Boolean>>): Tile {
        val size = layout.size
        val doorCells: Map<Door, YX> = buildMap {
            (0..<size).forEach { i ->
                if (layout[i][0]) put(Door(Side.LEFT, i.toLong()), YX(i, 0))
                if (layout[i][size - 1]) put(Door(Side.RIGHT, i.toLong()), YX(i, size - 1))
                if (layout[0][i]) put(Door(Side.UP, i.toLong()), YX(0, i))
                if (layout[size - 1][i]) put(Door(Side.DOWN, i.toLong()), YX(size - 1, i))
            }
        }

        val distances = doorCells.mapValues { [door, cell] ->
            val steps = calculateReachability(layout, cell)
            doorCells
                .filter { [other, otherCell] -> other != door && otherCell in steps }
                .mapValues { [_, otherCell] -> steps.getValue(otherCell).toLong() }
        }
        return pruned(size.toLong(), distances)
    }

    private fun calculateReachability(layout: List<List<Boolean>>, start: YX): Map<YX, Int> {
        val steps = mutableMapOf(start to 0)
        val queue = ArrayDeque(listOf(start))
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            DirectionOffset.cardinals.forEach { dir ->
                val next = current + dir
                if (next.isInside(layout) && layout[next] && next !in steps) {
                    steps[next] = steps.getValue(current) + 1
                    queue.addLast(next)
                }
            }
        }
        return steps
    }

    private fun composeTile(template: List<List<RoomName>>, children: Map<RoomName, Tile>): Tile {
        val childAt = template.map { row -> row.map { children.getValue(it) } }
        val childSize = children.values.first().size

        fun exists(node: Node): Boolean = node.location.isInside(childAt) && node.door in childAt[node.location].distances

        fun neighbors(node: Node): List<Pair<Node, Long>> {
            val (location, door) = node
            val throughChild = childAt[location].distances.getValue(door).map { [other, d] -> Node(location, other) to d }
            val across = Node(location + door.side.offset, door.facing)
            return if (exists(across)) throughChild + (across to 1L) else throughChild
        }

        val edgeNodes: Map<Node, Door> = childAt.indices()
            .flatMap { location -> childAt[location].distances.keys.map { door -> Node(location, door) } }
            .filter { [location, door] -> !(location + door.side.offset).isInside(childAt) }
            .associateWith { [location, door] -> Door(door.side, door.side.positionAlong(location) * childSize + door.pos) }

        val distances = edgeNodes.entries.associate { [start, startDoor] ->
            val reached = calculateReachability(start, ::neighbors)
            val otherEdges = edgeNodes.filterKeys { it != start && it in reached }
            startDoor to otherEdges.entries.associate { [node, door] -> door to reached.getValue(node) }
        }
        return pruned(childSize * template.size, distances)
    }

    private fun <T> calculateReachability(start: T, neighbors: (T) -> List<Pair<T, Long>>): Map<T, Long> {
        val dist = mutableMapOf(start to 0L)
        val queue = PriorityQueue<Pair<Long, T>>(compareBy { it.first })
        queue.add(0L to start)
        while (queue.isNotEmpty()) {
            val [d, node] = queue.poll()
            if (d > dist.getValue(node)) continue
            for ([next, weight] in neighbors(node)) {
                val candidate = d + weight
                if (next !in dist || candidate < dist.getValue(next)) {
                    dist[next] = candidate
                    queue.add(candidate to next)
                }
            }
        }
        return dist
    }

    private fun pruned(size: Long, distances: Map<Door, Map<Door, Long>>): Tile =
        Tile(size, distances.filterValues { it.isNotEmpty() })

    private fun part1(input: String): Long {
        val rooms = parseInput(input).associateBy { it.name }
        val cache = mutableMapOf<Pair<RoomName, ExpansionLevel>, Tile>()

        fun tile(name: RoomName, level: ExpansionLevel): Tile = cache.getOrPut(name to level) {
            val [_, recursiveLayout, mundaneLayout] = rooms.getValue(name)
            if (level == 0) {
                roomTile(mundaneLayout)
            } else {
                val children = recursiveLayout.flatten().toSet().associateWith { tile(it, level - 1) }
                composeTile(recursiveLayout, children)
            }
        }

        val workshop = tile(WORKSHOP, EXPANSIONS + 1)
        return workshop.distances
            .filterKeys { it.side == Side.LEFT }
            .values
            .flatMap { fromLeft -> fromLeft.filterKeys { it.side == Side.RIGHT }.values }
            .min()
    }

    fun main() {
        val input = readEntireInput("Day12")
        val testInput = readEntireInput("Day12_test")
        checkAnswer(part1(testInput), 19472200)
        println(part1(input))
    }

    private data class Room(val name: RoomName, val recursiveLayout: List<List<RoomName>>, val mundaneLayout: List<List<Boolean>>)

    private enum class Side(val offset: DirectionOffset) {
        LEFT(DirectionOffset.LEFT), RIGHT(DirectionOffset.RIGHT), UP(DirectionOffset.UP), DOWN(DirectionOffset.DOWN);

        val opposite: Side
            get() = when (this) {
                LEFT -> RIGHT
                RIGHT -> LEFT
                UP -> DOWN
                DOWN -> UP
            }

        fun positionAlong(yx: YX): Int = if (this == LEFT || this == RIGHT) yx.y else yx.x
    }

    private data class Door(val side: Side, val pos: Long) {
        val facing: Door
            get() = Door(side.opposite, pos)
    }

    private data class Tile(val size: Long, val distances: Map<Door, Map<Door, Long>>)

    private data class Node(val location: YX, val door: Door)

    private typealias ExpansionLevel = Int
    private typealias RoomName = Char
}

fun main() = Day12.main()
