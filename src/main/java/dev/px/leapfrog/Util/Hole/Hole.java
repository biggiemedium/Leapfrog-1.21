package dev.px.leapfrog.Util.Hole;

import dev.px.leapfrog.Util.ADT.Pair;
import dev.px.leapfrog.Util.Global;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Box;

public class Hole implements Global {

    private Pair<BlockPos, HoleType> hole;


    public Hole(BlockPos position, HoleType type) {
        hole = Pair.of(position, type);
    }

    public boolean isValid() {
        if(hole.getKey() == null || hole.getValue() == null) {
            return false;
        }

        // Can go in
        if (!mc.world.getBlockState(hole.getKey()).isAir()) {
            return false;
        }

         // Check if top is not covered
        if (!mc.world.getBlockState(hole.getKey().up()).isAir() && !mc.world.getBlockState(hole.getKey().up().up()).isAir()) {
            return false;
        }
        

        return true;
    }

}
