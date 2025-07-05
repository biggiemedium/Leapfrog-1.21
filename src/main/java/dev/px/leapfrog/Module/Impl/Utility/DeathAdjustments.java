package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import com.google.common.primitives.Booleans;
import dev.px.leapfrog.Event.Render.Screen.RenderDeathTextEvent;
import dev.px.leapfrog.Event.Render.Screen.RenderScreenEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.UI.Game.DeathScreen.ZeldaDeathScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Random;

/**
 * for Custom screens
 * @see ZeldaDeathScreen
 * @see dev.px.leapfrog.UI.Game.DeathScreen.R6DeathScreen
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
            .add(new SubMode("R6"))
            .setDefault("Normal");

    private BooleanSetting customText = new BooleanSetting("Custom Text", this, true,
            () -> !deathMode.getValue().getName().equalsIgnoreCase("Normal"));

    /**
     * @see dev.px.leapfrog.UI.Game.DeathScreen.R6DeathScreen
     */
    // R6 voiceover
    public BooleanSetting announcerVoice = new BooleanSetting("Announcer", this, true,
            () -> !deathMode.getValue().getName().equalsIgnoreCase("R6"));
    private BooleanSetting useContainerFail1    = new BooleanSetting("Container Fail 1", this, true,
            () -> !deathMode.getValue().getName().equalsIgnoreCase("R6") || !announcerVoice.getValue());
    private BooleanSetting useContainerFail2    = new BooleanSetting("Container Fail 2", this, true,
            () -> !deathMode.getValue().getName().equalsIgnoreCase("R6") || !announcerVoice.getValue());
    private BooleanSetting useContainerFail3    = new BooleanSetting("Container Fail 3", this, true,
            () -> !deathMode.getValue().getName().equalsIgnoreCase("R6") || !announcerVoice.getValue());
    private BooleanSetting useContainerFail4    = new BooleanSetting("Container Fail 4", this, true,
            () -> !deathMode.getValue().getName().equalsIgnoreCase("R6") || !announcerVoice.getValue());
    private BooleanSetting useDefuseFail        = new BooleanSetting("Defuse Fail", this, true,
            () -> !deathMode.getValue().getName().equalsIgnoreCase("R6") || !announcerVoice.getValue());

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

    /**
     * Returns a random enabled death sound key (e.g. "zeldagameover").
     * Returns null if none are enabled.
     */
    public String getRandomEnabledDeathSound() {
        ArrayList<String> enabledSounds = new ArrayList<>();

        if (useContainerFail1.getValue())  enabledSounds.add("containerfail1");
        if (useContainerFail2.getValue())  enabledSounds.add("containerfail2");
        if (useContainerFail3.getValue())  enabledSounds.add("containerfail3");
        if (useContainerFail4.getValue())  enabledSounds.add("containerfail4");
        if (useDefuseFail.getValue())      enabledSounds.add("defusefail");

        if (enabledSounds.isEmpty()) return null;

        return enabledSounds.get(random.nextInt(enabledSounds.size()));
    }
}
