package dev.px.leapfrog.Module.Impl.Visual;

import com.google.common.eventbus.Subscribe;
import com.mojang.authlib.GameProfile;
import dev.px.leapfrog.Event.Game.ChatClearEvent;
import dev.px.leapfrog.Event.Network.Packet.PacketSendEvent;
import dev.px.leapfrog.Event.Render.RenderChatBackgroundEvent;
import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Module.Module;
import dev.px.leapfrog.Module.api.Type;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog.Setting.Impl.ModeSetting;
import dev.px.leapfrog.Setting.Impl.SubMode;
import dev.px.leapfrog.Util.Render.Animation.Animation;
import dev.px.leapfrog.Util.Render.Animation.Easing;
import dev.px.leapfrog.Util.Render.ChatUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.OrderedText;
import net.minecraft.util.Identifier;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Module.ModuleInterface(name = "Chat Adjustments", type = Type.Visual, description = "Modifies chat")
public class ChatAdjustments extends Module {

    private ModeSetting appearance = new ModeSetting("Appearance", this)
            .add(new SubMode("Normal"))
            .add(new SubMode("Clear"))
            .add(new SubMode("Rounded"))
            .add(new SubMode("Outline"))
            .add(new SubMode("Blur"))
            .setDefault("Clear");

    private BooleanSetting longerChat = new BooleanSetting("Longer Chat", this, true);

    /**
     * @author Salhack client
     */
    private BooleanSetting retardChat = new BooleanSetting("Retard Chat", this, false);

    /**
     * @author Meteor client
     */
    private BooleanSetting chatHeads = new BooleanSetting("Chat Heads", this, false);

    private final Set<String> processedMessages = new HashSet<>();

    private static final Pattern TIMESTAMP_PATTERN = Pattern.compile("^(<[0-9]{2}:[0-9]{2}(?::[0-9]{2})?>)");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^(?:<[0-9]{2}:[0-9]{2}>\\s)?<(.*?)>.*");
    private static final Pattern USERNAME_PATTERN_ARROW = Pattern.compile("^([^»]+)\\s*»");
    private static final Pattern USERNAME_PATTERN_COLON = Pattern.compile("^([^:   ]+):");

    private static final int HEAD_SIZE = 8;
    private static final int HEAD_PADDING = 2;

    public ChatHudLine.Visible currentLine;

    private record CustomHeadEntry(String prefix, Identifier texture) {
    }

    private static final List<CustomHeadEntry> CUSTOM_HEAD_ENTRIES = new ArrayList<>();
    private final Animation slideAnimation = new Animation(200f, false, Easing.CUBIC_OUT);

    static {
        registerCustomHead("[Leapfrog]", Identifier.of("leapfrog", "/froggyupscaled.png"));
        registerCustomHead("[Server]", Identifier.of("minecraft", "textures/gui/server_selection.png"));
    }

    public static void registerCustomHead(String prefix, Identifier texture) {
        CUSTOM_HEAD_ENTRIES.add(new CustomHeadEntry(prefix, texture));
    }

    @Subscribe
    public void onRenderChatBackground(RenderChatBackgroundEvent event) {
        switch (this.appearance.getValue().getName()) {
            case "Normal" -> {
                // do nothing
            }
            case "Clear" -> {
                event.cancel();
            }
            case "Rounded" -> {
                event.cancel();
                int alpha = (event.getOriginalColor() >> 24) & 0xFF;
                float alphaFloat = alpha / 255.0f;

                // Draw rounded rectangle shader
                RenderUtil.drawRoundedRectShader(
                        event.getMatrices(),
                        event.getX(),
                        event.getY(),
                        event.getWidth(),
                        event.getHeight(),
                        4.0f,
                        alphaFloat,
                        new Color(0, 0, 0)
                );
            }
            case "Outline" -> {
                event.cancel();
                Leapfrog.NANOVG.beginRender();
                Leapfrog.NANOVG.drawRoundedRectOutline(
                        event.getX(),
                        event.getY(),
                        event.getWidth(),
                        event.getHeight(),
                        4f,
                        new Color(255, 255, 255),
                        1.0f
                );
                Leapfrog.NANOVG.endRender();
            }
            case "Blur" -> {
                event.cancel();
                int alpha = (event.getOriginalColor() >> 24) & 0xFF;
                float alphaFloat = alpha / 255.0f;

                // Draw rounded rectangle shader
                RenderUtil.drawRoundedBlur(
                        event.getMatrices(),
                        event.getX(),
                        event.getY(),
                        event.getWidth(),
                        event.getHeight(),
                        4.0f,
                        new Color(26, 26, 26),
                        5,
                        0.5f
                );
            }
        }
    }

    @Subscribe
    public void onLongerChat(ChatClearEvent event) {
        if (longerChat.getValue()) {
            event.cancel();
        }
    }

    @Subscribe
    public void onChatSend(PacketSendEvent event) {
        if (event.getPacket() instanceof ChatMessageC2SPacket packet) {
            if (retardChat.getValue()) {
                String message = packet.chatMessage();

                if (packet.chatMessage().startsWith("/") || packet.chatMessage().startsWith(Leapfrog.COMMAND.getPrefix()))
                    return;

                if (processedMessages.contains(message)) {
                    processedMessages.remove(message);
                    return;
                }

                event.cancel();
                StringBuilder sb = new StringBuilder();
                char[] chars = message.toCharArray();
                for (int i = 0; i < chars.length; i++) {
                    if (Character.isLetter(chars[i])) {
                        if ((i % 2) == 0) {
                            sb.append(Character.toUpperCase(chars[i]));
                        } else {
                            sb.append(Character.toLowerCase(chars[i]));
                        }
                    } else {
                        sb.append(chars[i]);
                    }
                }

                String modifiedMessage = sb.toString();
                processedMessages.add(modifiedMessage);
                ChatUtil.sendGlobalChat(modifiedMessage);
            }
        }
    }

    public boolean shouldRenderHeads() {
        return chatHeads.getValue();
    }

    public int modifyChatWidth(int width) {
        if (isToggled() && chatHeads.getValue()) {
            return width + HEAD_SIZE + HEAD_PADDING;
        }
        return width;
    }

    public void beforeDrawMessage(DrawContext context, int y, int color) {
        if (!isToggled() || !chatHeads.getValue() || currentLine == null) {
            return;
        }

        String messageText = orderedTextToString(currentLine.content()).trim();
        String cleanText = removeTimestamp(messageText);

        drawTexture(context, cleanText, y, color);
    }

    public void afterDrawMessage() {
        if (!isToggled() || !chatHeads.getValue()) return;
        currentLine = null;
    }

    private String removeTimestamp(String text) {
        Matcher matcher = TIMESTAMP_PATTERN.matcher(text);
        if (matcher.find()) {
            return text.substring(matcher.end()).trim();
        }
        return text;
    }

    private void drawTexture(DrawContext context, String text, int y, int color) {
        int startOffset = 0;

        try {
            Matcher m = TIMESTAMP_PATTERN.matcher(text);
            if (m.find()) startOffset = m.end() + 1;
        } catch (IllegalStateException ignored) {
        }

        int alpha = (color >> 24) & 0xFF;

        for (CustomHeadEntry entry : CUSTOM_HEAD_ENTRIES) {
            if (text.startsWith(entry.prefix(), startOffset)) {
                context.setShaderColor(1.0f, 1.0f, 1.0f, alpha / 255.0f);
                context.drawTexture(
                        entry.texture(),
                        0, y,
                        0, 0,
                        HEAD_SIZE, HEAD_SIZE,
                        HEAD_SIZE, HEAD_SIZE
                );
                context.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
                return;
            }
        }

        GameProfile sender = getSender(text);
        if (sender == null) {
            return;
        }

        if (mc.getNetworkHandler() == null) return;
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(sender.getId());
        if (entry == null) {
            return;
        }

        context.setShaderColor(1.0f, 1.0f, 1.0f, alpha / 255.0f);
        PlayerSkinDrawer.draw(context, entry.getSkinTextures(), 0, y, HEAD_SIZE);
        context.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private GameProfile getSender(String text) {
        if (mc.getNetworkHandler() == null) return null;

        Matcher matcher = USERNAME_PATTERN.matcher(text);
        String username = null;

        if (matcher.find()) {
            username = matcher.group(1);
        } else {
            matcher = USERNAME_PATTERN_ARROW.matcher(text);
            if (matcher.find()) {
                username = matcher.group(1).trim();
            } else {
                matcher = USERNAME_PATTERN_COLON.matcher(text);
                if (matcher.find()) {
                    username = matcher.group(1).trim();
                }
            }
        }

        if (username == null) return null;

        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(username);
        if (entry != null) {
            return entry.getProfile();
        }

        return null;
    }

    private static String orderedTextToString(OrderedText orderedText) {
        StringBuilder sb = new StringBuilder();
        orderedText.accept((index, style, codePoint) -> {
            sb.appendCodePoint(codePoint);
            return true;
        });
        return sb.toString();
    }

    public int getHeadOffset() {
        return HEAD_SIZE + HEAD_PADDING;
    }
}