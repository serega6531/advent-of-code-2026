import com.google.ortools.Loader
import com.google.ortools.sat.*
import kotlin.math.sqrt

object Day06 {
    private fun buildEdges(input: List<String>): Map<LightId, Set<LightId>> {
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

    private fun part2(input: List<String>, knownCoordinates: Map<LightId, YX>, targetLight: LightId): YX {
        Loader.loadNativeLibraries()
        val model = CpModel()

        val edges = buildEdges(input)
        val lights = edges.keys

        val (firstAnchor, firstYx) = knownCoordinates.entries.first()
        val radius = computeDistances(edges, firstAnchor).values.max().toLong()
        val xs = lights.associateWith { model.newIntVar(firstYx.x - radius, firstYx.x + radius, "x$it") }
        val ys = lights.associateWith { model.newIntVar(firstYx.y - radius, firstYx.y + radius, "y$it") }

        fun diff(a: IntVar, b: IntVar) = LinearExpr.newBuilder().add(a).addTerm(b, -1).build()

        fun dist(a: LightId, b: LightId, distance: Int) {
            val dx = model.newIntVar(0, distance.toLong(), "")
            val dy = model.newIntVar(0, distance.toLong(), "")
            model.addAbsEquality(dx, diff(xs.getValue(a), xs.getValue(b)))
            model.addAbsEquality(dy, diff(ys.getValue(a), ys.getValue(b)))
            model.addEquality(LinearExpr.newBuilder().add(dx).add(dy).build(), distance.toLong())
        }

        knownCoordinates.forEach { (light, yx) ->
            model.addEquality(xs.getValue(light), yx.x.toLong())
            model.addEquality(ys.getValue(light), yx.y.toLong())
        }
        knownCoordinates.keys.forEach { anchor ->
            computeDistances(edges, anchor).forEach { (light, distance) ->
                if (light != anchor) dist(anchor, light, distance)
            }
        }
        edges.forEach { (light, neighbors) ->
            neighbors.filter { light < it }.forEach { dist(light, it, 1) }
        }

        val solver = CpSolver()
        val status = solver.solve(model)
        check(status == CpSolverStatus.OPTIMAL || status == CpSolverStatus.FEASIBLE) { "No solution: $status" }

        return YX(solver.value(ys.getValue(targetLight)).toInt(), solver.value(xs.getValue(targetLight)).toInt())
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
            ), YX(22, 12)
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
}

fun main() = Day06.main()

private typealias LightId = Int

