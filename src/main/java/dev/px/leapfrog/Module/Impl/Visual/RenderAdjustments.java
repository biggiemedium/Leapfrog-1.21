package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Game.GammaEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketReceiveEvent;
import dev.px.leapfrog.Event.Player.PlayerTickEvent;
import dev.px.leapfrog.Event.Render.*;
import dev.px.leapfrog.Event.Render.Camera.RenderCameraDistanceEvent;
import dev.px.leapfrog.Event.Render.Entity.RenderFireworkEvent;
import dev.px.leapfrog.Event.Render.Screen.RenderPotionOverlayEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.NumberSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

@Module.ModuleInterface(name = "Render Adjustments", type = Type.Visual)
public class RenderAdjustments extends Module {

    private final BooleanSetting fullBright = new BooleanSetting("Full bright", this, true);

    // No Render
    private final BooleanSetting darkness = new BooleanSetting("No render darkness", this, true);
    private final BooleanSetting fire = new BooleanSetting("No render fire", this, true);
    private final BooleanSetting hurtCam = new BooleanSetting("No render Hurt Cam", this, true);
    private final BooleanSetting explosions = new BooleanSetting("No render Explosions", this, true);
    private final BooleanSetting fireworks = new BooleanSetting("No render Fireworks", this, false);
    private final BooleanSetting potionsToast = new BooleanSetting("No render Toast", this, false);
    private final BooleanSetting portals = new BooleanSetting("No render Portals", this, true);
    private final BooleanSetting nausea = new BooleanSetting("No Render Nausea", this, true);
    private final BooleanSetting fog = new BooleanSetting("No render Fog", this, false);

    private final BooleanSetting viewClip = new BooleanSetting("View Clip", this, true);
    private final NumberSetting viewClipDistance = new NumberSetting("Clip Distance", this, 3.5, 1.0, 20f, 1,
            () -> !viewClip.getValue());

    // Environment
    private final BooleanSetting dayLightCycle = new BooleanSetting("Daylight cycle", this, true);
    private final ModeSetting dayLightCycleMode = new ModeSetting("Daylight cycle mode", this, () -> !dayLightCycle.getValue())
            .add(new SubMode("Day"))
            .add(new SubMode("Night"))
            .add(new SubMode("Evening"))
            .setDefault("Day");
    private final BooleanSetting weatherCycle = new BooleanSetting("Weather Cycle", this, true);
    private final ModeSetting weatherCycleMode = new ModeSetting("Weather Cycle mode", this, () -> !weatherCycle.getValue())
            .add(new SubMode("Clear"))
            .add(new SubMode("Rain"))
            .add(new SubMode("Thunder"))
            .setDefault("Clear");

    private long oldTime;
    private Long originalTime = null;
    private double originalGamma = 1.0d;
    private boolean gammaInitialized = false;

    @Override
    protected void onDisable() {

    }

    @Subscribe
    public void onFireRender(RenderFireEvent event) {
        if (fire.getValue()) event.cancel();
    }

    @Subscribe
    public void onHurtCamRender(RenderHurtCamEvent event) {
        if (hurtCam.getValue()) event.cancel();
    }

    @Subscribe
    public void onExplosionRender(RenderExplosionEvent event) {
        if (explosions.getValue()) {
            event.cancel();
        }

    }

    @Subscribe
    public void onNauseaRender(RenderNauseaEvent event) {
        if(nausea.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onPortalRender(RenderPortalOverlayEvent event) {
        if(portals.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onFireworkRender(RenderFireworkEvent event) {
        if (fireworks.getValue()) event.cancel();
    }

    @Subscribe
    public void onPacket(PacketReceiveEvent event) {
        if (dayLightCycle.getValue() && event.getPacket() instanceof WorldTimeUpdateS2CPacket packet) {
            oldTime = packet.getTime();
            if (originalTime == null) originalTime = oldTime;
            event.cancel();
        }

        if (event.getPacket() instanceof GameStateChangeS2CPacket packet) {
            if (packet.getReason() == GameStateChangeS2CPacket.RAIN_STARTED
                    || packet.getReason() == GameStateChangeS2CPacket.RAIN_STOPPED
                    || packet.getReason() == GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED
                    || packet.getReason() == GameStateChangeS2CPacket.THUNDER_GRADIENT_CHANGED) {
                event.cancel();
            }
        }
    }

    @Subscribe
    public void onRenderPotionToast(RenderPotionOverlayEvent event) {
        if(potionsToast.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onTick(PlayerTickEvent event) {
        handleDaylightCycle();
        setWeather();
    }

    private void handleDaylightCycle() {
        if (mc.world == null) return;

        if (dayLightCycle.getValue()) {
            String mode = dayLightCycleMode.getValue().getName();
            long newTime;

            if (mode.equalsIgnoreCase("Day")) {
                newTime = 1000L;
            } else if (mode.equalsIgnoreCase("Night")) {
                newTime = 18000L;
            } else {
                newTime = 13000L;
            }

            mc.world.getLevelProperties().setTimeOfDay(newTime);
        } else if (originalTime != null) {
            mc.world.getLevelProperties().setTimeOfDay(originalTime);
            originalTime = null;
        }
    }

    @Subscribe
    public void darkness(RenderDarknessEvent event) {
        if(darkness.getValue()) {
            event.setDarkness(0.0F);
            event.cancel();
        }
    }

    @Subscribe
    public void onGamma(GammaEvent event) {
        if(fullBright.getValue()) {
            event.setGamma(1F);
            event.cancel();
        }
    }

    @Subscribe
    public void viewClip(RenderCameraDistanceEvent event) {
        if(viewClip.getValue() && !Leapfrog.MODULE.isModuleToggled(FreeLook.class)) {
            event.cancel();
            event.setDistance(this.viewClipDistance.getValue().floatValue());
        }
    }

    @Subscribe
    public void onFog(RenderFogEvent event) {
        if(fog.getValue()) {
            event.cancel();
        }
    }

    private void setWeather() {
        switch (this.weatherCycleMode.getValue().getName()) {
            case "Clear" -> {
                mc.world.getLevelProperties().setRaining(false);
                mc.world.setRainGradient(0.0f);
                mc.world.setThunderGradient(0.0f);
            }
            case "Rain" -> {
                mc.world.getLevelProperties().setRaining(true);
                mc.world.setRainGradient(1.0f);
                mc.world.setThunderGradient(0.0f);
            }
            case "Thunder" -> {
                mc.world.getLevelProperties().setRaining(true);
                mc.world.setRainGradient(2.0f);
                mc.world.setThunderGradient(1.0f);
            }
        }
    }
}