package dev.px.leapfrog.UI.Game.Menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client. gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net. minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class KeybindingListWidget extends AlwaysSelectedEntryListWidget<KeybindingListWidget. KeybindingEntry> {
    private final List<KeybindingEntry> entries = new ArrayList<>();

    public KeybindingListWidget(MinecraftClient client, int width, int height, int top, int itemHeight) {
        super(client, width, height, top, itemHeight);
    }

    public void addKeybinding(KeyBinding keyBinding) {
        KeybindingEntry entry = new KeybindingEntry(keyBinding, this.client, this);
        this.entries.add(entry);
        this.addEntry(entry);
    }

    public void update() {
        for (KeybindingEntry entry :  this.entries) {
            entry.update();
        }
    }

    @Override
    public int getRowWidth() {
        return 400;
    }

    @Override
    protected int getScrollbarX() {
        return this.width / 2 + 210;
    }

    @Override
    protected void drawMenuListBackground(DrawContext context) {
        // don't draw background
    }

    public static class KeybindingEntry extends AlwaysSelectedEntryListWidget. Entry<KeybindingEntry> {
        private final KeyBinding keyBinding;
        private final ButtonWidget keyButton;
        private final ButtonWidget resetButton;
        private final MinecraftClient client;
        private final KeybindingListWidget parent;
        private boolean isListening = false;

        public KeybindingEntry(KeyBinding keyBinding, MinecraftClient client, KeybindingListWidget parent) {
            this.keyBinding = keyBinding;
            this.client = client;
            this.parent = parent;

            this.keyButton = ButtonWidget.builder(
                    this.getKeyText(),
                    (button) -> {
                        this.isListening = ! this.isListening;
                        if (this.isListening) {
                            button.setMessage(Text.literal("> ").append(button.getMessage()).append(" <").formatted(Formatting.YELLOW));
                        } else {
                            this.update();
                        }
                    }
            ).dimensions(0, 0, 75, 20).build();

            this.resetButton = ButtonWidget. builder(
                    Text.translatable("controls.reset"),
                    (button) -> {
                        this.keyBinding.setBoundKey(this.keyBinding.getDefaultKey());
                        this.update();
                        net.minecraft.client.option.KeyBinding.updateKeysByCode();
                        this.client. options.write();
                    }
            ).dimensions(0, 0, 50, 20).build();

            this.update();
        }

        public void update() {
            this. keyButton.setMessage(this.getKeyText());
            this.resetButton.active = ! this.keyBinding.isDefault();
        }

        private Text getKeyText() {
            if (this.keyBinding.isUnbound()) {
                return Text.literal("NONE").formatted(Formatting.WHITE);
            }

            // Check for conflicts
            boolean hasConflict = false;
            for (KeybindingEntry entry : this.parent.entries) {
                if (entry != this && ! entry.keyBinding.isUnbound() &&
                        entry.keyBinding.equals(this.keyBinding)) {
                    hasConflict = true;
                    break;
                }
            }

            return this.keyBinding.getBoundKeyLocalizedText().copy()
                    .formatted(hasConflict ? Formatting.RED : Formatting.WHITE);
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
                           int mouseX, int mouseY, boolean hovered, float tickDelta) {
            // Draw label using the KeyBinding's translation key
            Text labelText = Text.translatable(this.keyBinding.getTranslationKey());
            context.drawText(
                    this.client.textRenderer,
                    labelText,
                    x + 90 - this.client.textRenderer.getWidth(labelText),
                    y + (entryHeight - 8) / 2,
                    0xFFFFFF,
                    false
            );

            // Position and render key button
            this.keyButton. setX(x + 105);
            this.keyButton. setY(y);
            this.keyButton.render(context, mouseX, mouseY, tickDelta);

            // Position and render reset button
            this.resetButton.setX(x + 185);
            this.resetButton. setY(y);
            this.resetButton.render(context, mouseX, mouseY, tickDelta);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (this.resetButton.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
            if (this.keyButton.mouseClicked(mouseX, mouseY, button)) {
                // Disable other listening buttons
                for (KeybindingEntry entry : this.parent.entries) {
                    if (entry != this && entry.isListening) {
                        entry.isListening = false;
                        entry.update();
                    }
                }
                return true;
            }
            return false;
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            return this.keyButton.mouseReleased(mouseX, mouseY, button)
                    || this.resetButton.mouseReleased(mouseX, mouseY, button);
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (this.isListening) {
                // Check for Backspace or Delete to unbind the key
                if (keyCode == GLFW. GLFW_KEY_BACKSPACE || keyCode == GLFW. GLFW_KEY_DELETE) {
                    this.keyBinding.setBoundKey(net.minecraft.client.util.InputUtil. UNKNOWN_KEY);
                    this. isListening = false;
                    this.parent.update();
                    net.minecraft.client.option.KeyBinding.updateKeysByCode();
                    this.client.options. write();
                    return true;
                } else if (keyCode == GLFW. GLFW_KEY_ESCAPE) {
                    // ESC cancels the listening without changing the binding
                    this.isListening = false;
                    this. update();
                    return true;
                } else {
                    // Set the new key
                    this.keyBinding.setBoundKey(net.minecraft.client.util.InputUtil.fromKeyCode(keyCode, scanCode));
                    this.isListening = false;
                    this.parent. update();
                    net.minecraft.client.option.KeyBinding. updateKeysByCode();
                    this.client.options.write();
                    return true;
                }
            }
            return false;
        }

        @Override
        public Text getNarration() {
            return Text.translatable(this.keyBinding.getTranslationKey())
                    .append(":  ")
                    .append(this. keyBinding.getBoundKeyLocalizedText());
        }
    }
}