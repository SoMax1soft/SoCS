package dev.socs.check;

public enum CheckType {

    CHEST_STEALER("ChestStealer"),
    AUTO_STEAL("AutoSteal"),
    STEALER_PATTERN("StealerPattern"),
    ANTI_HOOKER("AntiHooker"),
    INVALID_ROTATION("InvalidRotation"),
    HR_PATTERN("HRPattern");

    private final String displayName;

    CheckType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
