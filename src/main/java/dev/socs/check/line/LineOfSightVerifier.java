package dev.socs.check.line;

import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public final class LineOfSightVerifier {

    public enum Visibility {
        VISIBLE,
        OCCLUDED,
        OUT_OF_REACH
    }

    public record Result(Visibility visibility, double distance) {
    }

    private static final double[] EDGES = {0.2D, 0.8D};
    private static final double[] HEIGHTS = {0.3D, 0.7D};

    public Result verify(Player player, List<Location> blocks, double maxReach, boolean checkLineOfSight, double maxAimAngle) {
        Location eye = player.getEyeLocation();
        World world = eye.getWorld();
        Vector eyePosition = eye.toVector();
        Vector look = eye.getDirection();

        double nearest = Double.MAX_VALUE;
        for (Location block : blocks) {
            nearest = Math.min(nearest, eyePosition.distance(center(block)));
        }

        if (nearest > maxReach) {
            return new Result(Visibility.OUT_OF_REACH, nearest);
        }
        if (!checkLineOfSight) {
            return new Result(Visibility.VISIBLE, nearest);
        }

        double aimThreshold = Math.cos(Math.toRadians(maxAimAngle));
        for (Location block : blocks) {
            for (Vector point : samplePoints(block)) {
                if (hasClearAimedLine(world, eye, eyePosition, look, aimThreshold, point, blocks)) {
                    return new Result(Visibility.VISIBLE, nearest);
                }
            }
        }
        return new Result(Visibility.OCCLUDED, nearest);
    }

    private boolean hasClearAimedLine(World world, Location eye, Vector eyePosition, Vector look,
                                      double aimThreshold, Vector point, List<Location> blocks) {
        Vector toPoint = point.clone().subtract(eyePosition);
        double distance = toPoint.length();
        if (distance < 1.0E-4D) {
            return true;
        }
        Vector direction = toPoint.multiply(1.0D / distance);
        // The player must be roughly aiming at this point, otherwise a corner
        // visible through a side gap would wrongly count as a legitimate open.
        if (look.dot(direction) < aimThreshold) {
            return false;
        }
        RayTraceResult result = world.rayTraceBlocks(eye, direction, distance + 0.5D, FluidCollisionMode.NEVER, true);
        if (result == null || result.getHitBlock() == null) {
            return true;
        }
        return isContainerBlock(result.getHitBlock(), blocks);
    }

    private boolean isContainerBlock(Block hit, List<Location> blocks) {
        for (Location block : blocks) {
            if (block.getBlockX() == hit.getX()
                    && block.getBlockY() == hit.getY()
                    && block.getBlockZ() == hit.getZ()) {
                return true;
            }
        }
        return false;
    }

    private Vector center(Location block) {
        return new Vector(block.getBlockX() + 0.5D, block.getBlockY() + 0.5D, block.getBlockZ() + 0.5D);
    }

    private List<Vector> samplePoints(Location block) {
        double x = block.getBlockX();
        double y = block.getBlockY();
        double z = block.getBlockZ();
        List<Vector> points = new ArrayList<>(9);
        points.add(center(block));
        for (double dx : EDGES) {
            for (double dy : HEIGHTS) {
                for (double dz : EDGES) {
                    points.add(new Vector(x + dx, y + dy, z + dz));
                }
            }
        }
        return points;
    }
}
