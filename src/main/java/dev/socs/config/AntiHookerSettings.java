package dev.socs.config;

public record AntiHookerSettings(CheckSettings base,
                                 double maxReach,
                                 boolean checkLineOfSight,
                                 double maxAimAngle) {
}
