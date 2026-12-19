import kotlin.math.sign
import kotlin.math.sqrt

object Day06 {
    private fun buildEdges(input: List<String>): Map<LightId, Set<LightId>> {
        val edges = mutableMapOf<LightId, MutableSet<LightId>>()

        input.map { it.split("-") }
            .map { [left, right] -> left to right.split(",") }
            .flatMap { [left, rights] -> rights.map { left.toInt() to it.toInt() } }
            .forEach { [left, right] ->
                edges.computeIfAbsent(left) { mutableSetOf() }.add(right)
                edges.computeIfAbsent(right) { mutableSetOf() }.add(left)
            }

        return edges
    }

    private fun computeDistances(edges: Map<LightId, Set<LightId>>, start: LightId): Map<LightId, Int> {
        val distances = mutableMapOf<LightId, Int>()
        val queue = ArrayDeque<LightId>()

        distances[start] = 0
        queue.add(start)

        while (queue.isNotEmpty()) {
            val light = queue.removeFirst()
            val distance = distances.getValue(light)
            edges.getValue(light).forEach { neighbor ->
                if (!distances.containsKey(neighbor)) {
                    distances[neighbor] = distance + 1
                    queue.add(neighbor)
                }
            }
        }

        return distances
    }

    private fun part1(input: List<String>): LightId {
        val edges = buildEdges(input)

        val squareSide = sqrt(edges.size.toDouble()).toInt()
        val centerDistance = squareSide - 1
        val corner1 = edges.entries.first { it.value.size == 2 }.key
        val distances1 = computeDistances(edges, corner1)
        val corner2 = edges.entries.first { it.value.size == 2 && distances1.getValue(it.key) == squareSide - 1 }.key
        val distances2 = computeDistances(edges, corner2)

        return edges.keys
            .single { distances1.getValue(it) == centerDistance && distances2.getValue(it) == centerDistance }
    }

    private fun layOutSquare(edges: Map<LightId, Set<LightId>>): Map<LightId, YX> {
        val side = sqrt(edges.size.toDouble()).toInt()
        return layOutLayer(edges, edges.keys, findOuterCorners(edges, side), offset = 0, side)
    }

    private fun layOutLayer(
        edges: Map<LightId, Set<LightId>>,
        lights: Set<LightId>,
        cornerLights: List<LightId>,
        offset: Int,
        side: Int,
    ): Map<LightId, YX> {
        if (side == 1) return mapOf(cornerLights.first() to YX(offset, offset))

        val last = offset + side - 1
        val cornerPositions = listOf(YX(offset, offset), YX(offset, last), YX(last, last), YX(last, offset))
        val corners = cornerLights.zip(cornerPositions) { light, yx -> Corner(yx, computeDistances(edges, light)) }

        val ring = corners.zip(corners.drop(1) + corners.first())
            .map { [from, to] -> layOutSide(lights, from, to, length = side - 1) }
            .reduce { acc, sideLights -> acc + sideLights }

        // Each corner of the inner square is the free light diagonally next to the corner of this ring
        val innerLights = lights - ring.keys
        val innerCornerLights = corners.map { corner -> innerLights.single { corner.distances.getValue(it) == 2 } }
        return ring + layOutLayer(edges, innerLights, innerCornerLights, offset + 1, side - 2)
    }

    private fun layOutSide(lights: Set<LightId>, from: Corner, to: Corner, length: Int): Map<LightId, YX> {
        val (stepDy, stepDx) = DirectionOffset((to.yx.y - from.yx.y).sign, (to.yx.x - from.yx.x).sign)

        // A light is on the side exactly when it's on the shortest path between the corners
        return lights
            .filter { from.distances.getValue(it) + to.distances.getValue(it) == length }
            .associateWith {
                val distance = from.distances.getValue(it)
                from.yx + DirectionOffset(stepDy * distance, stepDx * distance)
            }
    }

    private data class Corner(val yx: YX, val distances: Map<LightId, Int>)

    private fun findOuterCorners(edges: Map<LightId, Set<LightId>>, side: Int): List<LightId> {
        val candidates = edges.filterValues { it.size == 2 }.keys
        val first = candidates.first()
        val distances = computeDistances(edges, first)
        val [adjacent1, adjacent2] = candidates.filter { distances.getValue(it) == side - 1 }
        val opposite = candidates.single { distances.getValue(it) == 2 * (side - 1) }
        return listOf(first, adjacent1, opposite, adjacent2)
    }

    private fun findTransform(layout: Map<LightId, YX>, knownCoordinates: Map<LightId, YX>): (YX) -> YX {
        val [anchor, anchorYx] = knownCoordinates.entries.first()
        val [actualY, actualX] = anchorYx

        val orientations: List<(YX) -> YX> = listOf(
            { (y, x) -> YX(y, x) },
            { (y, x) -> YX(y, -x) },
            { (y, x) -> YX(-y, x) },
            { (y, x) -> YX(-y, -x) },
            { (y, x) -> YX(x, y) },
            { (y, x) -> YX(x, -y) },
            { (y, x) -> YX(-x, y) },
            { (y, x) -> YX(-x, -y) },
        )

        val candidates = orientations.map { orient ->
            val [orientedY, orientedX] = orient(layout.getValue(anchor))
            val shift = DirectionOffset(actualY - orientedY, actualX - orientedX)
            val transform = { p: YX -> orient(p) + shift }
            transform
        }

        return candidates.first { transform ->
            knownCoordinates.all { [light, yx] -> transform(layout.getValue(light)) == yx }
        }
    }

    private fun part2(input: List<String>, knownCoordinates: Map<LightId, YX>, targetLight: LightId): String {
        val layout = layOutSquare(buildEdges(input))
        val toActual = findTransform(layout, knownCoordinates)
        return toActual(layout.getValue(targetLight)).asXY()
    }

    fun main() {
        val input = readInput("Day06")
        val testInput = readInput("Day06_test")
        checkAnswer(part1(testInput), 6)
        println(part1(input))

        checkAnswer(
            part2(
                testInput,
                mapOf(
                    1 to YX(20, 11),
                    2 to YX(22, 10),
                    3 to YX(20, 12)
                ),
                7
            ), "12,22"
        )
        println(
            part2(
                input,
                mapOf(
                    1 to YX(30, 47),
                    2 to YX(59, 29),
                    3 to YX(35, 56)
                ),
                2026
            )
        )
    }

    private fun YX.asXY() = "$x,$y"

    private typealias LightId = Int
}

fun main() = Day06.main()
