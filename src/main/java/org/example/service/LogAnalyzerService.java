package org.example.service;

import org.example.domain.LogEntry;
import org.example.domain.LogLevel;
import org.example.util.LogFilter;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class LogAnalyzerService {

    public List<LogEntry> filter(List<LogEntry> logs, LogFilter filter) {
        return logs.stream()
                .filter(filter::matches)
                .sorted(filter.order == LogFilter.Order.ASC
                        ? Comparator.comparing(LogEntry::getTimestamp)
                        : Comparator.comparing(LogEntry::getTimestamp).reversed())
                .collect(Collectors.toList());
    }

    public String generateReport(List<LogEntry> logs) {
        StringBuilder sb = new StringBuilder();

        sb.append("=== ОТЧЁТ ПО ЛОГАМ ===\n\n");

        sb.append("📊 Всего логов: ").append(logs.size()).append("\n\n");

        sb.append("📈 По уровням:\n");
        Map<LogLevel, Long> byLevel = logs.stream()
                .collect(Collectors.groupingBy(LogEntry::getLevel, Collectors.counting()));
        for (LogLevel level : LogLevel.values()) {
            long count = byLevel.getOrDefault(level, 0L);
            sb.append("  ").append(level).append(": ").append(count).append("\n");
        }
        sb.append("\n");

        if (!logs.isEmpty()) {
            LocalDateTime min = logs.stream()
                    .map(LogEntry::getTimestamp)
                    .min(Comparator.naturalOrder()).get();
            LocalDateTime max = logs.stream()
                    .map(LogEntry::getTimestamp)
                    .max(Comparator.naturalOrder()).get();
            sb.append("⏰ Период:\n")
                    .append("  Старт: ").append(min).append("\n")
                    .append("  Конец: ").append(max).append("\n\n");
        }

        sb.append("📅 По дням:\n");
        Map<LocalDate, Long> byDay = logs.stream()
                .collect(Collectors.groupingBy(LogEntry::getDate, Collectors.counting()));
        byDay.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> sb.append("  ").append(e.getKey()).append(": ").append(e.getValue()).append("\n"));
        sb.append("\n");

        sb.append("❌ Самый ошибочный день:\n");
        Map<LocalDate, Long> errorsByDay = logs.stream()
                .filter(e -> e.getLevel() == LogLevel.ERROR)
                .collect(Collectors.groupingBy(LogEntry::getDate, Collectors.counting()));
        if (!errorsByDay.isEmpty()) {
            LocalDate worstDay = Collections.max(errorsByDay.entrySet(),
                    Map.Entry.comparingByValue()).getKey();
            sb.append("  ").append(worstDay).append(" (").append(errorsByDay.get(worstDay)).append(" ошибок)\n");
        } else {
            sb.append("  Нет ошибок\n");
        }
        sb.append("\n");

        sb.append("🔝 Топ сообщений:\n");
        Map<String, Long> messageCount = logs.stream()
                .collect(Collectors.groupingBy(LogEntry::getMessage, Collectors.counting()));
        messageCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .forEach(e -> sb.append("  ").append(e.getKey()).append(" — ").append(e.getValue()).append("\n"));

        return sb.toString();
    }

    public void saveReport(String report, String outputPath) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(outputPath))) {
            writer.write(report);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка сохранения отчёта: " + outputPath, e);
        }
    }
}