package org.example.service;

import org.example.domain.LogEntry;
import org.example.domain.LogLevel;
import org.example.exception.FileReadException;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class LogReaderService {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<LogEntry> readFromFile(String filePath) {
        try {
            Path path = Paths.get(filePath);

            if (!Files.exists(path)) {
                throw new FileReadException("Файл не найден: " + filePath, null);
            }

            if (filePath.endsWith(".zip")) {
                return readFromZip(path);
            } else if (filePath.endsWith(".log")) {
                return readPlainText(path);
            } else {
                throw new FileReadException("Неподдерживаемый формат. Используйте .log или .zip", null);
            }
        } catch (IOException e) {
            throw new FileReadException("Ошибка чтения файла: " + filePath, e);
        }
    }

    private List<LogEntry> readPlainText(Path path) throws IOException {
        List<LogEntry> entries = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                LogEntry entry = parseLine(line);
                if (entry != null) entries.add(entry);
            }
        }
        return entries;
    }

    // ✅ ИСПРАВЛЕННЫЙ метод чтения из ZIP — более надёжный
    private List<LogEntry> readFromZip(Path zipPath) throws IOException {
        List<LogEntry> entries = new ArrayList<>();

        try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(zipPath))) {
            ZipEntry entry;

            while ((entry = zip.getNextEntry()) != null) {
                // Ищем первый файл с расширением .log
                if (entry.getName().endsWith(".log")) {

                    // Читаем байты из ZipInputStream в память
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    byte[] data = new byte[4096];
                    int nRead;

                    while ((nRead = zip.read(data, 0, data.length)) != -1) {
                        buffer.write(data, 0, nRead);
                    }

                    // Преобразуем байты в строки и парсим
                    String content = buffer.toString("UTF-8");
                    String[] lines = content.split("\n");

                    for (String line : lines) {
                        LogEntry log = parseLine(line);
                        if (log != null) {
                            entries.add(log);
                        }
                    }

                    // Закрываем текущую запись и выходим (используем только первый .log)
                    zip.closeEntry();
                    break;
                }
                zip.closeEntry();
            }
        }
        return entries;
    }

    private LogEntry parseLine(String line) {
        try {
            if (line == null || line.trim().isEmpty()) return null;

            line = line.trim();

            // Разбиваем строку: дата время уровень сообщение
            String[] parts = line.split(" ", 4);
            if (parts.length < 4) return null;

            String datePart = parts[0];           // 2026-04-16
            String timePart = parts[1];           // 10:27:30.959
            String levelStr = parts[2].toUpperCase(); // INFO
            String message = parts[3];            // остальное сообщение


            String timeWithoutMillis = timePart.contains(".")
                    ? timePart.substring(0, timePart.indexOf('.'))
                    : timePart;

            // Парсим дату и время
            LocalDateTime timestamp = LocalDateTime.parse(
                    datePart + " " + timeWithoutMillis,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            );

            // Парсим уровень лога
            LogLevel level = LogLevel.valueOf(levelStr);

            return new LogEntry(timestamp, level, message);

        } catch (Exception e) {
            return null;
        }
    }
}