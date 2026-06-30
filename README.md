<h1 align="center">SoChestStealer (SoCS)</h1>

<p align="center">
  <strong>The most advanced container anti-cheat for Minecraft servers.</strong><br>
  Built with behavioral analysis, heuristic machine learning, and zero tolerance for inventory exploits.
</p>

<p align="center">
  <img alt="Java 17+" src="https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">
  <img alt="Minecraft 1.20+" src="https://img.shields.io/badge/Minecraft-1.20%2B-45b73b?style=for-the-badge&logo=minecraft&logoColor=white">
  <img alt="API Spigot" src="https://img.shields.io/badge/API-Spigot/Paper-lightgrey?style=for-the-badge">
</p>

---

## 📌 Overview

While generic anti-cheats attempt to catch every type of cheat but struggle with niche mechanics, **SoCS** focuses entirely on **container theft detection**. It catches ChestStealer, AutoSteal, macro looters, and through-wall opening exploits with unmatched precision.

- **Zero false positives for vanilla players**
- **No broken server physics or lag**
- **100% local processing (No cloud dependencies)**

## ⚙️ Features & Detection Layers

SoCS employs 6 independent layers of detection that work together to catch both blatant instant-grabs and "humanized" stealers with randomized delays.

### 1. ChestStealer
Catches inhuman reaction times. Flags players who take items faster than a human could physically react after opening a container (sub-100ms).

### 2. AutoSteal
Analyzes extraction speed using a dual-trigger system:
- **Fast Streak:** Catches multiple sub-tick item bursts impossible for vanilla inputs.
- **Sliding Window:** Monitors items-per-second throughput to distinguish real Q-key spam from automated macros.

### 3. StealerPatterns
Behavioral fingerprinting that catches macro stealers disguised as legitimate play:
- `ConstantInterval`: Detects robotic rhythms (near-zero jitter).
- `SequentialSlots`: Detects iterating through container slots in perfect order.
- `UniformAction`: Catches mass shift-transfer/drop-dump macros repeating the same click action.
- `SameTickBurst`: Flags multiple inventory actions resolving in a single tick.
- `OpeningBurst`: Grab-and-go detection within milliseconds of opening.

### 4. HRPattern (Heuristic ML Classifier)
The brain of SoCS. A **nearest-centroid machine learning classifier** trained on real recorded sessions.
It extracts a 12-feature vector from every session (mean interval, jitter, monotonic ratio, etc.) and compares the distance to known `legit` and `cheat` centroids. 
**[Read how to train it below](#-training-the-ml-classifier)**.

### 5. AntiHooker
Prevents opening containers through walls, from behind blocks, or out of reach:
- Ray-traces line-of-sight from the player's eye to the block.
- Solid blocks (walls, slabs) block access; transparent blocks (signs, torches) are ignored.
- Validates realistic aim angles.

### 6. InvalidRotation
Packet-level check that flags impossible look angles (non-finite values or pitch out of bounds) during interactions.

## 📥 Installation

1. Download the latest `SoCS.jar` release.
2. Drop it into your server's `plugins/` folder.
3. Restart the server.
4. Configure punishments and thresholds in `plugins/SoCS/config.yml`.

## 📜 Commands & Permissions

| Command | Permission | Description |
|---|---|---|
| `/socs reload` | `socs.admin` | Reloads config and retrains the ML classifier. |
| `/socs verbose` | `socs.admin` | Toggles real-time console debug for taking items. |
| `/socs record legit` | `socs.admin` | Starts recording legit gameplay data. |
| `/socs record cheat` | `socs.admin` | Starts recording cheat/macro gameplay data. |
| `/socs record stop` | `socs.admin` | Stops the current recording session. |

> **Bypass Permission:** Players with `socs.exempt` bypass all checks (useful for admins).

## 🧠 Training the ML Classifier

SoCS can adapt exactly to your server's latency and your players' playstyles. 

1. **Record Legit Data:**
   - Run `/socs record legit`
   - Play normally, loot several chests (the more you loot, the better).
   - Run `/socs record stop`
2. **Record Cheat Data:**
   - Run `/socs record cheat`
   - Use your auto-stealer/macro client and loot several chests.
   - Run `/socs record stop`
3. **Train the Model:**
   - Run `/socs reload` to instantly compute the new centroid models.

*Data is saved locally in `plugins/SoCS/heuristics/` as `legit.csv` and `cheat.csv`.*

## 💻 Compatibility

- **Server:** Spigot, Paper, Purpur, Folia, and other forks.
- **Java:** 17 or higher.
- **Minecraft:** 1.20+
- **Bedrock Clients:** Supported via Geyser (container events are processed server-side).

## 🛠️ Configuration & Punishments

SoCS uses a **Violation Level (VL)** punishment model. Every flag increases the VL. Once the VL reaches the `vl-threshold`, the configured console commands execute.

Example:
```yaml
auto-steal:
  vl-threshold: 3
  punish-commands:
    - "kick %player% SoCS failed [%check%]"
    - "ban %player% 30d Automated loot bot"
```

## 📝 License

All rights reserved. (Update this section according to your repository's actual license).
