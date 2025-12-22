package dev.px. leapfrog.UI.Game.Menu;

import dev.px.leapfrog. Manager.  Game.  SocialManager;
import dev.px.leapfrog.  Util.ADT.  EntityTracker.  Social.  Relationship;
import dev.px.  leapfrog.Util.  ADT. EntityTracker.Social.SocialProfile;
import net.minecraft.client.MinecraftClient;
import net.  minecraft.client.gui.DrawContext;
import net.minecraft.  client. gui.  Drawable;
import net.minecraft. client.gui.Element;
import net.minecraft.client.gui.  Selectable;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.  client.gui.widget.ButtonWidget;
import net.minecraft. text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public class FriendsListWidget implements Drawable, Element, Selectable {
    private final MinecraftClient client;
    private final int width;
    private final int height;
    private final int top;
    private final SocialManager socialManager;
    private final List<ProfileCard> cards = new ArrayList<>();
    private double scrollAmount = 0.0;
    private static final int CARD_HEIGHT = 60;
    private static final int CARD_WIDTH = 360;
    private static final int CARD_SPACING = 10;

    public FriendsListWidget(MinecraftClient client, int width, int height, int top, SocialManager socialManager) {
        this.client = client;
        this.width = width;
        this.height = height;
        this.top = top;
        this.socialManager = socialManager;
        this.refresh();
    }

    public void refresh() {
        this.cards.clear();
        for (SocialProfile profile : this.socialManager.getAllProfiles()) {
            this.  cards.add(new ProfileCard(profile, this.client, this));
        }
        this.scrollAmount = 0.0; // Reset scroll when refreshing
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Render background (same as keybinding list)
        context.fillGradient(0, this.top, this.width, this.top + this.height, 0xC0101010, 0xD0101010);

        // Check if empty
        if (this.cards.  isEmpty()) {
            Text emptyText = Text.literal("No Relationships yet").formatted(Formatting.  GRAY, Formatting.ITALIC);
            int textWidth = this.client.textRenderer. getWidth(emptyText);
            context.drawText(
                    this.client.textRenderer,
                    emptyText,
                    this.width / 2 - textWidth / 2,
                    this.top + this.height / 2 - 4,
                    0x808080,
                    false
            );
            return;
        }

        // Calculate content area
        int left = this.width / 2 - CARD_WIDTH / 2;
        int bottom = this.top + this.height;

        // Enable scissor for scrolling
        context.enableScissor(0, this.top, this.width, bottom);

        int yPos = this.top + 10 - (int) this.scrollAmount;

        for (ProfileCard card : this. cards) {
            if (yPos + CARD_HEIGHT >= this.top && yPos <= bottom) {
                card.render(context, left, yPos, mouseX, mouseY, delta);
            }
            yPos += CARD_HEIGHT + CARD_SPACING;
        }

        context.disableScissor();

        // Draw scrollbar if needed
        int totalContentHeight = (CARD_HEIGHT + CARD_SPACING) * this.cards.size() + 10;
        if (totalContentHeight > this.height) {
            this. renderScrollbar(context);
        }
    }

    private void renderScrollbar(DrawContext context) {
        int totalContentHeight = (CARD_HEIGHT + CARD_SPACING) * this.cards.size() + 10;
        int scrollbarHeight = Math.max(20, (int) ((float) this.height / totalContentHeight * this.height));
        int scrollbarY = this.top + (int) ((float) this.scrollAmount / (totalContentHeight - this.height) * (this.height - scrollbarHeight));

        int scrollbarX = this.width / 2 + CARD_WIDTH / 2 + 6;

        // Scrollbar track
        context.fill(scrollbarX, this.top, scrollbarX + 6, this.top + this.height, 0xFF000000);

        // Scrollbar thumb
        context.fill(scrollbarX, scrollbarY, scrollbarX + 6, scrollbarY + scrollbarHeight, 0xFF808080);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseY < this.top || mouseY > this.top + this.height) {
            return false;
        }

        int yPos = this.top + 10 - (int) this.scrollAmount;
        int left = this.width / 2 - CARD_WIDTH / 2;

        for (ProfileCard card : this.cards) {
            if (mouseY >= yPos && mouseY <= yPos + CARD_HEIGHT) {
                return card.mouseClicked(mouseX, mouseY, left, yPos, button);
            }
            yPos += CARD_HEIGHT + CARD_SPACING;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        int yPos = this.top + 10 - (int) this.scrollAmount;
        int left = this.width / 2 - CARD_WIDTH / 2;

        for (ProfileCard card :   this.cards) {
            if (mouseY >= yPos && mouseY <= yPos + CARD_HEIGHT) {
                card.mouseReleased(mouseX, mouseY, left, yPos, button);
            }
            yPos += CARD_HEIGHT + CARD_SPACING;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.cards.isEmpty()) {
            return false;
        }

        int totalContentHeight = (CARD_HEIGHT + CARD_SPACING) * this.cards.size() + 10;
        int maxScroll = Math.max(0, totalContentHeight - this.height + 20);

        if (maxScroll > 0) {
            this.scrollAmount = Math.max(0, Math.min(maxScroll, this.scrollAmount - verticalAmount * 20));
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
    public void appendNarrations(NarrationMessageBuilder builder) {

    }

    private static class ProfileCard {
        private final SocialProfile profile;
        private final MinecraftClient client;
        private final FriendsListWidget parent;
        private final ButtonWidget relationshipButton;
        private final ButtonWidget removeButton;

        public ProfileCard(SocialProfile profile, MinecraftClient client, FriendsListWidget parent) {
            this.  profile = profile;
            this.  client = client;
            this.  parent = parent;

            // Dropdown-style button to cycle through relationships
            this.relationshipButton = ButtonWidget.builder(
                    this.getRelationshipText(),
                    (button) -> {
                        Relationship current = this.profile.getRelation();
                        Relationship next = this.getNextRelationship(current);
                        this.profile.setRelation(next);
                        button.setMessage(this.getRelationshipText());
                    }
            ).dimensions(0, 0, 120, 20).build();

            this.removeButton = ButtonWidget.builder(
                    Text.literal("Remove").formatted(Formatting.RED),
                    (button) -> {
                        this.parent. socialManager.removeProfile(this.profile.  getName());
                        this.parent.  refresh();
                    }
            ).dimensions(0, 0, 70, 20).build();
        }

        private Relationship getNextRelationship(Relationship current) {
            return switch (current) {
                case FRIEND -> Relationship.COOL;
                case COOL -> Relationship.NEUTRAL;
                case NEUTRAL -> Relationship.AVOID;
                case AVOID -> Relationship.HOSTILE;
                case HOSTILE -> Relationship.FRIEND;
            };
        }

        private Text getRelationshipText() {
            return switch (this.profile.getRelation()) {
                case FRIEND -> Text. literal("⭐ Friend").formatted(Formatting.GREEN);
                case COOL -> Text.literal("😎 Cool").formatted(Formatting.AQUA);
                case NEUTRAL -> Text.literal("⚪ Neutral").formatted(Formatting.GRAY);
                case AVOID -> Text.literal("⚠ Avoid").formatted(Formatting.  YELLOW);
                case HOSTILE -> Text.literal("⚔ Hostile").formatted(Formatting.RED);
            };
        }

        private int getRelationshipColor() {
            return switch (this.profile. getRelation()) {
                case FRIEND -> 0xFF55FF55;
                case COOL -> 0xFF55FFFF;
                case NEUTRAL -> 0xFFAAAAAA;
                case AVOID -> 0xFFFFFF55;
                case HOSTILE -> 0xFFFF5555;
            };
        }

        public void render(DrawContext context, int x, int y, int mouseX, int mouseY, float delta) {
            // Draw card background with colored border
            int borderColor = this.getRelationshipColor();

            // Outer border (colored)
            context.fill(x - 2, y - 2, x + CARD_WIDTH + 2, y + CARD_HEIGHT + 2, borderColor);

            // Card background (dark)
            context.fill(x, y, x + CARD_WIDTH, y + CARD_HEIGHT, 0xFF2D2D2D);

            // Draw player name (larger)
            Text nameText = Text. literal(this.  profile.getName()).formatted(Formatting.WHITE, Formatting.BOLD);
            context.drawText(
                    this.client.textRenderer,
                    nameText,
                    x + 10,
                    y + 10,
                    0xFFFFFF,
                    true
            );

            // Draw relationship status label
            Text label = Text.literal("Status: ").formatted(Formatting. GRAY);
            context.drawText(
                    this.client. textRenderer,
                    label,
                    x + 10,
                    y + 30,
                    0xAAAAAA,
                    false
            );

            // Position and render relationship button
            this. relationshipButton. setX(x + 60);
            this.relationshipButton. setY(y + 26);
            this.relationshipButton.render(context, mouseX, mouseY, delta);

            // Position and render remove button
            this.removeButton.setX(x + 275);
            this.removeButton.  setY(y + 20);
            this.removeButton.  render(context, mouseX, mouseY, delta);
        }

        public boolean mouseClicked(double mouseX, double mouseY, int cardX, int cardY, int button) {
            // Adjust coordinates relative to card position
            return this.relationshipButton.mouseClicked(mouseX, mouseY, button)
                    || this.removeButton.mouseClicked(mouseX, mouseY, button);
        }

        public void mouseReleased(double mouseX, double mouseY, int cardX, int cardY, int button) {
            this.relationshipButton.mouseReleased(mouseX, mouseY, button);
            this.removeButton.mouseReleased(mouseX, mouseY, button);
        }
    }
}