package dev.px.leapfrog.Module.Impl.Utility;

import com.google.common.eventbus.Subscribe;
import dev.px.leapfrog.Event.Render.Screen.RenderScreenEvent;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.StringSetting;
import dev.px.leapfrog.Setting.Setting;
import dev.px.leapfrog.mixin.Accessor.GUI.IMixinAbstractSignEditScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;

import java.text.SimpleDateFormat;
import java.util.Date;

@Module.ModuleInterface(name = "Auto Sign", type = Type.Utility, description = "Automatically puts text in a sign")
public class AutoSign extends Module {

    private Setting<String> line1 = new StringSetting("Line 1", this, "<player>");
    private Setting<String> line2 = new StringSetting("Line 2", this, "was here");
    private Setting<String> line3 = new StringSetting("Line 3", this, "--------");
    private Setting<String> line4 = new StringSetting("Line 4", this, "<date>");

    public AutoSign() {

    }

    @Subscribe
    public void onSign(RenderScreenEvent event) {
        if (event.getScreen() instanceof SignEditScreen screen) {
            // Cancel the screen opening to prevent manual editing
            event.cancel();

            // Get the sign block entity using the accessor
            var signBlockEntity = ((IMixinAbstractSignEditScreen) screen).getBlockEntity();
            boolean isFront = ((IMixinAbstractSignEditScreen) screen).isFront();

            // Send the sign update packet directly with our processed text
            mc.getNetworkHandler().sendPacket(new UpdateSignC2SPacket(
                    signBlockEntity.getPos(),
                    isFront,
                    processPlaceholders(line1.getValue()),
                    processPlaceholders(line2.getValue()),
                    processPlaceholders(line3.getValue()),
                    processPlaceholders(line4.getValue())
            ));
        }
    }

    private String processPlaceholders(String text) {
        if (text == null) return "";

        String result = text;

        // Replace <player> with the current player's name
        if (result.contains("<player>")) {
            String playerName = mc.getSession().getUsername();
            result = result.replace("<player>", playerName);
        }

        // Replace <date> with current date
        if (result.contains("<date>")) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            String currentDate = dateFormat.format(new Date());
            result = result. replace("<date>", currentDate);
        }

        // Replace <time> with current time (bonus placeholder)
        if (result.contains("<time>")) {
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
            String currentTime = timeFormat. format(new Date());
            result = result.replace("<time>", currentTime);
        }

        return result;
    }
}