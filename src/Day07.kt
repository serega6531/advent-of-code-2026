import com.microsoft.z3.*

object Day07 {
    private fun solve(input: List<String>, target: LocationName): YX = Context().use { ctx ->
        val instructions = relevantInstructions(input.map { Instruction.parse(it) }, target)
        val vars = (instructions.flatMap { it.dependencies + it.name } + target)
            .distinct()
            .associateWith {
                mapOf(
                    Dimension.Y to ctx.mkIntConst("${it}_y"),
                    Dimension.X to ctx.mkIntConst("${it}_x")
                )
            }

        fun getVariable(name: LocationName, dimension: Dimension) = vars.getValue(name).getValue(dimension)

        val solver = ctx.mkSolver()
        instructions.forEach {
            solver.add(*it.toZ3(ctx, ::getVariable).toTypedArray())
        }

        check(solver.check() == Status.SATISFIABLE) { "no integer solution" }
        val model = solver.model

        val y = model.eval(getVariable(target, Dimension.Y), true).asInt()
        val x = model.eval(getVariable(target, Dimension.X), true).asInt()
        return YX(y, x)
    }

    private fun part1(input: List<String>): YX {
        return solve(input, "SHOVEL")
    }

    private fun part2(input: List<String>): YX {
        return solve(input, "X")
    }

    fun main() {
        val input = readInput("Day07")
        val testInput = readInput("Day07_test")
        checkAnswer(part1(testInput), YX(10185, 13797))
        println(part1(input))

        println(part2(input))
    }

    private fun Expr<IntSort>.asInt() = (this as IntNum).int

    private fun relevantInstructions(instructions: List<Instruction>, target: LocationName): List<Instruction> {
        var remaining = instructions
        while (true) {
            val used = remaining.flatMap { it.dependencies }.toSet() + target
            val clueCount = remaining.groupingBy { it.name }.eachCount()
            val irrelevant = remaining.filter { it.name !in used && clueCount.getValue(it.name) == 1 }
            if (irrelevant.isEmpty()) return remaining
            remaining = remaining - irrelevant.toSet()
        }
    }

    private sealed interface Instruction {

        val name: LocationName
        val dependencies: List<LocationName>
        fun toZ3(ctx: Context, getVariable: (LocationName, Dimension) -> IntExpr): List<BoolExpr>

        data class Exact(
            override val name: LocationName,
            val location: YX
        ) : Instruction {
            override val dependencies: List<LocationName>
                get() = emptyList()

            override fun toZ3(ctx: Context, getVariable: (LocationName, Dimension) -> IntExpr): List<BoolExpr> =
                listOf(
                    ctx.mkEq(getVariable(name, Dimension.Y), ctx.mkInt(location.y)),
                    ctx.mkEq(getVariable(name, Dimension.X), ctx.mkInt(location.x))
                )
        }

        data class Relative(
            override val name: LocationName,
            val offset: DirectionOffset,
            val from: LocationName
        ) : Instruction {
            override val dependencies: List<LocationName>
                get() = listOf(from)

            override fun toZ3(ctx: Context, getVariable: (LocationName, Dimension) -> IntExpr): List<BoolExpr> =
                listOf(
                    ctx.mkEq(
                        getVariable(name, Dimension.Y),
                        ctx.mkAdd(getVariable(from, Dimension.Y), ctx.mkInt(offset.stepDy))
                    ),
                    ctx.mkEq(
                        getVariable(name, Dimension.X),
                        ctx.mkAdd(getVariable(from, Dimension.X), ctx.mkInt(offset.stepDx))
                    )
                )
        }

        data class Between(
            override val name: LocationName,
            val from1: LocationName,
            val from2: LocationName
        ) : Instruction {
            override val dependencies: List<LocationName>
                get() = listOf(from1, from2)

            override fun toZ3(ctx: Context, getVariable: (LocationName, Dimension) -> IntExpr): List<BoolExpr> =
                listOf(
                    ctx.mkEq(
                        ctx.mkMul(ctx.mkInt(2), getVariable(name, Dimension.Y)),
                        ctx.mkAdd(getVariable(from1, Dimension.Y), getVariable(from2, Dimension.Y))
                    ),
                    ctx.mkEq(
                        ctx.mkMul(ctx.mkInt(2), getVariable(name, Dimension.X)),
                        ctx.mkAdd(getVariable(from1, Dimension.X), getVariable(from2, Dimension.X))
                    )
                )
        }

        companion object {
            private val patterns = mapOf<Regex, (MatchResult.Destructured) -> Instruction>(
                Regex("""([A-Z]+) is at (\d+),(\d+)""") to { [name, y, x] ->
                    Exact(name, YX(y.toInt(), x.toInt()))
                },
                Regex("""([A-Z]+) is (\+?-?\d+),(\+?-?\d+) from ([A-Z]+)""") to { [name, dy, dx, from] ->
                    Relative(name, DirectionOffset(dy.toInt(), dx.toInt()), from)
                },
                Regex("""([A-Z]+) is between ([A-Z]+) and ([A-Z]+)""") to { [name, from1, from2] ->
                    Between(name, from1, from2)
                }
            )

            fun parse(line: String): Instruction {
                return patterns.firstNotNullOf {
                    it.key.matchEntire(line)?.let { match -> it.value(match.destructured) }
                }
            }
        }
    }

    private enum class Dimension { Y, X }
}

fun main() = Day07.main()

private typealias LocationName = String

