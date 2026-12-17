package com.hydraplus.app;

/** Colors are selected from the rounded percentage actually shown on Home. */
final class ProgressColor {
    static final int CORAL = 0xffff6b3d;
    static final int AMBER = 0xffffb020;
    static final int MINT = 0xff39ff88;

    private ProgressColor() {}

    static int forPercent(int percent) {
        if (percent <= 25) return CORAL;
        if (percent <= 74) return AMBER;
        return MINT;
    }
}
