package com.hydraplus.app;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class ProgressColorTest {
    @Test public void colorsFollowDisplayedPercentageAtEveryBoundary() {
        assertEquals(ProgressColor.CORAL, ProgressColor.forPercent(0));
        assertEquals(ProgressColor.CORAL, ProgressColor.forPercent(25));
        assertEquals(ProgressColor.AMBER, ProgressColor.forPercent(26));
        assertEquals(ProgressColor.AMBER, ProgressColor.forPercent(74));
        assertEquals(ProgressColor.MINT, ProgressColor.forPercent(75));
        assertEquals(ProgressColor.MINT, ProgressColor.forPercent(100));
        assertEquals(ProgressColor.MINT, ProgressColor.forPercent(140));
    }
}
