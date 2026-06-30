package dev.socs;

import com.github.retrooper.packetevents.PacketEvents;
import dev.socs.alert.VerboseService;
import dev.socs.check.impl.AntiHookerCheck;
import dev.socs.check.impl.AutoStealCheck;
import dev.socs.check.impl.ChestStealerCheck;
import dev.socs.check.impl.HRPatternCheck;
import dev.socs.check.impl.InvalidRotationCheck;
import dev.socs.check.impl.StealerPatternCheck;
import dev.socs.check.line.LineOfSightVerifier;
import dev.socs.check.punish.PunishmentService;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.command.CommandExecutor;
import dev.socs.config.SoCSConfiguration;
import dev.socs.container.ContainerInspector;
import dev.socs.container.ContainerSessionStore;
import dev.socs.exempt.ExemptionService;
import dev.socs.heuristic.HeuristicClassifier;
import dev.socs.heuristic.RecordingService;
import dev.socs.listener.ContainerClickListener;
import dev.socs.listener.ContainerOpenListener;
import dev.socs.listener.ExemptionListener;
import dev.socs.listener.SessionCleanupListener;
import dev.socs.message.Messages;
import dev.socs.packet.RotationPacketListener;
import dev.socs.packet.RotationTracker;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public final class Main extends JavaPlugin {

    private SoCSConfiguration configuration;
    private ContainerSessionStore sessionStore;
    private ViolationTracker violationTracker;
    private ExemptionService exemptionService;
    private RotationTracker rotationTracker;
    private VerboseService verboseService;
    private Messages messages;
    private RecordingService recordingService;
    private HeuristicClassifier heuristicClassifier;

    private boolean packetEventsLoaded;
    private boolean packetEventsActive;

    @Override
    public void onLoad() {
        // PacketEvents is bundled (shaded) into this jar, so it is set up here instead of as a dependency plugin.
        // A failure here must not take the whole anticheat down - the container checks do not depend on it.
        try {
            PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
            PacketEvents.getAPI().getSettings().checkForUpdates(false);
            PacketEvents.getAPI().load();
            packetEventsLoaded = true;
        } catch (Throwable throwable) {
            getLogger().log(Level.SEVERE, "PacketEvents failed to load; rotation checks will be disabled.", throwable);
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        try {
            if (!new java.io.File(getDataFolder(), "heuristics/legit.csv").exists()) {
                saveResource("heuristics/legit.csv", false);
            }
            if (!new java.io.File(getDataFolder(), "heuristics/cheat.csv").exists()) {
                saveResource("heuristics/cheat.csv", false);
            }
        } catch (Exception e) {
            getLogger().warning("Could not save default heuristics data.");
        }
        configuration = new SoCSConfiguration(getConfig());
        messages = new Messages(this);

        violationTracker = new ViolationTracker();
        exemptionService = new ExemptionService(configuration);
        sessionStore = new ContainerSessionStore();
        rotationTracker = new RotationTracker();
        verboseService = new VerboseService();

        recordingService = new RecordingService(this);
        heuristicClassifier = new HeuristicClassifier(this);
        // Load training data for heuristics
        heuristicClassifier.loadAndTrain();

        PunishmentService punishmentService = new PunishmentService(this, verboseService, messages);
        ContainerInspector inspector = new ContainerInspector();
        LineOfSightVerifier verifier = new LineOfSightVerifier();

        ChestStealerCheck chestStealerCheck =
                new ChestStealerCheck(configuration, violationTracker, punishmentService, exemptionService);
        AutoStealCheck autoStealCheck =
                new AutoStealCheck(configuration, violationTracker, punishmentService, exemptionService);
        StealerPatternCheck stealerPatternCheck =
                new StealerPatternCheck(configuration, violationTracker, punishmentService, exemptionService);
        AntiHookerCheck antiHookerCheck =
                new AntiHookerCheck(configuration, violationTracker, punishmentService, exemptionService, verifier);
        InvalidRotationCheck invalidRotationCheck =
                new InvalidRotationCheck(configuration, violationTracker, punishmentService, exemptionService);
        HRPatternCheck hrPatternCheck =
                new HRPatternCheck(configuration, violationTracker, punishmentService, exemptionService, heuristicClassifier);

        PluginManager pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(new ContainerOpenListener(inspector, sessionStore, antiHookerCheck, punishmentService), this);
        pluginManager.registerEvents(new ContainerClickListener(inspector, sessionStore, chestStealerCheck, autoStealCheck, stealerPatternCheck), this);
        pluginManager.registerEvents(new SessionCleanupListener(sessionStore, violationTracker, exemptionService, rotationTracker, verboseService, recordingService, hrPatternCheck), this);
        pluginManager.registerEvents(new ExemptionListener(exemptionService), this);

        registerPacketChecks(invalidRotationCheck);
        registerCommand();

        getLogger().info("SoCS enabled - container checks active, rotation checks "
                + (packetEventsActive ? "active." : "DISABLED (PacketEvents unavailable)."));
    }

    @Override
    public void onDisable() {
        if (packetEventsActive) {
            try {
                PacketEvents.getAPI().terminate();
            } catch (Throwable throwable) {
                getLogger().log(Level.WARNING, "PacketEvents failed to terminate cleanly.", throwable);
            }
        }
        HandlerList.unregisterAll(this);
        if (sessionStore != null) {
            sessionStore.clear();
        }
        if (violationTracker != null) {
            violationTracker.clearAll();
        }
        if (exemptionService != null) {
            exemptionService.clearAll();
        }
        if (rotationTracker != null) {
            rotationTracker.clearAll();
        }
        if (verboseService != null) {
            verboseService.clearAll();
        }
        if (recordingService != null) {
            recordingService.clearAll();
        }
        getLogger().info("SoCS disabled.");
    }

    public void reloadConfiguration() {
        reloadConfig();
        configuration.load(getConfig());
        messages.reload();
        if (heuristicClassifier != null) {
            heuristicClassifier.loadAndTrain();
        }
    }

    public SoCSConfiguration configuration() {
        return configuration;
    }

    private void registerPacketChecks(InvalidRotationCheck invalidRotationCheck) {
        if (!packetEventsLoaded) {
            return;
        }
        try {
            PacketEvents.getAPI().getEventManager().registerListener(
                    new RotationPacketListener(this, rotationTracker, invalidRotationCheck));
            PacketEvents.getAPI().init();
            packetEventsActive = true;
        } catch (Throwable throwable) {
            getLogger().log(Level.SEVERE, "PacketEvents failed to initialise; rotation checks will be disabled.", throwable);
        }
    }

    private void registerCommand() {
        PluginCommand command = getCommand("socs");
        if (command == null) {
            getLogger().severe("Command 'socs' is missing from plugin.yml - the wrong jar may be installed.");
            return;
        }
        CommandExecutor executor = new CommandExecutor(this, violationTracker, verboseService, messages, recordingService);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }
}
