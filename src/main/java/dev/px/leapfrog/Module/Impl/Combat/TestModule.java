package dev.px.leapfrog.Module.Impl.Combat;

import com.google.common.eventbus.Subscribe;
import com.mojang.authlib.GameProfile;
import dev.px.leapfrog.Event.Event;
import dev.px.leapfrog.Event.Player.PlayerMotionEvent;
import dev.px.leapfrog.Event.Player.PlayerSlowDownEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Math.Vector.Immutable.Vec3d;
import dev.px.leapfrog.Util.Release.Development;
import dev.px.leapfrog.mixin.Accessor.IMixinRenderTickCounterDynamic;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;

import java.awt.*;
import java.util.UUID;

@Development
@Module.ModuleInterface(name = "Test Module", type = Type.Combat, description = "Test module for development", keyBind = 71)
public class TestModule extends Module {

    public TestModule() {

    }

    private final NumberSetting amount = new NumberSetting("Amount", this, 2, 2, 5, 1);

    private int ticks;

    @Override
    public void onEnable() {
        LOGGER.info("Module Enabled");
        super.onEnable();
        if(isNullCheck()) return;


    }

    @Override
    public void onDisable() {
        super.onDisable();
    }

    @Subscribe
    public void update(PlayerMotionEvent event) {
        if(isNullCheck() ) return;
        if(mc.player.isOnGround()) {
            ticks++;
        } else {
            ticks = 0;
        }
    }

    @Subscribe
    public void predict(PlayerSlowDownEvent event) {
        if(ticks % this.amount.getValue().intValue() != 0) {
            event.setMultiplier(1.0f, 1.0f);
            event.cancel();
        }
    }
}
