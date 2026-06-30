package dev.socs.check.impl;

import dev.socs.check.AbstractCheck;
import dev.socs.check.CheckType;
import dev.socs.check.punish.PunishmentService;
import dev.socs.check.violation.ViolationTracker;
import dev.socs.config.CheckSettings;
import dev.socs.config.SoCSConfiguration;
import dev.socs.container.ContainerSession;
import dev.socs.exempt.ExemptionService;
import dev.socs.heuristic.HeuristicClassifier;
import dev.socs.heuristic.SessionFeatures;
import org.bukkit.entity.Player;

import java.util.Locale;

public final class HRPatternCheck extends AbstractCheck {

    private final HeuristicClassifier classifier;
    private double maxDistanceToCheat = 2.0;

    public HRPatternCheck(SoCSConfiguration configuration,
                          ViolationTracker violations,
                          PunishmentService punishments,
                          ExemptionService exemptions,
                          HeuristicClassifier classifier) {
        super(CheckType.HR_PATTERN, configuration, violations, punishments, exemptions);
        this.classifier = classifier;
    }

    @Override
    protected CheckSettings baseSettings() {
        this.maxDistanceToCheat = configuration().hrPattern().maxDistanceToCheat();
        return configuration().hrPattern().base();
    }

    public void inspectSession(Player player, ContainerSession session, long closeMillis) {
        if (!shouldRun(player)) {
            return;
        }
        
        if (!classifier.isReady()) {
            return; // Needs training data
        }

        if (session.history().size() < 4) {
            return; // Not enough data in this session to classify reliably
        }

        SessionFeatures features = SessionFeatures.from(session, closeMillis);
        HeuristicClassifier.ClassificationResult result = classifier.classify(features, maxDistanceToCheat);

        if (result.isCheat()) {
            String detail = String.format(Locale.ROOT, "distC=%.2f distL=%.2f", result.distanceToCheat(), result.distanceToLegit());
            flag(player, detail);
        }
    }
}
