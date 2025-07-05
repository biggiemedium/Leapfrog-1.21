package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Screen.RenderDeathTextEvent;
import dev.px.leapfrog.Event.Render.Screen.RenderScreenEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.network.packet.s2c.play.DeathMessageS2CPacket;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/**
 * for Custom zelda screen
 * @see dev.px.leapfrog.UI.Game.ZeldaDeathScreen
 *
 * For zelda injection point
 * @see dev.px.leapfrog.mixin.Network.MixinClientPlayNetworkHandler#redirectDeathScreen(MinecraftClient, Screen) 
 */
@Module.ModuleInterface(name = "Death Adjustments", type = Type.Utility, description = "Adds effects to death")
public class DeathAdjustments extends Module {

    public DeathAdjustments() {

    }

    private BooleanSetting autoRespawn = new BooleanSetting("Auto Respawn", this, false);
    public ModeSetting deathMode = new ModeSetting("Death Mode", this)
            .add(new SubMode("Normal"))
            .add(new SubMode("Zelda")) // Play sound + fade to black
            .setDefault("Normal");

    private BooleanSetting customText = new BooleanSetting("Custom Text", this, true,
            () -> !deathMode.getValue().getName().equalsIgnoreCase("Normal"));

    private final Random random = new Random();

    @Subscribe
    public void onCustomText(RenderDeathTextEvent event) {
        if(this.customText.getValue() && deathMode.getValue().getName().equalsIgnoreCase("Normal")) {
            event.cancel();
            String message = deathMessages[random.nextInt(deathMessages.length)];
            event.setText(Text.of(message));
        }
    }

    @Subscribe
    public void onDeath(RenderScreenEvent event) {
        if(isNullCheck()) return;

        if(autoRespawn.getValue()) {
            if (event.getScreen() instanceof DeathScreen) {
                mc.player.requestRespawn();
                event.cancel();
            }
        }
    }

    private String[] deathMessages = {
            "You croaked.",
            "Outplayed. For now...",
            "hes hacking for sure",
            "That went well... kinda.",
            "Slain, but still stylish",
            "Frog down, but not out...",
            "You croaked. Happens to the best of us.",
            "Insert coin to continue...",
            "Config issue",
            "This ain't it, chief.",

    };
}
