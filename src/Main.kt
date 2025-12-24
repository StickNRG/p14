import java.io.File

fun main() {
    val filename = "user_strings.txt"

    // Сбор строк от пользователя
    val lines = collectUserLines()

    if (lines.isEmpty()) {
        println("Не было введено ни одной строки.")
        return
    }

    // Запись в файл
    writeToFile(filename, lines)

    // Чтение и вывод информации
    displayFileContent(filename)

    // Замена строки
    replaceLineInFile(filename, lines.size)
}

fun collectUserLines(): List<String> {
    val lines = mutableListOf<String>()

    println("=== Ввод строк ===")

    while (true) {
        print("Добавить строку? (да/нет): ")
        when (readlnOrNull()?.trim()?.lowercase()) {
            "да", "д", "y", "yes" -> {
                print("Введите строку: ")
                val line = readlnOrNull()?.trim() ?: ""

                // Проверка на пустую первую строку
                if (lines.isEmpty() && line.isEmpty()) {
                    println("Ошибка: первая строка не может быть пустой!")
                    continue
                }

                lines.add(line)
            }
            else -> break
        }
    }

    // Убираем пустые строки в конце
    return lines.dropLastWhile { it.isEmpty() }
}

fun writeToFile(filename: String, lines: List<String>) {
    File(filename).bufferedWriter().use { writer ->
        lines.forEachIndexed { index, line ->
            writer.write(line)
            if (index < lines.size - 1) writer.newLine()
        }
    }
}

fun displayFileContent(filename: String) {
    val file = File(filename)
    if (!file.exists()) {
        println("Файл не найден!")
        return
    }

    val lines = file.readLines()
    if (lines.isEmpty()) {
        println("Файл пуст!")
        return
    }

    println("\n=== Содержимое файла ===")
    lines.forEachIndexed { i, line -> println("${i + 1}: $line") }

    val wordCounts = lines.map { it.split("\\s+".toRegex()).count { w -> w.isNotBlank() } }

    println("\n=== Статистика ===")
    println("Количество строк: ${lines.size}")
    println("Макс. слов в строке: ${wordCounts.maxOrNull() ?: 0}")
    println("Мин. слов в строке: ${wordCounts.minOrNull() ?: 0}")
}

fun replaceLineInFile(filename: String, totalLines: Int) {
    println("\n=== Замена строки ===")

    print("Заменить строку? (да/нет): ")
    if (!readlnOrNull()?.trim()?.lowercase().let { it in listOf("да", "д", "y", "yes") }) {
        return
    }

    print("Номер строки (1-$totalLines): ")
    val lineNum = readlnOrNull()?.toIntOrNull() ?: return

    if (lineNum !in 1..totalLines) {
        println("Неверный номер строки!")
        return
    }

    print("Новая строка: ")
    val newLine = readlnOrNull()?.trim() ?: ""

    if (lineNum == 1 && newLine.isEmpty()) {
        println("Ошибка: первая строка не может быть пустой!")
        return
    }

    // Читаем текущее содержимое
    val lines = File(filename).readLines().toMutableList()

    // Заменяем строку
    lines[lineNum - 1] = newLine

    // Убираем пустые строки в конце
    val cleanedLines = lines.dropLastWhile { it.isEmpty() }

    // Записываем обратно
    writeToFile(filename, cleanedLines)

    // Показываем результат
    println("\n=== Результат замены ===")
    cleanedLines.forEachIndexed { i, line ->
        val words = line.split("\\s+".toRegex()).count { it.isNotBlank() }
        println("${i + 1}: $line (слов: $words)")
    }
}