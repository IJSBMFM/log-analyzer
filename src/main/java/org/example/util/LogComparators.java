package org.example.util;

import org.example.domain.LogEntry;

import java.util.Comparator;

public class LogComparators {
    public static Comparator<LogEntry> byTimestampAsc() {
        return Comparator.comparing(LogEntry::getTimestamp);
    }

    public static Comparator<LogEntry> byTimestampDesc() {
        return Comparator.comparing(LogEntry::getTimestamp).reversed();
    }
}