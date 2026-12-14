package kz.ektu.mwt.lab9.toleuzhanova.dina;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Lab9App {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println();
            System.out.println("===== Лабораторная работа 9, вариант 1 =====");
            System.out.println("1. Задача 1: статистика баллов студентов");
            System.out.println("2. Задача 2: частота слов");
            System.out.println("3. Показать отчёт по студентам (students_report.txt)");
            System.out.println("4. Показать лог ошибок (students_errors.log)");
            System.out.println("5. Показать частоту слов (word_freq.txt)");
            System.out.println("0. Выход");
            System.out.print("Ваш выбор: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        new StudentStatistics().run();
                        break;
                    case "2":
                        new WordFrequency().run();
                        break;
                    case "3":
                        printFile(Paths.get("resources", "students_report.txt"));
                        break;
                    case "4":
                        printFile(Paths.get("resources", "students_errors.log"));
                        break;
                    case "5":
                        printFile(Paths.get("resources", "word_freq.txt"));
                        break;
                    case "0":
                        running = false;
                        System.out.println("Работа завершена");
                        break;
                    default:
                        System.out.println("Ошибка: пункта \"" + choice + "\" нет в меню");
                }
            } catch (NoSuchFileException e) {
                System.out.println("Ошибка: файл не найден - " + e.getFile());
            } catch (IOException e) {
                System.out.println("Ошибка ввода-вывода: " + e.getMessage());
            }
        }
    }

    private static void printFile(Path path) throws IOException {
        System.out.println("--- " + path + " ---");
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            System.out.println(line);
        }
    }
}
