package dev.px.leapfrog.Util.Render;

import dev.px.leapfrog.Util.Global;
import net.minecraft.text.Text;

public class ChatUtil implements Global {

    public static void sendGlobalChatMessage(String message) {
        if(mc.player == null) {
            return;
        }
        mc.player.networkHandler.sendChatMessage(message);
    }


    public static void sendClientChatMessage(String message) {
        if(mc.player == null) {
            return;
        }
        mc.inGameHud.getChatHud().addMessage(Text.literal(message));
    }

}
