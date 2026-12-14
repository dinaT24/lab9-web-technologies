package kz.ektu.mwt.lab9.toleuzhanova.dina;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class StudentStatistics {
    private static final Path INPUT = Paths.get("resources", "students.txt");
    private static final Path ERRORS = Paths.get("resources", "students_errors.log");
    private static final Path REPORT = Paths.get("resources", "students_report.txt");

    public void run() throws IOException {
        List<String> lines = Files.readAllLines(INPUT, StandardCharsets.UTF_8);
        List<Student> students = new ArrayList<>();
        int errorCount = 0;

        // корректные записи попадают в список, ошибки в лог
        try (BufferedWriter log = Files.newBufferedWriter(ERRORS, StandardCharsets.UTF_8)) {
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    students.add(parseStudent(line));
                } catch (InvalidRecordException e) {
                    errorCount++;
                    log.write("Строка " + (i + 1) + ": \"" + line + "\" - " + e.getMessage());
                    log.newLine();
                }
            }
        }

        if (students.isEmpty()) {
            System.out.println("В файле нет корректных записей");
            return;
        }

        double totalAverage = getAverage(students);
        Map<String, Double> groupAverages = getGroupAverages(students);

        List<Student> sorted = new ArrayList<>(students);
        sorted.sort(Comparator.comparingDouble(Student::getScore).reversed()
                .thenComparing(Student::getFullName));

        List<Student> belowAverage = new ArrayList<>();
        for (Student s : sorted) {
            if (s.getScore() < totalAverage) {
                belowAverage.add(s);
            }
        }

        try (BufferedWriter out = Files.newBufferedWriter(REPORT, StandardCharsets.UTF_8)) {
            out.write("Общий средний балл: " + format(totalAverage));
            out.newLine();
            out.newLine();
            out.write("Средний балл по группам:");
            out.newLine();
            for (Map.Entry<String, Double> entry : groupAverages.entrySet()) {
                out.write(entry.getKey() + ": " + format(entry.getValue()));
                out.newLine();
            }
            out.newLine();
            out.write("Студенты по убыванию балла:");
            out.newLine();
            for (int i = 0; i < sorted.size(); i++) {
                out.write((i + 1) + ". " + sorted.get(i));
                out.newLine();
            }
            out.newLine();
            out.write("Студенты с баллом ниже общего среднего (" + format(totalAverage) + "):");
            out.newLine();
            for (Student s : belowAverage) {
                out.write(s.toString());
                out.newLine();
            }
        }

        System.out.println("Прочитано корректных записей: " + students.size() + ", ошибок: " + errorCount);
        System.out.println("Общий средний балл: " + format(totalAverage));
        System.out.println("Средний балл по группам:");
        for (Map.Entry<String, Double> entry : groupAverages.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + format(entry.getValue()));
        }
        System.out.println("Ниже среднего: " + belowAverage.size() + " студентов");
        System.out.println("Отчёт записан в " + REPORT + ", ошибки - в " + ERRORS);
    }

    // разбирает строку формата ФИО;группа;балл
    private Student parseStudent(String line) throws InvalidRecordException {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            throw new InvalidRecordException("ожидалось 3 поля, найдено " + parts.length);
        }
        String name = parts[0].trim();
        String group = parts[1].trim();
        if (name.isEmpty()) {
            throw new InvalidRecordException("не указано ФИО");
        }
        if (group.isEmpty()) {
            throw new InvalidRecordException("не указана группа");
        }
        double score;
        try {
            score = Double.parseDouble(parts[2].trim());
        } catch (NumberFormatException e) {
            throw new InvalidRecordException("балл не является числом: " + parts[2].trim());
        }
        if (score < 0 || score > 100) {
            throw new InvalidRecordException("балл должен быть от 0 до 100: " + parts[2].trim());
        }
        return new Student(name, group, score);
    }

    private double getAverage(List<Student> students) {
        double sum = 0;
        for (Student s : students) {
            sum += s.getScore();
        }
        return sum / students.size();
    }

    // TreeMap хранит группы отсортированными по названию
    private Map<String, Double> getGroupAverages(List<Student> students) {
        Map<String, List<Student>> byGroup = new TreeMap<>();
        for (Student s : students) {
            byGroup.computeIfAbsent(s.getGroup(), k -> new ArrayList<>()).add(s);
        }
        Map<String, Double> result = new TreeMap<>();
        for (Map.Entry<String, List<Student>> entry : byGroup.entrySet()) {
            result.put(entry.getKey(), getAverage(entry.getValue()));
        }
        return result;
    }

    private String format(double value) {
        return String.format("%.2f", value);
    }
}
