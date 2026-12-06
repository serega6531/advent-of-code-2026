import kotlin.math.sqrt

fun main() {
    fun buildEdges(input: List<String>): Map<LightId, Set<LightId>> {
        val edges = mutableMapOf<LightId, MutableSet<LightId>>()

        input.map { it.split("-") }
            .map { (left, right) -> left to right.split(",") }
            .flatMap { (left, rights) -> rights.map { left.toInt() to it.toInt() } }
            .forEach { (left, right) ->
                edges.computeIfAbsent(left) { mutableSetOf() }.add(right)
                edges.computeIfAbsent(right) { mutableSetOf() }.add(left)
            }

        return edges
    }

    fun computeDistances(edges: Map<LightId, Set<LightId>>, start: LightId): Map<LightId, Int> {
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

    fun part1(input: List<String>): LightId {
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

    fun part2(input: List<String>): YX {
        TODO()
    }

    val input = readInput("Day06")
    val testInput = readInput("Day06_test")
    checkAnswer(part1(testInput), 6)
    println(part1(input))

    checkAnswer(part2(testInput), YX(22, 12))
    println(part2(input))
}

private typealias LightId = Int
