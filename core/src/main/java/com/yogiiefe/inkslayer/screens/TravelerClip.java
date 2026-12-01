package com.yogiiefe.inkslayer.screens;

/** Row and exposure of each authored pose. Walk exposures are in campaign units, others in seconds. */
enum TravelerClip {
    IDLE(0, true, .43, .25, .32, .22, .34, .40, .09, .35),
    WALK(1, true, 10, 10, 10, 10, 10, 10, 10, 10),
    ATTACK(2, false, .07, .08, .09, .05, .08, .08, .09, .10);

    final int row;
    final double duration;
    private final boolean loop;
    private final double[] ends;

    TravelerClip(int row, boolean loop, double... holds) {
        this.row = row;
        this.loop = loop;
        ends = new double[holds.length];
        double total = 0;
        for (int i = 0; i < holds.length; i++) {
            total += holds[i];
            ends[i] = total;
        }
        duration = total;
    }

    int frame(double position) {
        if (loop) position %= duration;
        for (int i = 0; i < ends.length - 1; i++) {
            if (position < ends[i]) return i;
        }
        return ends.length - 1;
    }

    static double brushRelease() {
        return ATTACK.ends[3];
    }
}
