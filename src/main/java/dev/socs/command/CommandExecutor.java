package dev.socs.command;

import dev.socs.Main;
import dev.socs.alert.VerboseService;
import dev.socs.check.CheckType;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.config.AutoStealSettings;
import dev.socs.heuristic.RecordingService;
import dev.socs.message.Messages;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CommandExecutor implements org.bukkit.command.CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("reload", "verbose", "vl", "record");

    private final Main plugin;
    private final ViolationTracker violations;
    private final VerboseService verbose;
    private final Messages messages;
    private final RecordingService recordingService;

    public CommandExecutor(Main plugin, ViolationTracker violations, VerboseService verbose, Messages messages, RecordingService recordingService) {
        this.plugin = plugin;
        this.violations = violations;
        this.verbose = verbose;
        this.messages = messages;
        this.recordingService = recordingService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(messages.command("usage"));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "reload" -> reload(sender);
            case "verbose" -> toggleVerbose(sender);
            case "vl" -> showViolations(sender, args);
            case "record" -> toggleRecord(sender, args);
            default -> sender.sendMessage(messages.command("usage"));
        }
        return true;
    }

    private void toggleRecord(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(messages.command("verbose-players-only"));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(messages.command("record-usage"));
            return;
        }
        String type = args[1].toLowerCase(Locale.ROOT);
        if (type.equals("stop")) {
            RecordingService.Label removed = recordingService.stop(player.getUniqueId());
            if (removed != null) {
                sender.sendMessage(messages.command("record-stop", "label", removed.name()));
            } else {
                sender.sendMessage(messages.command("record-none"));
            }
            return;
        }

        try {
            RecordingService.Label label = RecordingService.Label.valueOf(type.toUpperCase(Locale.ROOT));
            recordingService.start(player.getUniqueId(), label);
            sender.sendMessage(messages.command("record-start", "label", label.name()));
        } catch (IllegalArgumentException e) {
            sender.sendMessage(messages.command("record-usage"));
        }
    }

    private void reload(CommandSender sender) {
        plugin.reloadConfiguration();
        AutoStealSettings autoSteal = plugin.configuration().autoSteal();
        sender.sendMessage(messages.command("reload",
                "window", Long.toString(autoSteal.windowMillis()),
                "max-window", Integer.toString(autoSteal.maxItemsInWindow()),
                "fast-interval", Long.toString(autoSteal.fastIntervalMillis()),
                "max-streak", Integer.toString(autoSteal.maxFastStreak())));
    }

    private void toggleVerbose(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(messages.command("verbose-players-only"));
            return;
        }
        boolean enabled = verbose.toggle(player.getUniqueId());
        sender.sendMessage(messages.command(enabled ? "verbose-enabled" : "verbose-disabled"));
    }

    private void showViolations(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(messages.command("usage"));
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(messages.command("player-not-found", "player", args[1]));
            return;
        }
        Map<CheckType, Integer> snapshot = violations.snapshot(target.getUniqueId());
        if (snapshot.isEmpty()) {
            sender.sendMessage(messages.command("vl-none", "player", target.getName()));
            return;
        }
        sender.sendMessage(messages.command("vl-header", "player", target.getName()));
        snapshot.forEach((type, level) -> sender.sendMessage(
                messages.command("vl-entry", "check", type.displayName(), "vl", Integer.toString(level))));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(SUBCOMMANDS, args[0]);
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("vl")) {
                List<String> names = new ArrayList<>();
                for (Player online : Bukkit.getOnlinePlayers()) {
                    names.add(online.getName());
                }
                return filter(names, args[1]);
            } else if (args[0].equalsIgnoreCase("record")) {
                return filter(List.of("legit", "cheat", "stop"), args[1]);
            }
        }
        return List.of();
    }

    private List<String> filter(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                matches.add(option);
            }
        }
        return matches;
    }
}
