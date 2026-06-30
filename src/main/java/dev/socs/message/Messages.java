package dev.socs.message;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;

public final class Messages {

    private final Plugin plugin;
    private FileConfiguration messages;
    private String prefix;
    private String debugPrefix;

    public Messages(Plugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messages = YamlConfiguration.loadConfiguration(file);
        prefix = messages.getString("prefix", "&c[SoCS] &7");
        debugPrefix = color(messages.getString("prefix-debug", "&8[SoCS:debug] &7"));
    }

    public String alert(String player, String check, int violationLevel, String details) {
        return render(messages.getString("alert",
                        "%prefix%&f%player% &7failed &c%check% &7(vl %vl%) &8- &7%details%"),
                "player", player, "check", check, "vl", Integer.toString(violationLevel), "details", details);
    }

    public String kickReason(String check) {
        return render(messages.getString("kick-reason", "%prefix%&7Removed by anticheat &8(&c%check%&8)"),
                "check", check);
    }

    public String command(String key, String... placeholders) {
        return render(messages.getString("commands." + key, "%prefix%" + key), placeholders);
    }

    public String debugPrefix() {
        return debugPrefix;
    }

    private String render(String template, String... placeholders) {
        String result = template.replace("%prefix%", prefix);
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            result = result.replace("%" + placeholders[i] + "%", placeholders[i + 1]);
        }
        return color(result);
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
