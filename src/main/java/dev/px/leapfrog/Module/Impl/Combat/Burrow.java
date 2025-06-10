package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Network.DisconnectEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.World.WorldChangeEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.BlockPlacementModule;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Util.Math.MathUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * @author ShoreLine Client
 */
@Module.ModuleInterface(name = "Burrow", type = Type.Combat, description = "Burrows you in a block")
public class Burrow extends BlockPlacementModule {

    public BooleanSetting rotate = new BooleanSetting("Rotate", this, false);
    public BooleanSetting strictDirection = new BooleanSetting("Strict Direction", this, false, () -> !rotate.getValue());
    public BooleanSetting grim = new BooleanSetting("Grim", this, false, () -> !rotate.getValue());
    public BooleanSetting attack = new BooleanSetting("Attack", this, true);
    public BooleanSetting autoDisable = new BooleanSetting("Auto Disable", this, true);

    public Burrow() {}

    private double prevY;

    @Override
    protected void onEnable() {
        this.prevY = mc.player.getY();
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        this.toggle();
    }

    @Subscribe
    public void onWorldChange(WorldChangeEvent event) {
        this.toggle();
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        if(isNullCheck() || mc.player.isRiding()) return;
        if (Math.abs(mc.player.getY() - prevY) > 0.5) {
            this.toggle();
            return;
        }
        final BlockPos pos = mc.player.getBlockPos();
        if (!isInsideBlock()) {
            this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround( // slowly increment us up
                    mc.player.getX(), mc.player.getY() + 0.42,
                    mc.player.getZ(), true));
            this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    mc.player.getX(), mc.player.getY() + 0.75,
                    mc.player.getZ(), true));
            this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    mc.player.getX(), mc.player.getY() + 1.01,
                    mc.player.getZ(), true));
            this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    mc.player.getX(), mc.player.getY() + 1.16,
                    mc.player.getZ(), true));
            mc.player.setPosition(mc.player.getX(),
                    mc.player.getY() + 1.167, mc.player.getZ()); // moves us up since we are technically 1 block above so where we were is placeable
            attackPlace(pos); // place block because anti cheat lags us back but theres now a block because its placeable (since we don't exist there)
            mc.player.setPosition(mc.player.getX(),
                    mc.player.getY() - 1.167, mc.player.getZ()); // lags us back to original pos (theres now a block there)
            final Vec3d dist = getLagOffsetVec(); // FLAGS ANTI CHEAT -> Moves us Y + 3.5 blocks
            this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(  // establish that we are now where we originally were
                    dist.x, dist.y, dist.z, false));
        }
        if (autoDisable.getValue()) {
            toggle();
        }
    }

    private void attack(Entity entity) {
        this.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
        this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    private void attackPlace(BlockPos targetPos) {
        final int slot = getBlockResistantSlot();
        if (slot == -1) {
            return;
        }
        attackPlace(targetPos, slot);
    }

    private void attackPlace(BlockPos targetPos, int slot) {
        if (attack.getValue()) {
            List<Entity> entities = mc.world.getOtherEntities(null, new Box(targetPos)).stream().filter(e -> e instanceof EndCrystalEntity).toList();
            for (Entity entity : entities) {
                attack(entity);
            }
        }

        Leapfrog.INTERACTION.placeBlock(targetPos, slot, strictDirection.getValue(), false, (state, angles) -> {
            if (rotate.getValue()) {
                if (state) {
                    Leapfrog.ROTATION.setRotationSilent(angles[0], angles[1], grim.getValue());
                }
                else
                {
                    Leapfrog.ROTATION.setRotationSilentSync(grim.getValue());
                }
            }
        });
    }

    public boolean isInsideBlock() {
        return MathUtil.getAllInBox(mc.player.getBoundingBox(), mc.player.getBlockPos()).stream().anyMatch(pos -> !mc.world.getBlockState(pos).isReplaceable());
    }

    // TODO: strict offset calcs
    public Vec3d getLagOffsetVec() {
        return new Vec3d(mc.player.getX(), mc.player.getY() + 3.5, mc.player.getZ());
    }
}
