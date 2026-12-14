package kz.ektu.mwt.lab9.toleuzhanova.dina;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class WordFrequency {
    private static final Path TEXT = Paths.get("resources", "text.txt");
    private static final Path STOPWORDS = Paths.get("resources", "stopwords.txt");
    private static final Path RESULT = Paths.get("resources", "word_freq.txt");
    private static final int MIN_LENGTH = 4;

    public void run() throws IOException {
        Set<String> stopWords = loadStopWords();
        String text = Files.readString(TEXT, StandardCharsets.UTF_8).toLowerCase();

        Map<String, Integer> frequency = new HashMap<>();
        for (String word : text.split("[^\\p{L}\\p{N}-]+")) {
            word = word.replaceAll("^-+|-+$", ""); // убираем дефисы по краям слова
            if (word.length() >= MIN_LENGTH && !stopWords.contains(word)) {
                increment(frequency, word);
            }
        }

        // сортировка: по убыванию частоты, при равенстве - по алфавиту
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(frequency.entrySet());
        entries.sort((a, b) -> {
            int byCount = Integer.compare(b.getValue(), a.getValue());
            if (byCount != 0) {
                return byCount;
            }
            return a.getKey().compareTo(b.getKey());
        });

        try (BufferedWriter out = Files.newBufferedWriter(RESULT, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, Integer> entry : entries) {
                out.write(entry.getKey() + " - " + entry.getValue());
                out.newLine();
            }
        }

        System.out.println("Стоп-слов загружено: " + stopWords.size());
        System.out.println("Разных слов длиной от " + MIN_LENGTH + " букв: " + entries.size());
        System.out.println("Самые частые слова:");
        for (int i = 0; i < 10 && i < entries.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + entries.get(i).getKey() + " - " + entries.get(i).getValue());
        }
        System.out.println("Результат записан в " + RESULT);
    }

    // generic-метод
    public static <K> void increment(Map<K, Integer> map, K key) {
        map.put(key, map.getOrDefault(key, 0) + 1);
    }

    private Set<String> loadStopWords() throws IOException {
        Set<String> result = new HashSet<>();
        for (String line : Files.readAllLines(STOPWORDS, StandardCharsets.UTF_8)) {
            String word = line.trim().toLowerCase();
            if (!word.isEmpty()) {
                result.add(word);
            }
        }
        return result;
    }
}