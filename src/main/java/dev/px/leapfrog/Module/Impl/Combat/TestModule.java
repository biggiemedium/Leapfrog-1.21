package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import com.mojang.authlib.GameProfile;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Module.Impl.Combat.TEST.BABABABA;
import dev.px.leapfrog.Module.Impl.Combat.TEST.STOOOPID;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Release.Development;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;

import java.awt.*;
import java.util.UUID;

@Development
@Module.ModuleInterface(name = "Test Module", type = Type.Combat, description = "Test module for development", keyBind = 71)
public class TestModule extends Module {

    public TestModule() {

    }

    private BooleanSetting testSetting = new BooleanSetting("Test Setting", this, false);
    private BooleanSetting visibleSetting = new BooleanSetting("Visible Setting", this, false, () -> testSetting.getValue());
    private NumberSetting numberSetting = new NumberSetting("Test", this, 5, 0, 10, 0, () -> visibleSetting.getValue());
    private BoundNumberSetting boundNumber = new BoundNumberSetting("Bound Number", this, 2, 4, 0, 10, 1, () -> testSetting.getValue());
    private ColorSetting colorSetting = new ColorSetting("Color Setting", this, new Color(203, 155, 187));
    private StringSetting stringSetting = new StringSetting("Test", this, "Test");
    private ModeSetting modeSetting = new ModeSetting("Mode", this)
            .add(new BABABABA("TST", this))
            .add(new STOOOPID("STOOPID", this));
    private OtherClientPlayerEntity fakePlayer;

    private enum EZPZ {
        EZ, PZ, GZ, JZ
    }

    @Subscribe
    public void onSlowdown(PlayerMotionEvent event) {
        if(mc.player == null) return;
        if(event.getStage() == Event.Stage.Pre) {
            if(mc.player.horizontalCollision) {
                if(mc.player.age % 3 == 0) {
                    event.setOnGround(true);
                    mc.player.jump();
                }
            }
        } else {
            event.setOnGround(mc.player.isOnGround());
        }

        if(testSetting.getValue()) {
            LOGGER.info("ITS ON");
        }
    }

    @Override
    public void onEnable() {
        LOGGER.info("Module Enabled");
        super.onEnable();
        if(isNullCheck()) return;
        fakePlayer = new OtherClientPlayerEntity(mc.world, new GameProfile(UUID.fromString("66123666-6666-6666-6666-666666666600"), "Barnaby"));
        fakePlayer.copyPositionAndRotation(mc.player);
        mc.world.addEntity(fakePlayer);

    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (fakePlayer == null) return;
        fakePlayer.kill();
        fakePlayer.setRemoved(Entity.RemovalReason.KILLED);
        fakePlayer.onRemoved();
        fakePlayer = null;
    }
}
