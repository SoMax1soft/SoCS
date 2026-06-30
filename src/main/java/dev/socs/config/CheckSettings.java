package dev.socs.config;

import java.util.List;

public record CheckSettings(boolean enabled,
                            boolean alert,
                            int vlThreshold,
                            boolean kickOnFlag,
                            List<String> punishCommands) {

    public CheckSettings {
        punishCommands = List.copyOf(punishCommands);
    }
}
