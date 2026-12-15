import com.google.common.collect.DiscreteDomain
import com.google.common.collect.Range
import com.google.common.collect.RangeSet
import com.google.common.collect.TreeRangeSet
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
            add != null -> Instruction(Operation.Add(add), condition)
            sub != null -> Instruction(Operation.SubtractFrom(sub), condition)
            else -> error("bad line: $line")
        }
    }

    private fun parseInput(input: List<String>): List<Instruction> = input.map { parseInstruction(it) }

    private fun part1(input: List<String>): BigInteger =
        parseInput(input).fold(BigInteger("2026")) { acc, instruction -> instruction(acc) }

    private fun part2(input: List<String>): BigInteger {
        val domain = DiscreteDomain.bigIntegers()

        fun getPreviousValues(instruction: Instruction, current: RangeSet<BigInteger>): RangeSet<BigInteger> {
            val mapped = TreeRangeSet.create<BigInteger>()
            for (range in current.asRanges()) {
                val a = instruction.operation.invert(range.lowerEndpoint())
                val b = instruction.operation.invert(range.upperEndpoint() - BigInteger.ONE)
                mapped.add(Range.closed(minOf(a, b), maxOf(a, b)).canonical(domain))
            }

            val condition = instruction.condition ?: return mapped

            val (conditionHolds, conditionFails) = when (condition.comparison) {
                Comparison.LESS -> Range.lessThan(condition.threshold) to Range.atLeast(condition.threshold)
                Comparison.GREATER -> Range.greaterThan(condition.threshold) to Range.atMost(condition.threshold)
            }

            val result = TreeRangeSet.create<BigInteger>()
            result.addAll(mapped.subRangeSet(conditionHolds.canonical(domain)))
            result.addAll(current.subRangeSet(conditionFails.canonical(domain)))
            return result
        }

        val instructions = parseInput(input)

        val start = TreeRangeSet.create<BigInteger>().apply {
            add(Range.singleton(BigInteger("2026")).canonical(domain))
        }

        val values = instructions.reversed().fold<Instruction, RangeSet<BigInteger>>(start) { acc, instruction ->
            getPreviousValues(instruction, acc)
        }
        return values.asRanges().sumOf { it.upperEndpoint() - it.lowerEndpoint() }
    }

    fun main() {
        val input = readInput("Day11")
        val testInput = readInput("Day11_test")
        checkAnswer(part1(testInput), BigInteger("3545"))
        println(part1(input))

        checkAnswer(part2(testInput), BigInteger("40"))
        println(part2(input))
    }

    private sealed interface Operation : (BigInteger) -> BigInteger {
        fun invert(result: BigInteger): BigInteger

        data class Add(val c: BigInteger) : Operation {
            override fun invoke(acc: BigInteger): BigInteger = acc + c
            override fun invert(result: BigInteger): BigInteger = result - c
        }

        data class SubtractFrom(val c: BigInteger) : Operation {
            override fun invoke(acc: BigInteger): BigInteger = c - acc
            override fun invert(result: BigInteger): BigInteger = c - result
        }
    }

    private enum class Comparison { LESS, GREATER }

    private data class Condition(val comparison: Comparison, val threshold: BigInteger) : (BigInteger) -> Boolean {
        override fun invoke(acc: BigInteger): Boolean = when (comparison) {
            Comparison.LESS -> acc < threshold
            Comparison.GREATER -> acc > threshold
        }
    }

    private data class Instruction(val operation: Operation, val condition: Condition?) : (BigInteger) -> BigInteger {
        override fun invoke(acc: BigInteger): BigInteger {
            if (condition != null && !condition(acc)) return acc
            return operation(acc)
        }
    }
}

fun main() = Day11.main()
