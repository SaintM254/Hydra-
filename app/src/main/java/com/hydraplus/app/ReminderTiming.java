package com.hydraplus.app;

/** Restore a saved deadline without replaying a backlog of missed reminders. */
final class ReminderTiming {
    private ReminderTiming() {}
    static long restoredDeadline(long saved, long now, long interval) {
        return saved > now ? saved : now + Math.max(1L, interval);
    }
}
