package dev.px.leapfrog.UI.Game.Menu;

import dev.px.leapfrog.Manager. Notification.NotificationRegisterManager;
import dev.px.leapfrog.Setting.Impl.BooleanSetting;
import dev.px.leapfrog. Setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft. client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui. Selectable;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client. gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public class NotificationSettingsWidget implements Drawable, Element, Selectable {
    private final MinecraftClient client;
    private final int width;
    private final int height;
    private final int top;
    private final NotificationRegisterManager registerManager;
    private final List<SettingEntry> settingEntries = new ArrayList<>();
    private double scrollAmount = 0.0;
    private static final int ENTRY_HEIGHT = 30;
    private static final int ENTRY_WIDTH = 500;

    public NotificationSettingsWidget(MinecraftClient client, int width, int height, int top, NotificationRegisterManager registerManager) {
        this.client = client;
        this.width = width;
        this.height = height;
        this.top = top;
        this.registerManager = registerManager;

        // Populate settings from the NotificationRegisterManager
        for (Setting<? > setting : registerManager.getSettings()) {
            if (setting instanceof BooleanSetting booleanSetting) {
                this.settingEntries.add(new SettingEntry(booleanSetting, this.client));
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Render background - NO BACKGROUND HERE, rendered by parent screen

        // Check if empty
        if (this.settingEntries.isEmpty()) {
            Text emptyText = Text.literal("No notification settings available").formatted(Formatting.GRAY, Formatting.ITALIC);
            int textWidth = this.client. textRenderer.getWidth(emptyText);
            context.drawText(
                    this.client. textRenderer,
                    emptyText,
                    this.width / 2 - textWidth / 2,
                    this. top + this.height / 2 - 4,
                    0x808080,
                    false
            );
            return;
        }

        // Draw title
        Text title = Text.literal("Notification Settings").formatted(Formatting.GOLD, Formatting.BOLD);
        int titleWidth = this.client.textRenderer.getWidth(title);
        context.drawText(
                this.client.textRenderer,
                title,
                this.width / 2 - titleWidth / 2,
                this.top + 10,
                0xFFAA00,
                true
        );

        // Calculate content area
        int left = this.width / 2 - ENTRY_WIDTH / 2;
        int bottom = this.top + this.height;
        int contentTop = this.top + 30;

        // Enable scissor for scrolling
        context.enableScissor(0, contentTop, this.width, bottom);

        int yPos = contentTop + 10 - (int) this.scrollAmount;

        for (SettingEntry entry :  this.settingEntries) {
            if (yPos + ENTRY_HEIGHT >= contentTop && yPos <= bottom) {
                entry.render(context, left, yPos, mouseX, mouseY, delta);
            }
            yPos += ENTRY_HEIGHT;
        }

        context.disableScissor();

        // Draw scrollbar if needed
        int totalContentHeight = ENTRY_HEIGHT * this.settingEntries.size() + 20;
        if (totalContentHeight > this.height - 30) {
            this.renderScrollbar(context, contentTop);
        }
    }

    private void renderScrollbar(DrawContext context, int contentTop) {
        int totalContentHeight = ENTRY_HEIGHT * this.settingEntries.size() + 20;
        int scrollableHeight = this.height - 30;
        int scrollbarHeight = Math.max(20, (int) ((float) scrollableHeight / totalContentHeight * scrollableHeight));
        int maxScroll = Math.max(0, totalContentHeight - scrollableHeight);
        int scrollbarY = contentTop + (maxScroll > 0 ? (int) ((float) this.scrollAmount / maxScroll * (scrollableHeight - scrollbarHeight)) : 0);

        int scrollbarX = this.width / 2 + ENTRY_WIDTH / 2 + 6;

        // Scrollbar track
        context. fill(scrollbarX, contentTop, scrollbarX + 6, this.top + this. height, 0xFF000000);

        // Scrollbar thumb
        context.fill(scrollbarX, scrollbarY, scrollbarX + 6, scrollbarY + scrollbarHeight, 0xFF808080);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseY < this.top + 30 || mouseY > this.top + this.height) {
            return false;
        }

        int yPos = this.top + 40 - (int) this.scrollAmount;
        int left = this.width / 2 - ENTRY_WIDTH / 2;

        for (SettingEntry entry : this.settingEntries) {
            if (mouseY >= yPos && mouseY <= yPos + ENTRY_HEIGHT) {
                return entry.mouseClicked(mouseX, mouseY, left, yPos, button);
            }
            yPos += ENTRY_HEIGHT;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        int yPos = this.top + 40 - (int) this.scrollAmount;
        int left = this.width / 2 - ENTRY_WIDTH / 2;

        for (SettingEntry entry : this.settingEntries) {
            if (mouseY >= yPos && mouseY <= yPos + ENTRY_HEIGHT) {
                entry.mouseReleased(mouseX, mouseY, left, yPos, button);
            }
            yPos += ENTRY_HEIGHT;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.settingEntries.isEmpty()) {
            return false;
        }

        int totalContentHeight = ENTRY_HEIGHT * this.settingEntries.size() + 20;
        int maxScroll = Math.max(0, totalContentHeight - (this.height - 30));

        if (maxScroll > 0) {
            this.scrollAmount = Math.max(0, Math.min(maxScroll, this.scrollAmount - verticalAmount * 15));
            return true;
        }

        return false;
    }

    @Override
    public SelectionType getType() {
        return SelectionType.NONE;
    }

    @Override
    public void setFocused(boolean focused) {}

    @Override
    public boolean isFocused() {
        return false;
    }

    @Override
    public void appendNarrations(NarrationMessageBuilder builder) {}

    private static class SettingEntry {
        private final BooleanSetting setting;
        private final MinecraftClient client;
        private final ButtonWidget toggleButton;

        public SettingEntry(BooleanSetting setting, MinecraftClient client) {
            this.setting = setting;
            this.client = client;

            this.toggleButton = ButtonWidget.builder(
                    this.getButtonText(),
                    (button) -> {
                        this.setting.setValue(!this.setting.getValue());
                        button.setMessage(this.getButtonText());
                    }
            ).dimensions(0, 0, 80, 20).build();
        }

        private Text getButtonText() {
            if (this. setting.getValue()) {
                return Text.literal("ON").formatted(Formatting.GREEN, Formatting.BOLD);
            } else {
                return Text. literal("OFF").formatted(Formatting.RED);
            }
        }

        public void render(DrawContext context, int x, int y, int mouseX, int mouseY, float delta) {
            // Draw setting background
            int bgColor = this.setting.getValue() ? 0x33228B22 : 0x33555555;
            context.fill(x, y, x + ENTRY_WIDTH, y + ENTRY_HEIGHT, bgColor);

            // Draw setting name
            Text nameText = Text. literal(this.setting.getName()).formatted(Formatting.WHITE);
            context.drawText(
                    this.client.textRenderer,
                    nameText,
                    x + 10,
                    y + 10,
                    0xFFFFFF,
                    false
            );

            // Render toggle button
            this.toggleButton.setX(x + ENTRY_WIDTH - 90);
            this.toggleButton. setY(y + 5);
            this.toggleButton. render(context, mouseX, mouseY, delta);

            // Draw border
            int borderColor = this.setting.getValue() ? 0xFF228B22 : 0xFF444444;
            context.fill(x, y, x + ENTRY_WIDTH, y + 1, borderColor);
            context. fill(x, y + ENTRY_HEIGHT - 1, x + ENTRY_WIDTH, y + ENTRY_HEIGHT, borderColor);
        }

        public boolean mouseClicked(double mouseX, double mouseY, int entryX, int entryY, int button) {
            return this.toggleButton.mouseClicked(mouseX, mouseY, button);
        }

        public void mouseReleased(double mouseX, double mouseY, int entryX, int entryY, int button) {
            this.toggleButton.mouseReleased(mouseX, mouseY, button);
        }
    }
}