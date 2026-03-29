package com.jclaw.memory;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.stream.Collectors;

@Component
public class MemoryTool {

    @Value("${workspace:./workspace}")
    private String workspace;

    @Tool(description = """
            Write a durable fact to long-term memory (MEMORY.md).
            Use this for permanent facts: user preferences, decisions, names,
            important context that should survive forever.
            Appends to the file — does NOT overwrite existing memory.
            Example: name, timezone, project names, recurring preferences.
            """)
    public String rememberFact(String fact) {
        try {
            Path memoryFile = Path.of(workspace, "context", "MEMORY.md");
            Files.createDirectories(memoryFile.getParent());

            String entry = "\n- " + fact;
            Files.writeString(memoryFile, entry,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return "Saved to MEMORY.md: " + fact;
        } catch (Exception e) {
            return "Error saving to MEMORY.md: " + e.getMessage();
        }
    }

    @Tool(description = """
            Read all permanent long-term memory from MEMORY.md.
            Call this at the start of every session.
            """)
    public String recallMemory() throws IOException {
        try {
            Path memoryFile = Path.of(workspace, "context", "MEMORY.md");
            if (!Files.exists(memoryFile)) return "No long-term memory yet.";
            return Files.readString(memoryFile);
        } catch (Exception e) {
            return "Error reading MEMORY.md.";
        }
    }

    @Tool(description = """
            Append a note to today's daily log (memory/YYYY-MM-DD.md).
            Use this for ephemeral context: what the user worked on today,
            decisions made this session, tasks completed, things mentioned in passing.
            """)
    public String logToday(String note) throws IOException {
        Path logFile = dailyLogPath(LocalDate.now());
        Files.createDirectories(logFile.getParent());

        String timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        String entry = "\n- [" + timestamp + "] " + note;
        Files.writeString(logFile, entry,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        return "Logged: " + note;
    }

    @Tool(description = """
            Read today's and yesterday's daily logs for recent context.
            Call this at the start of every session after recallMemory().
            """)
    public String recallRecentLogs() throws IOException {
        String today = readLogForDate(LocalDate.now());
        String yesterday = readLogForDate(LocalDate.now().minusDays(1));

        StringBuilder sb = new StringBuilder();
        if (!yesterday.isBlank()) sb.append("## Yesterday\n").append(yesterday).append("\n\n");
        if (!today.isBlank()) sb.append("## Today\n").append(today);
        return sb.isEmpty() ? "No recent logs." : sb.toString();
    }

    @Tool(description = """
            Search past daily logs for a keyword or topic.
            Use when the user asks about something from a previous day.
            Example: 'what did we discuss about the API last week?'
            """)
    public String searchLogs(String keyword) throws IOException {
        Path logsDir = Path.of(workspace, "memory");
        if (!Files.exists(logsDir)) return "No logs directory found.";

        return Files.list(logsDir)
                .filter(p -> p.toString().endsWith(".md"))
                .sorted(Comparator.reverseOrder()) // newest first
                .limit(30) // look back ~30 days max
                .map(p -> {
                    try {
                        String content = Files.readString(p);
                        if (content.toLowerCase().contains(keyword.toLowerCase())) {
                            return "## " + p.getFileName() + "\n" + content;
                        }
                    } catch (IOException ignored) {
                    }
                    return "";
                })
                .filter(s -> !s.isBlank())
                .collect(Collectors.joining("\n\n"));
    }

    private Path dailyLogPath(LocalDate date) {
        String filename = date.format(DateTimeFormatter.ISO_LOCAL_DATE) + ".md";
        return Path.of(workspace, "memory", filename);
    }

    private String readLogForDate(LocalDate date) throws IOException {
        Path logFile = dailyLogPath(date);
        if (!Files.exists(logFile)) return "";
        return Files.readString(logFile);
    }
}
