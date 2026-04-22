package org.example.util;

import org.example.domain.LogEntry;
import org.example.domain.LogLevel;

import java.time.LocalDate;
import java.util.Set;

public class LogFilter {
    public enum Order { ASC, DESC }

    public LocalDate from;
    public LocalDate to;
    public Set<LogLevel> levels;
    public Order order;

    public LogFilter() {
        this.order = Order.ASC;
    }

    public boolean matches(LogEntry entry) {
        if (from != null && entry.getDate().isBefore(from)) {
            return false;
        }
        if (to != null && entry.getDate().isAfter(to)) {
            return false;
        }
        if (levels != null && !levels.isEmpty() && !levels.contains(entry.getLevel())) {
            return false;
        }
        return true;
    }
}