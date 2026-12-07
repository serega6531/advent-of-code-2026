fun main() {
    fun solve(input: List<String>, target: LocationName): YX {
        val instructions = input.map { Instruction.parse(it) }.associateBy { it.name }
        val found = mutableMapOf<LocationName, YX>()

        fun evaluate(name: LocationName): YX {
            found[name]?.let { return it }
            return when (val instruction = instructions.getValue(name)) {
                is Instruction.Exact -> instruction.location
                is Instruction.Relative -> evaluate(instruction.from) + instruction.offset
                is Instruction.Between -> {
                    val location1 = evaluate(instruction.from1)
                    val location2 = evaluate(instruction.from2)
                    YX((location1.y + location2.y) / 2, (location1.x + location2.x) / 2)
                }
            }.also { found[name] = it }
        }

        return evaluate(target)
    }

    fun part1(input: List<String>): YX {
        return solve(input, "SHOVEL")
    }

    fun part2(input: List<String>): YX = TODO()

    val input = readInput("Day07")
    val testInput = readInput("Day07_test")
    checkAnswer(part1(testInput), YX(10185, 13797))
    println(part1(input))

    println(part2(input))
}

private sealed interface Instruction {

    val name: LocationName
    val dependencies: List<LocationName>

    data class Exact(
        override val name: LocationName,
        val location: YX
    ) : Instruction {
        override val dependencies: List<LocationName>
            get() = emptyList()
    }

    data class Relative(
        override val name: LocationName,
        val offset: DirectionOffset,
        val from: LocationName
    ) : Instruction {
        override val dependencies: List<LocationName>
            get() = listOf(from)
    }

    data class Between(
        override val name: LocationName,
        val from1: LocationName,
        val from2: LocationName
    ) : Instruction {
        override val dependencies: List<LocationName>
            get() = listOf(from1, from2)
    }

    companion object {
        private val patterns = mapOf<Regex, (MatchResult.Destructured) -> Instruction>(
            Regex("""([A-Z]+) is at (\d+),(\d+)""") to { (name, y, x) ->
                Exact(name, YX(y.toInt(), x.toInt()))
            },
            Regex("""([A-Z]+) is (\+?-?\d+),(\+?-?\d+) from ([A-Z]+)""") to { (name, dy, dx, from) ->
                Relative(name, DirectionOffset(dy.toInt(), dx.toInt()), from)
            },
            Regex("""([A-Z]+) is between ([A-Z]+) and ([A-Z]+)""") to { (name, from1, from2) ->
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

private typealias LocationName = String