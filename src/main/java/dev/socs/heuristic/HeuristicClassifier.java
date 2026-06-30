package dev.socs.heuristic;

import dev.socs.Main;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public final class HeuristicClassifier {

    private final Main plugin;
    private final File legitFile;
    private final File cheatFile;

    private double[] globalMeans;
    private double[] globalStdDevs;
    private double[] legitCentroid;
    private double[] cheatCentroid;
    private boolean isReady;

    public HeuristicClassifier(Main plugin) {
        this.plugin = plugin;
        File folder = new File(plugin.getDataFolder(), "heuristics");
        this.legitFile = new File(folder, "legit.csv");
        this.cheatFile = new File(folder, "cheat.csv");
    }

    public void loadAndTrain() {
        isReady = false;
        List<double[]> legitData = readCsv(legitFile);
        List<double[]> cheatData = readCsv(cheatFile);

        if (legitData.isEmpty() || cheatData.isEmpty()) {
            plugin.getLogger().info("Heuristic Classifier: Not enough data to train. Need both legit and cheat data.");
            return;
        }

        int featureCount = legitData.get(0).length;

        // Combine all data for global Z-score normalization
        List<double[]> allData = new ArrayList<>(legitData);
        allData.addAll(cheatData);

        globalMeans = new double[featureCount];
        globalStdDevs = new double[featureCount];

        for (double[] row : allData) {
            for (int i = 0; i < featureCount; i++) {
                globalMeans[i] += row[i];
            }
        }
        for (int i = 0; i < featureCount; i++) {
            globalMeans[i] /= allData.size();
        }

        for (double[] row : allData) {
            for (int i = 0; i < featureCount; i++) {
                double diff = row[i] - globalMeans[i];
                globalStdDevs[i] += diff * diff;
            }
        }
        for (int i = 0; i < featureCount; i++) {
            globalStdDevs[i] = Math.sqrt(globalStdDevs[i] / allData.size());
            // Prevent division by zero
            if (globalStdDevs[i] < 1e-6) {
                globalStdDevs[i] = 1.0;
            }
        }

        // Calculate centroids
        legitCentroid = calculateCentroid(legitData, featureCount);
        cheatCentroid = calculateCentroid(cheatData, featureCount);
        isReady = true;

        plugin.getLogger().info(String.format("Heuristic Classifier trained: %d legit, %d cheat samples.", legitData.size(), cheatData.size()));
    }

    private double[] calculateCentroid(List<double[]> data, int featureCount) {
        double[] centroid = new double[featureCount];
        for (double[] row : data) {
            double[] normalized = normalize(row);
            for (int i = 0; i < featureCount; i++) {
                centroid[i] += normalized[i];
            }
        }
        for (int i = 0; i < featureCount; i++) {
            centroid[i] /= data.size();
        }
        return centroid;
    }

    private double[] normalize(double[] features) {
        double[] normalized = new double[features.length];
        for (int i = 0; i < features.length; i++) {
            normalized[i] = (features[i] - globalMeans[i]) / globalStdDevs[i];
        }
        return normalized;
    }

    private List<double[]> readCsv(File file) {
        List<double[]> data = new ArrayList<>();
        if (!file.exists()) {
            return data;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                double[] row = new double[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    try {
                        row[i] = Double.parseDouble(parts[i]);
                    } catch (NumberFormatException e) {
                        row[i] = 0.0; // fallback
                    }
                }
                data.add(row);
            }
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to read CSV: " + file.getName(), e);
        }
        return data;
    }

    public boolean isReady() {
        return isReady;
    }

    /**
     * Classifies a session.
     * @param features the features to classify
     * @param maxDistanceToCheat the maximum allowed distance to the cheat centroid to flag
     * @return true if classified as cheat, false otherwise
     */
    public ClassificationResult classify(SessionFeatures features, double maxDistanceToCheat) {
        if (!isReady) {
            return new ClassificationResult(false, 0.0, 0.0);
        }

        double[] rawFeatures = features.toVector();
        double[] normalized = normalize(rawFeatures);

        double distLegit = distance(normalized, legitCentroid);
        double distCheat = distance(normalized, cheatCentroid);

        boolean isCheat = distCheat < distLegit && distCheat <= maxDistanceToCheat;
        return new ClassificationResult(isCheat, distLegit, distCheat);
    }

    private double distance(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < Math.min(a.length, b.length); i++) {
            double diff = a[i] - b[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }

    public record ClassificationResult(boolean isCheat, double distanceToLegit, double distanceToCheat) {
    }
}
