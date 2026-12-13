import java.math.BigInteger

object Day11 {
    private val lineRegex = Regex("""acc = (?:acc \+ (-?\d+)|(-?\d+) - acc)(?: if acc ([<>]) (-?\d+))?""")

    private fun parseInstruction(line: String): Instruction {
        val m = lineRegex.matchEntire(line) ?: error("bad line: $line")
        val add = m.groups[1]?.value?.toBigInteger()
        val sub = m.groups[2]?.value?.toBigInteger()
        val op = m.groups[3]?.value
        val threshold = m.groups[4]?.value?.toBigInteger()

        val condition = when (op) {
            null -> null
            "<" -> Condition(Comparison.LESS, checkNotNull(threshold))
            ">" -> Condition(Comparison.GREATER, checkNotNull(threshold))
            else -> error("bad line: $line")
        }

        return when {
            add != null -> Instruction(Operation.ADD, add, condition)
            sub != null -> Instruction(Operation.SUBTRACT_FROM, sub, condition)
            else -> error("bad line: $line")
        }
    }

    private fun parseInput(input: List<String>): List<Instruction> = input.map { parseInstruction(it) }

    private fun part1(input: List<String>): BigInteger =
        parseInput(input).fold(BigInteger("2026")) { acc, instruction -> instruction(acc) }

    private fun part2(input: List<String>): Int = TODO()

    fun main() {
        val input = readInput("Day11")
        val testInput = readInput("Day11_test")
        checkAnswer(part1(testInput), BigInteger("3545"))
        println(part1(input))

        checkAnswer(part2(testInput), 40)
        println(part2(input))
    }

    private enum class Operation { ADD, SUBTRACT_FROM }

    private enum class Comparison { LESS, GREATER }

    private data class Condition(val comparison: Comparison, val threshold: BigInteger): (BigInteger) -> Boolean {
        override fun invoke(acc: BigInteger): Boolean = when (comparison) {
            Comparison.LESS -> acc < threshold
            Comparison.GREATER -> acc > threshold
        }
    }

    private data class Instruction(val operation: Operation, val constant: BigInteger, val condition: Condition?): (BigInteger) -> BigInteger {
        override fun invoke(acc: BigInteger): BigInteger {
            if (condition != null && !condition(acc)) return acc
            return when (operation) {
                Operation.ADD -> acc + constant
                Operation.SUBTRACT_FROM -> constant - acc
            }
        }
    }
}

fun main() = Day11.main()
