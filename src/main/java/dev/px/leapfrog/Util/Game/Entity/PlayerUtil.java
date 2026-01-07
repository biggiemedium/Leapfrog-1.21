package dev.px.leapfrog.Util.Game.Entity;

import dev.px.leapfrog.Util.Game.Block.BlockUtil;
import dev.px.leapfrog.Util.Global;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Math.MovementUtil;
import net.minecraft.block.*;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

public class PlayerUtil implements Global {

    public static float getHealth(PlayerEntity player) {
        return player.getHealth() + player.getAbsorptionAmount();
    }

    public static boolean isHoldingWeapon(boolean includeBow) {
        if(mc.player.getMainHandStack().getItem() instanceof AxeItem) {
            return true;
        }
        if(mc.player.getMainHandStack().getItem() instanceof SwordItem) {
            return true;
        }
        if(mc.player.getMainHandStack().getItem() instanceof BowItem) {
            return includeBow;
        }
        return false;
    }

    public static boolean onLiquid() {
        boolean onLiquid = false;
        assert mc.player != null;
        Box playerBB = mc.player.getBoundingBox();
        int y = (int) playerBB.offset(0.0, -0.01, 0.0).minY;

        for (int x = MathHelper.floor(playerBB.minX); x < MathHelper.floor(playerBB.maxX) + 1; ++x) {
            for (int z = MathHelper.floor(playerBB.minZ); z < MathHelper.floor(playerBB.maxZ) + 1; ++z) {
                BlockPos pos = new BlockPos(x, y, z);
                assert mc.world != null;
                Block block = mc.world.getBlockState(pos).getBlock();

                if (block != Blocks.AIR) {
                    if (!(block instanceof FluidBlock)) {
                        return false;
                    }
                    onLiquid = true;
                }
            }
        }
        return onLiquid;
    }

    public static boolean isHolding(Item item) {
        ItemStack itemStack = mc.player.getMainHandStack();
        if (!itemStack.isEmpty() && itemStack.getItem() == item) {
            return true;
        }
        itemStack = mc.player.getOffHandStack();
        return !itemStack.isEmpty() && itemStack.getItem() == item;
    }

    /**
     *
     * @param fallDistance
     * @param damageMultiplier
     * @return
     *
     */
    public static int computeFallDamage(float fallDistance, float damageMultiplier) {
        if (mc.player.getType().isIn(EntityTypeTags.FALL_DAMAGE_IMMUNE)) {
            return 0;
        } else {
            final StatusEffectInstance statusEffectInstance = mc.player.getStatusEffect(StatusEffects.JUMP_BOOST);
            final float f = statusEffectInstance == null ? 0.0F : (float)(statusEffectInstance.getAmplifier() + 1);
            return MathHelper.ceil((fallDistance - 3.0F - f) * damageMultiplier);
        }
    }

    public static boolean isHotbarKeysPressed() {
        for (KeyBinding binding : mc.options.hotbarKeys) {
            if (binding.isPressed()) {
                return true;
            }
        }
        return false;
    }

    public static boolean inWeb(double expandBb)
    {
        for (BlockPos blockPos : BlockUtil.getAllInBox(mc.player.getBoundingBox().expand(expandBb)))
        {
            BlockState state = mc.world.getBlockState(blockPos);
            if (state.getBlock() instanceof CobwebBlock)
            {
                return true;
            }
        }
        return false;
    }

    public static BlockPos getRoundedBlockPos(final double x, final double y, final double z) {
        final int flooredX = MathHelper.floor(x);
        final int flooredY = (int) Math.round(y);
        final int flooredZ = MathHelper.floor(z);
        return new BlockPos(flooredX, flooredY, flooredZ);
    }

    /**
     * Gets the block relative to the player from the offset
     *
     * @return block relative to the player
     */
    public static Block blockRelativeToPlayer(final int offsetX, final int offsetY, final int offsetZ) {
        return mc.world.getBlockState(new BlockPos(mc.player.getBlockPos()).add(offsetX, offsetY, offsetZ)).getBlock();
    }

    public static Block blockAheadOfPlayer(final int offsetXZ, final int offsetY) {
        return blockRelativeToPlayer((int) -Math.sin(MovementUtil.direction()) * offsetXZ, offsetY, (int) Math.cos(MovementUtil.direction()) * offsetXZ);
    }

    /**
     * Checks if the player is near a block
     *
     * @return block near
     */
    public static boolean blockNear(final int range) {
        for (int x = -range; x <= range; ++x) {
            for (int y = -range; y <= range; ++y) {
                for (int z = -range; z <= range; ++z) {
                    final Block block = blockRelativeToPlayer(x, y, z);

                    if (!(block instanceof AirBlock)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }
}
