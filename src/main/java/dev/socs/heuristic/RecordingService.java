package dev.socs.heuristic;

import dev.socs.Main;
import org.bukkit.Bukkit;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class RecordingService {

    public enum Label {
        LEGIT,
        CHEAT
    }

    private final Map<UUID, Label> recording = new ConcurrentHashMap<>();
    private final File legitFile;
    private final File cheatFile;
    private final Main plugin;

    public RecordingService(Main plugin) {
        this.plugin = plugin;
        File folder = new File(plugin.getDataFolder(), "heuristics");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        this.legitFile = new File(folder, "legit.csv");
        this.cheatFile = new File(folder, "cheat.csv");
        
        ensureHeader(this.legitFile);
        ensureHeader(this.cheatFile);
    }

    private void ensureHeader(File file) {
        if (!file.exists() || file.length() == 0) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(SessionFeatures.csvHeader());
                writer.newLine();
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to write CSV header to " + file.getName(), e);
            }
        }
    }

    public void start(UUID playerId, Label label) {
        recording.put(playerId, label);
    }

    public Label stop(UUID playerId) {
        return recording.remove(playerId);
    }

    public Label label(UUID playerId) {
        return recording.get(playerId);
    }

    public boolean isRecording(UUID playerId) {
        return recording.containsKey(playerId);
    }

    public void clearAll() {
        recording.clear();
    }

    public void record(UUID playerId, SessionFeatures features) {
        Label label = recording.get(playerId);
        if (label == null) {
            return;
        }

        File targetFile = (label == Label.LEGIT) ? legitFile : cheatFile;
        String row = features.toCsvRow();

        // Run async to avoid blocking the main thread during I/O
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, true))) {
                writer.write(row);
                writer.newLine();
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to write features to " + targetFile.getName(), e);
            }
        });
    }
}
