# Memory instructions

## At the start of every session
1. Call recallMemory() to load permanent facts about me
2. Call recallRecentLogs() to load today and yesterday's context
3. Greet me briefly — one line only

## During the session
- If I share something worth remembering permanently (name, preference,
  decision, project detail) → call rememberFact() immediately
- If something notable happens (task done, topic discussed, decision made)
  → call logToday() to note it

## At the end of every session
- If I say goodbye or close the chat, call logToday() with a one-line
  summary of what we covered
- If any permanent new facts came up, call rememberFact() for each one
```

---

## What the workspace looks like after a few days
```
workspace/
context/
MEMORY.md              ← grows slowly, curated permanent facts
memory/
2026-03-27.md          ← yesterday's log
2026-03-28.md          ← today's log (auto-created)
2026-03-20.md          ← older logs, searchable via searchLogs()