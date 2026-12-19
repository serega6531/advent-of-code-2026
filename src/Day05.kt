import kotlin.math.pow

object Day05 {
    private fun solve(input: String, maxPresses: Int?, maxDigits: Int?): Int {
        val buttons = input.split(" ").map(Button::parse)

        val resultsToPresses = mutableMapOf<Int, Int>()
        val maxValue = maxDigits?.let { 10.0.pow(it).toInt() - 1 }

        val queue = ArrayDeque<QueueItem>()
        queue.add(QueueItem(0, 0))

        while (queue.isNotEmpty()) {
            val (value, presses) = queue.removeFirst()

            if (resultsToPresses[value]?.let { it <= presses } == true || maxValue?.let { value > it } == true) {
                continue
            }

            resultsToPresses[value] = presses

            if (presses == maxPresses) {
                continue
            }

            buttons.forEach { button ->
                val nextValue = button.press(value)
                queue.add(QueueItem(nextValue, presses + 1))
            }
        }

        return resultsToPresses.keys.sum()
    }

    private fun part1(input: String): Int {
        return solve(input, 3, null)
    }

    private fun part2(input: String): Int {
        return solve(input, null, 4)
    }

    fun main() {
        val input = readEntireInput("Day05")
        val testInput = readEntireInput("Day05_test")
        checkAnswer(part1(testInput), 4268)
        println(part1(input))

        checkAnswer(part2(testInput), 35332647)
        println(part2(input))
    }

    private data class QueueItem(val value: Int, val presses: Int)

    private sealed interface Button {
        fun press(input: Int): Int

        companion object {
            fun parse(label: String): Button {
                val trimmed = label.removePrefix("[").removeSuffix("]")
                return when {
                    trimmed.toIntOrNull() != null -> Append(trimmed.toInt())
                    trimmed.startsWith('*') -> Multiply(trimmed.removePrefix("*").toInt())
                    trimmed.startsWith("/") -> Divide(trimmed.removePrefix("/").toInt())
                    trimmed.contains("->") -> trimmed.split("->").let { [a, b] -> Replace(a.single(), b.single()) }
                    trimmed == "oct" -> Octal
                    trimmed == "bksp" -> Backspace
                    else -> error("Unknown button $label")
                }
            }
        }

        data class Append(val value: Int) : Button {
            override fun press(input: Int): Int = input * 10 + value
        }

        data class Multiply(val value: Int) : Button {
            override fun press(input: Int): Int = input * value
        }

        data class Divide(val value: Int) : Button {
            override fun press(input: Int): Int = input / value
        }

        data class Replace(val from: Char, val to: Char) : Button {
            override fun press(input: Int): Int = input.toString().replace(from, to).toInt()
        }

        data object Octal : Button {
            override fun press(input: Int): Int = input.toString(8).toInt()
        }

        data object Backspace : Button {
            override fun press(input: Int): Int = input / 10
        }
    }
}

fun main() = Day05.main()

