package dev.px.leapfrog.Util.Hole;

import dev.px.leapfrog.Util.ADT.Pair;
import dev.px.leapfrog.Util.Global;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Box;

public class Hole implements Global {

    private final Pair<BlockPos, HoleType> hole;
    private final HoleMaterial material;
    private final Box boundingBox;

    public Hole(BlockPos position, HoleType type) {
        this.hole = Pair.of(position, type);
        this.material = calculateMaterial(position, type);
        this.boundingBox = calculateBoundingBox(position, type);
    }

    private HoleMaterial calculateMaterial(BlockPos pos, HoleType type) {
        return HoleMaterial.MIXED;
    }

    private Box calculateBoundingBox(BlockPos pos, HoleType type) {
        if (type == HoleType.SINGLE) {
            return new Box(
                    pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1.0, pos.getY() + 2.0, pos.getZ() + 1.0
            );
        } else {
            return new Box(
                    pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 2.0, pos.getY() + 2.0, pos.getZ() + 2.0
            );
        }
    }

    public boolean isValid() {
        if (hole.getKey() == null || hole.getValue() == null) {
            return false;
        }

        if (!mc.world.getBlockState(hole.getKey()).isAir()) {
            return false;
        }

        if (!mc.world.getBlockState(hole.getKey().up()).isAir() &&
                !mc.world.getBlockState(hole.getKey().up().up()).isAir()) {
            return false;
        }

        return true;
    }

    public BlockPos getPosition() {
        return hole.getKey();
    }

    public HoleType getType() {
        return hole.getValue();
    }

    public HoleMaterial getMaterial() {
        return material;
    }

    public Box getBoundingBox() {
        return boundingBox;
    }
}