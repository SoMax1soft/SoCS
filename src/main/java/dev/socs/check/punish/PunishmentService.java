package dev.socs.check.punish;

import dev.socs.alert.VerboseService;
import dev.socs.check.CheckType;
import dev.socs.config.CheckSettings;
import dev.socs.message.Messages;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class PunishmentService {

    private static final String ALERT_PERMISSION = "socs.alerts";

    private final Plugin plugin;
    private final VerboseService verbose;
    private final Messages messages;

    public PunishmentService(Plugin plugin, VerboseService verbose, Messages messages) {
        this.plugin = plugin;
        this.verbose = verbose;
        this.messages = messages;
    }

    public void handle(Player player, CheckType type, int violationLevel, String details, CheckSettings settings) {
        notifyStaff(player, type, violationLevel, details, settings.alert());
        if (violationLevel >= settings.vlThreshold()) {
            punish(player, type, violationLevel, settings);
        }
    }

    private void notifyStaff(Player player, CheckType type, int violationLevel, String details, boolean configAlert) {
        String line = messages.alert(player.getName(), type.displayName(), violationLevel, details);
        if (configAlert || verbose.hasObservers()) {
            plugin.getLogger().warning(ChatColor.stripColor(line));
        }
        for (Player online : Bukkit.getOnlinePlayers()) {
            boolean permitted = configAlert && online.hasPermission(ALERT_PERMISSION);
            if (permitted || verbose.isVerbose(online.getUniqueId())) {
                online.sendMessage(line);
            }
        }
    }

    public void debug(String message) {
        if (!verbose.hasObservers()) {
            return;
        }
        plugin.getLogger().info("[verbose] " + ChatColor.stripColor(message));
        String formatted = messages.debugPrefix() + message;
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (verbose.isVerbose(online.getUniqueId())) {
                online.sendMessage(formatted);
            }
        }
    }

    private void punish(Player player, CheckType type, int violationLevel, CheckSettings settings) {
        if (settings.kickOnFlag()) {
            player.kickPlayer(messages.kickReason(type.displayName()));
        }
        for (String raw : settings.punishCommands()) {
            String command = raw
                    .replace("%player%", player.getName())
                    .replace("%check%", type.displayName())
                    .replace("%vl%", Integer.toString(violationLevel));
            // Inventory events run on the main thread, so console dispatch here is thread-safe.
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        }
    }
}
