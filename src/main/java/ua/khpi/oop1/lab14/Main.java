package ua.khpi.oop1.lab14;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import ua.khpi.oop1.lab14.ui.ConsoleAdapter;

/**
 * Точка входу консольної програми.
 * Командний цикл читає рядки зі стандартного вводу, передає їх адаптеру і друкує відповідь. Цикл завершується командою {@code exit} або кінцем вводу; помилкова команда не завершує сеанс.
 */
public final class Main {
    private Main() { }

    /**
     * Запускає командний цикл.
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        ConsoleAdapter adapter = new ConsoleAdapter();
        PrintStream console = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (true) {
                console.print("> ");
                if (!scanner.hasNextLine()) {
                    console.println();
                    break;
                }
                String line = scanner.nextLine().replace("\uFEFF", "").strip();
                if (line.equals("exit")) {
                    break;
                }
                console.println(adapter.execute(line));
            }
        }
    }
}