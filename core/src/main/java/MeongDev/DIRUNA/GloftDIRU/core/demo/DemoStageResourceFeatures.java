package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable stage-derived optional sprite/texture capabilities.
 * These are resource requirements, not gameplay-effect claims.
 */
public final class DemoStageResourceFeatures {
    private final boolean waterBreathingPotion;
    private final boolean waterEnvironment;
    private final boolean fanPot;

    private DemoStageResourceFeatures(boolean waterBreathingPotion,
            boolean waterEnvironment, boolean fanPot) {
        this.waterBreathingPotion = waterBreathingPotion;
        this.waterEnvironment = waterEnvironment;
        this.fanPot = fanPot;
    }

    public static DemoStageResourceFeatures of(boolean waterBreathingPotion,
            boolean waterEnvironment, boolean fanPot) {
        return new DemoStageResourceFeatures(waterBreathingPotion, waterEnvironment, fanPot);
    }

    /**
     * Mirrors the audited foreground preprocessing:
     * code 8 enables waterEnvironment; code 9 requests potion resources.
     * Both flow through the shared feature-bit path, but remain distinct.
     */
    public static DemoStageResourceFeatures fromForegroundCodes(
            int[] foregroundCodes, boolean fanPotRequired) {
        if (foregroundCodes == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "foreground codes are required");
        boolean water = false;
        boolean potion = false;
        for (int code : foregroundCodes) {
            if (code == 8) water = true;
            else if (code == 9) potion = true;
        }
        return new DemoStageResourceFeatures(potion, water, fanPotRequired);
    }

    public boolean requiresWaterBreathingPotion() { return waterBreathingPotion; }
    public boolean hasWaterEnvironment() { return waterEnvironment; }
    public boolean requiresFanPot() { return fanPot; }
}
