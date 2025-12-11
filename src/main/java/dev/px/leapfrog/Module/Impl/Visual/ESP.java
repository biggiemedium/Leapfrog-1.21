package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Render3DEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Impl.Visual.esp.BoxESP;
import dev.px.leapfrog.Module.Impl.Visual.esp.R6ESP;
import dev.px.leapfrog.Module.Impl.Visual.esp.SimsESP;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.*;
import dev.px.leapfrog.Util.Math.MathUtil;
import dev.px.leapfrog.Util.Render.WorldRenderer.WorldRendererUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.*;

import java.awt.*;

@Module.ModuleInterface(name = "ESP", type = Type.Visual, description = "Allows you to see entities through walls")
public class ESP extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", this)
            .add(new BoxESP("Box", this))
            .add(new R6ESP("R6", this)) // TODO: Fix
            .add(new SimsESP("Sims", this))
            .setDefault("Box");

    public final BooleanSetting tracers = new BooleanSetting("Tracers", this, false, () -> mode.getValue().getName().equalsIgnoreCase("R6"));
    private final NumberSetting tracerWidth = new NumberSetting("Tracer Width", this, 1.5f, 0.5f, 4.0f, 1,
            () -> !tracers.getValue() || mode.getValue().getName().equalsIgnoreCase("R6"));
    private final ColorSetting tracerColor = new ColorSetting("Tracer Color", this, new Color(255, 255, 255),
            () -> !tracers.getValue() || mode.getValue().getName().equalsIgnoreCase("R6"));
    private final ModeSetting tracerTarget = new ModeSetting("Tracer Target", this, () -> !tracers.getValue() || mode.getValue().getName().equalsIgnoreCase("R6"))
            .add(new SubMode("Feet"))
            .add(new SubMode("Torso"))
            .add(new SubMode("Head"))
            .setDefault("Feet");

    private final BooleanSetting players   = new BooleanSetting("Players", this, true);
    private final BooleanSetting monsters  = new BooleanSetting("Monsters", this, false);
    private final BooleanSetting neutrals  = new BooleanSetting("Neutrals", this, false);
    private final BooleanSetting animals   = new BooleanSetting("Animals", this, false);
    private final BooleanSetting invisibles = new BooleanSetting("Invisible", this, true);
    private final BooleanSetting friends   = new BooleanSetting("Friends", this, false);
  //  private final BooleanSetting portals   = new BooleanSetting("Portals", this, false);

    private final ColorSetting playerColor = new ColorSetting("Player Color", this, new Color(0x00FF00), () -> !players.getValue());
    private final ColorSetting friendColor = new ColorSetting("Friend Color", this, new Color(0x00B7FF), () -> !players.getValue() && !friends.getValue());
    private final ColorSetting monsterColor = new ColorSetting("Monster Color", this, new Color(0xFF5555), () -> !monsters.getValue());
    private final ColorSetting animalColor = new ColorSetting("Animal Color", this, new Color(0x55FF55), () -> !animals.getValue());
    private final ColorSetting neutralColor = new ColorSetting("Neutral Color", this, new Color(0xFFFF55), () -> !neutrals.getValue());
  //  private final ColorSetting portalColor = new ColorSetting("Portal Color", this, new Color(0x671EF3), () -> !neutrals.getValue());

    private NumberSetting distance = new NumberSetting("Distance", this, 75, 0, 300, 0);

    public ESP() {

    }

    @Subscribe
    public void onRender3D(Render3DEvent event) { // Holy shit im retarded... it didn't render because I had it as 2d event not 3d
        if(isNullCheck()) return;

        for (Entity e : mc.world.getEntities()) {
           if(e == null) {
               continue;
           }
           if(e == mc.player) {
               continue;
           }
           if(!(e instanceof PlayerEntity)) {
               continue;
           }

            if (tracers.getValue()) {
                WorldRendererUtil.drawLine(
                        event.getMatrixStack(),
                        MathUtil.getInterpolatedEntityPosition(mc.player, event.getTickDelta()),
                        getTracerTargetVec(e, event.getTickDelta()),
                        this.tracerColor.getValue(),
                        this.tracerWidth.getValue().floatValue());
            }
        }


    }

    private Vec3d getTracerTargetVec(Entity entity, float tickDelta) {
        Vec3d feetPos = MathUtil.getInterpolatedEntityPosition(entity, tickDelta);
        switch (this.tracerTarget.getValue().getName()) {
            case "Feet" -> {
                return feetPos;
            }
            case "Torso" -> {
                return feetPos.add(0.0, entity.getHeight() / 2.0f, 0.0);
            }
            case "Head" -> {
                return entity.getEyePos();
            }
        }
        return feetPos;
    }

    /**
     * Determines whether a given entity should be rendered by the ESP module.
     *
     * @param entity the entity to check
     * @return true if the entity should be rendered, false otherwise
     */
    public boolean shouldRender(Entity entity) {
        if (entity == null || entity == mc.player) return false;
        if (!(entity instanceof LivingEntity)) return false;

        double maxDist = distance.getValue().doubleValue();
        if (entity.squaredDistanceTo(mc.player) > MathUtil.squared(maxDist)) return false;

        if (entity.isInvisible() && !invisibles.getValue()) return false;

        if (!isValidEntityType(entity)) return false;

        if (!friends.getValue() && Leapfrog.SOCIAL.isFriend(entity.getName().getString())) return false;

        return true;
    }

    private boolean isValidEntityType(Entity entity) {
        if (entity instanceof PlayerEntity) {
            return players.getValue();
        }

        return switch (entity.getType().getSpawnGroup()) {
            case MONSTER -> monsters.getValue();
            case CREATURE -> animals.getValue();
            case AMBIENT, WATER_CREATURE, WATER_AMBIENT, UNDERGROUND_WATER_CREATURE -> neutrals.getValue();
            default -> neutrals.getValue(); // fallback for other mob types
        };
    }

    public Color getColorFor(Entity entity) {
        if (entity instanceof PlayerEntity) {
            return (friends.getValue() && Leapfrog.SOCIAL.isFriend(entity.getName().getLiteralString())) ? friendColor.getValue() : playerColor.getValue();
        }

        return switch (entity.getType().getSpawnGroup()) {
            case MONSTER -> monsterColor.getValue();
            case CREATURE -> animalColor.getValue();
            case AMBIENT, WATER_CREATURE, WATER_AMBIENT, UNDERGROUND_WATER_CREATURE -> neutralColor.getValue();
            default -> neutralColor.getValue();
        };
    }

}