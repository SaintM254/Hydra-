package com.hydraplus.app;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
public class ReminderTimingTest {
    @Test public void preservesFutureDeadline() { assertEquals(2000, ReminderTiming.restoredDeadline(2000,1000,500)); }
    @Test public void skipsMissedDeadlinesAfterRestart() { assertEquals(1500, ReminderTiming.restoredDeadline(500,1000,500)); }
    @Test public void initializesMissingDeadline() { assertEquals(1500, ReminderTiming.restoredDeadline(0,1000,500)); }
}
