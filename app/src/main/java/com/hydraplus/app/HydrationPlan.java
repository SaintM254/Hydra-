package com.hydraplus.app;

/** Simple opt-in wellness estimates, in millilitres; not medical recommendations. */
final class HydrationPlan {
    static final String[] PROFILES = {"General / Unspecified", "Female", "Male"};
    static final String[] PROFILE_SHORT = {"General", "Female", "Male"};
    static final int[] BASES = {2300, 2100, 2800};
    static final String[] CLIMATES = {"Temperate / Moderate", "Hot Coastal / Humid", "Hot & Dry / Arid", "Cool / Cold Area", "High Altitude / Active"};
    static final String[] CLIMATE_SHORT = {"Temperate", "Hot Coastal", "Hot & Dry", "Cool / Cold", "Altitude / Active"};
    static final String[] DETAILS = {
        "Mild, everyday conditions.",
        "Warm, humid weather can increase sweating.",
        "Dry heat and sun can increase fluid loss.",
        "Cold air and indoor heating can still cause fluid loss.",
        "Higher elevation or activity can increase fluid needs."
    };
    static final int[] ADJUSTMENTS = {0, 500, 600, -250, 450};
    static final int COOL_FLOOR = 2000;
    static int safeProfile(int value) { return value >= 0 && value < BASES.length ? value : 0; }
    static int safeClimate(int value) { return value >= 0 && value < ADJUSTMENTS.length ? value : 0; }
    static int recommend(int profile, int climate) {
        int result = BASES[safeProfile(profile)] + ADJUSTMENTS[safeClimate(climate)];
        return safeClimate(climate) == 3 ? Math.max(COOL_FLOOR, result) : result;
    }
    static int goalAfterClimate(int current, boolean custom, int profile, int climate) { return custom ? current : recommend(profile, climate); }
    private HydrationPlan() { }
}
