package com.hydraplus.app;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class HydrationPlanTest {
    @Test public void profilesAndClimateAreCombined() {
        assertEquals(2300, HydrationPlan.recommend(0, 0));
        assertEquals(2600, HydrationPlan.recommend(1, 1));
        assertEquals(3400, HydrationPlan.recommend(2, 2));
        assertEquals(2750, HydrationPlan.recommend(0, 4));
    }
    @Test public void coolMinimumIsAppliedOnlyWhereNeeded() {
        assertEquals(2000, HydrationPlan.recommend(1, 3));
        assertEquals(2050, HydrationPlan.recommend(0, 3));
        assertEquals(2550, HydrationPlan.recommend(2, 3));
    }
    @Test public void invalidSelectionsFallBackToGeneralTemperate() {
        assertEquals(2300, HydrationPlan.recommend(-1, 100));
    }
    @Test public void weatherClimateRespectsCustomGoals() {
        assertEquals(2750, HydrationPlan.goalAfterClimate(2750, true, 0, 2));
        assertEquals(2900, HydrationPlan.goalAfterClimate(2750, false, 0, 2));
        assertEquals(2000, HydrationPlan.goalAfterClimate(2750, false, 1, 3));
    }
}
