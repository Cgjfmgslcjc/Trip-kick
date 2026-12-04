package dev.tripkick.common;

/** Shared entrypoint called by every supported loader. */
public final class TripKick {
    public static final String MOD_ID = "tripkick";
    public static final String MOD_NAME = "TripKick";

    private static boolean initialized;

    private TripKick() {}

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        System.getLogger(MOD_NAME).log(System.Logger.Level.INFO,
                "TripKick shared gameplay core initialized");
    }
}
