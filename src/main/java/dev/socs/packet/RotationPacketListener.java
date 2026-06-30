package dev.socs.packet;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerPositionAndRotation;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerRotation;
import dev.socs.check.impl.InvalidRotationCheck;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

public final class RotationPacketListener extends PacketListenerAbstract {

    private final Plugin plugin;
    private final RotationTracker tracker;
    private final InvalidRotationCheck invalidRotationCheck;

    public RotationPacketListener(Plugin plugin, RotationTracker tracker, InvalidRotationCheck invalidRotationCheck) {
        super(PacketListenerPriority.NORMAL);
        this.plugin = plugin;
        this.tracker = tracker;
        this.invalidRotationCheck = invalidRotationCheck;
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        float[] rotation = readRotation(event);
        if (rotation == null) {
            return;
        }
        UUID playerId = event.getUser().getUUID();
        if (playerId == null) {
            return;
        }
        float yaw = rotation[0];
        float pitch = rotation[1];
        tracker.update(playerId, yaw, pitch);

        if (invalidRotationCheck.isEnabled() && invalidRotationCheck.isInvalid(yaw, pitch)) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                Player player = Bukkit.getPlayer(playerId);
                if (player != null) {
                    invalidRotationCheck.inspect(player, yaw, pitch);
                }
            });
        }
    }

    private float[] readRotation(PacketReceiveEvent event) {
        PacketTypeCommon type = event.getPacketType();
        if (type == PacketType.Play.Client.PLAYER_ROTATION) {
            WrapperPlayClientPlayerRotation wrapper = new WrapperPlayClientPlayerRotation(event);
            return new float[]{wrapper.getYaw(), wrapper.getPitch()};
        }
        if (type == PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION) {
            WrapperPlayClientPlayerPositionAndRotation wrapper = new WrapperPlayClientPlayerPositionAndRotation(event);
            return new float[]{wrapper.getYaw(), wrapper.getPitch()};
        }
        return null;
    }
}
