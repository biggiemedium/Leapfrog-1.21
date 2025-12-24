package dev.px.leapfrog.UI.Game.Menu;

import dev.px.leapfrog. Manager. Client. StashManager;
import dev.px.leapfrog.Util. Constructors. Stash;
import net.minecraft.client.MinecraftClient;
import net. minecraft.client.gui.DrawContext;
import net.minecraft.client.gui. Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui. Selectable;
import net.minecraft. client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft. client.gui.widget.ButtonWidget;
import net.minecraft. text.Text;
import net.minecraft.util. Formatting;
import net.minecraft. util.math.BlockPos;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class StashListWidget implements Drawable, Element, Selectable {
    private final MinecraftClient client;
    private final int width;
    private final int height;
    private final int top;
    private final StashManager stashManager;
    private final List<StashCard> cards = new ArrayList<>();
    private double scrollAmount = 0.0;
    private static final int CARD_HEIGHT = 110; // Increased from 95 to accommodate server info
    private static final int CARD_WIDTH = 420;
    private static final int CARD_SPACING = 10;

    private ButtonWidget filterAllButton;
    private ButtonWidget filterServerButton;
    private boolean filterByCurrentServer = false;
    private String currentServerIp = "";

    public StashListWidget(MinecraftClient client, int width, int height, int top, StashManager stashManager) {
        this.client = client;
        this.width = width;
        this.height = height;
        this.top = top;
        this.stashManager = stashManager;

        // Initialize filter buttons
        this.filterAllButton = ButtonWidget.builder(
                Text.literal("All Servers").formatted(Formatting.WHITE, Formatting.UNDERLINE),
                (button) -> this.setFilter(false)
        ).dimensions(this.width / 2 - 210, this.top - 25, 100, 20).build();

        this.filterServerButton = ButtonWidget. builder(
                Text.literal("This Server").formatted(Formatting.WHITE),
                (button) -> this.setFilter(true)
        ).dimensions(this.width / 2 - 105, this.top - 25, 100, 20).build();

        this.updateCurrentServer();
        this.refresh();
    }

    private void updateCurrentServer() {
        if (this.client.getCurrentServerEntry() != null) {
            this.currentServerIp = this. client.getCurrentServerEntry().address;
        } else if (this.client.isInSingleplayer()) {
            this.currentServerIp = "singleplayer";
        } else {
            this.currentServerIp = "";
        }
    }

    private void setFilter(boolean filterByServer) {
        this.filterByCurrentServer = filterByServer;
        this.updateCurrentServer();

        if (filterByServer) {
            this.filterAllButton.setMessage(Text.literal("All Servers").formatted(Formatting.WHITE));
            this.filterServerButton. setMessage(Text.literal("This Server").formatted(Formatting.WHITE, Formatting.UNDERLINE));
        } else {
            this. filterAllButton.setMessage(Text.literal("All Servers").formatted(Formatting.WHITE, Formatting.UNDERLINE));
            this.filterServerButton.setMessage(Text.literal("This Server").formatted(Formatting.WHITE));
        }

        this.refresh();
    }

    public void refresh() {
        this.cards.clear();
        List<Stash> stashesToDisplay;

        if (this.filterByCurrentServer && !this.currentServerIp. isEmpty()) {
            stashesToDisplay = this.stashManager. getStashesByServer(this.currentServerIp);
        } else {
            stashesToDisplay = new ArrayList<>(this.stashManager.getAllStashes());
        }

        for (Stash stash : stashesToDisplay) {
            this.cards.add(new StashCard(stash, this.client, this));
        }
        this.scrollAmount = 0.0;
    }

    public ButtonWidget getFilterAllButton() {
        return this.filterAllButton;
    }

    public ButtonWidget getFilterServerButton() {
        return this.filterServerButton;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Render filter buttons
        this.filterAllButton.render(context, mouseX, mouseY, delta);
        this.filterServerButton.render(context, mouseX, mouseY, delta);

        // Render background
        context.fillGradient(0, this.top, this.width, this.top + this.height, 0xC0101010, 0xD0101010);

        // Check if empty
        if (this.cards. isEmpty()) {
            String emptyMessage = this.filterByCurrentServer
                    ?  "No stashes on this server"
                    : "No stashes registered yet";
            Text emptyText = Text.literal(emptyMessage).formatted(Formatting. GRAY, Formatting.ITALIC);
            int textWidth = this.client.textRenderer.getWidth(emptyText);
            context.drawText(
                    this.client.textRenderer,
                    emptyText,
                    this.width / 2 - textWidth / 2,
                    this.top + this.height / 2 - 4,
                    0x808080,
                    false
            );

            String helpMessage = this.filterByCurrentServer
                    ? "Try viewing all servers or create stashes on this server"
                    : "Create stashes in-game to track your bases";
            Text helpText = Text.literal(helpMessage).formatted(Formatting.DARK_GRAY);
            int helpWidth = this.client.textRenderer. getWidth(helpText);
            context.drawText(
                    this.client.textRenderer,
                    helpText,
                    this.width / 2 - helpWidth / 2,
                    this.top + this.height / 2 + 10,
                    0x404040,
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

        for (StashCard card : this.cards) {
            if (yPos + CARD_HEIGHT >= this.top && yPos <= bottom) {
                card.render(context, left, yPos, mouseX, mouseY, delta);
            }
            yPos += CARD_HEIGHT + CARD_SPACING;
        }

        context.disableScissor();

        // Draw scrollbar if needed
        int totalContentHeight = (CARD_HEIGHT + CARD_SPACING) * this.cards.size() + 10;
        if (totalContentHeight > this.height) {
            this.renderScrollbar(context);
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
        // Check filter buttons first
        if (this. filterAllButton.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (this.filterServerButton.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (mouseY < this.top || mouseY > this.top + this.height) {
            return false;
        }

        int yPos = this.top + 10 - (int) this.scrollAmount;
        int left = this.width / 2 - CARD_WIDTH / 2;

        for (StashCard card :  this.cards) {
            if (mouseY >= yPos && mouseY <= yPos + CARD_HEIGHT) {
                return card.mouseClicked(mouseX, mouseY, left, yPos, button);
            }
            yPos += CARD_HEIGHT + CARD_SPACING;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.filterAllButton.mouseReleased(mouseX, mouseY, button);
        this.filterServerButton. mouseReleased(mouseX, mouseY, button);

        int yPos = this.top + 10 - (int) this.scrollAmount;
        int left = this.width / 2 - CARD_WIDTH / 2;

        for (StashCard card : this.cards) {
            if (mouseY >= yPos && mouseY <= yPos + CARD_HEIGHT) {
                card. mouseReleased(mouseX, mouseY, left, yPos, button);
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

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        for (StashCard card : this. cards) {
            if (card.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return false;
    }

    public void tick() {
        for (StashCard card : this. cards) {
            card.tick();
        }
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

    private static class StashCard {
        private final Stash stash;
        private final MinecraftClient client;
        private final StashListWidget parent;
        private final ButtonWidget burnButton;
        private final ButtonWidget deleteButton;
        private final ButtonWidget copyPosButton;
        private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MM/dd/yyyy HH:mm");

        public StashCard(Stash stash, MinecraftClient client, StashListWidget parent) {
            this.stash = stash;
            this.client = client;
            this.parent = parent;

            // Burn/Unburn button
            this.burnButton = ButtonWidget.builder(
                    this.getBurnButtonText(),
                    (button) -> {
                        if (this.stash.isBurned()) {
                            this.stash.unburn();
                        } else {
                            this.stash.markBurned();
                        }
                        button.setMessage(this.getBurnButtonText());
                    }
            ).dimensions(0, 0, 90, 20).build();

            // Copy position button
            this.copyPosButton = ButtonWidget.builder(
                    Text.literal("📋 Copy Pos").formatted(Formatting. AQUA),
                    (button) -> {
                        BlockPos pos = this.stash. getPos();
                        String coords = pos.getX() + " " + pos.getY() + " " + pos.getZ();
                        this.client.keyboard.setClipboard(coords);

                        if (this.client.player != null) {
                            this.client.player.sendMessage(
                                    Text.literal("Copied to clipboard: ").formatted(Formatting.GRAY)
                                            . append(Text.literal(coords).formatted(Formatting.WHITE)),
                                    false
                            );
                        }
                    }
            ).dimensions(0, 0, 100, 20).build();

            // Delete button
            this.deleteButton = ButtonWidget.builder(
                    Text.literal("Delete").formatted(Formatting.RED),
                    (button) -> {
                        this.parent.stashManager.unregister(this.stash);
                        this.parent.refresh();
                    }
            ).dimensions(0, 0, 60, 20).build();
        }

        private Text getBurnButtonText() {
            if (this.stash.isBurned()) {
                return Text.literal("🔥 BURNED").formatted(Formatting.RED, Formatting.BOLD);
            } else {
                return Text. literal("Mark Burned").formatted(Formatting. YELLOW);
            }
        }

        private int getBorderColor() {
            if (this.stash.isBurned()) {
                return 0xFFFF0000; // Red
            }

            // Color by tag
            String tag = this.stash.getTag().toUpperCase();
            return switch (tag) {
                case "DUPE" -> 0xFFAA00FF; // Purple
                case "BACKUP" -> 0xFF00AA00; // Green
                case "TEMP" -> 0xFFFFAA00; // Orange
                case "MAIN" -> 0xFF0088FF; // Blue
                case "PUBLIC" -> 0xFFFF5555; // Light Red
                default -> 0xFF888888; // Gray
            };
        }

        private String getDimensionName() {
            String dimKey = this.stash.getDimension().getValue().toString();
            if (dimKey.contains("overworld")) return "Overworld";
            if (dimKey.contains("the_nether")) return "Nether";
            if (dimKey.contains("the_end")) return "End";
            return dimKey;
        }

        private String getServerDisplayName() {
            String serverIp = this.stash.getServerIp();
            if (serverIp == null || serverIp.isEmpty()) {
                return "Unknown Server";
            }
            if (serverIp.equals("singleplayer")) {
                return "Singleplayer";
            }
            // Truncate long server addresses
            if (serverIp.length() > 30) {
                return serverIp.substring(0, 27) + "...";
            }
            return serverIp;
        }

        public void render(DrawContext context, int x, int y, int mouseX, int mouseY, float delta) {
            int borderColor = this.getBorderColor();

            // Outer border (colored based on status/tag)
            context.fill(x - 2, y - 2, x + CARD_WIDTH + 2, y + CARD_HEIGHT + 2, borderColor);

            // Card background (dark)
            context.fill(x, y, x + CARD_WIDTH, y + CARD_HEIGHT, 0xFF2D2D2D);

            // Burned overlay effect
            if (this.stash.isBurned()) {
                context.fill(x, y, x + CARD_WIDTH, y + CARD_HEIGHT, 0x33FF0000);
            }

            // === ROW 1: Position & Dimension ===
            BlockPos pos = this.stash. getPos();
            Text posText = Text.literal("📍 " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ())
                    .formatted(Formatting.WHITE, Formatting.BOLD);
            context.drawText(
                    this.client.textRenderer,
                    posText,
                    x + 10,
                    y + 8,
                    0xFFFFFF,
                    true
            );

            Text dimText = Text.literal("[" + this.getDimensionName() + "]")
                    .formatted(Formatting. GOLD);
            context.drawText(
                    this.client.textRenderer,
                    dimText,
                    x + 10,
                    y + 22,
                    0xFFAA00,
                    false
            );

            // === ROW 2: Server Info ===
            Text serverLabel = Text.literal("Server: ").formatted(Formatting. GRAY);
            Text serverValue = Text.literal(this.getServerDisplayName()).formatted(Formatting. LIGHT_PURPLE, Formatting.BOLD);
            context.drawText(
                    this.client.textRenderer,
                    serverLabel. copy().append(serverValue),
                    x + 10,
                    y + 36,
                    0xFFFFFF,
                    false
            );

            // === ROW 3: Tag & Chest Count ===
            Text tagLabel = Text.literal("Tag: ").formatted(Formatting.GRAY);
            Text tagValue = Text.literal(this.stash. getTag()).formatted(Formatting. YELLOW, Formatting.BOLD);
            context.drawText(
                    this.client.textRenderer,
                    tagLabel.copy().append(tagValue),
                    x + 10,
                    y + 50,
                    0xFFFFFF,
                    false
            );

            Text chestText = Text.literal("📦 " + this.stash.getChestCount() + " chests")
                    .formatted(Formatting.AQUA);
            context.drawText(
                    this.client.textRenderer,
                    chestText,
                    x + 120,
                    y + 50,
                    0x55FFFF,
                    false
            );

            // === ROW 4: Note ===
            Text noteLabel = Text.literal("Note: ").formatted(Formatting.GRAY);
            String noteStr = this.stash.getNote() != null && !this.stash.getNote().isEmpty()
                    ? this.stash.getNote()
                    : "No note";
            Text noteValue = Text.literal(noteStr).formatted(
                    this.stash.getNote() != null && !this.stash.getNote().isEmpty()
                            ?  Formatting.WHITE
                            : Formatting. DARK_GRAY,
                    Formatting.ITALIC
            );

            // Truncate note if too long
            String fullNote = noteLabel.getString() + noteValue.getString();
            if (this.client.textRenderer.getWidth(fullNote) > CARD_WIDTH - 20) {
                String truncated = noteStr.substring(0, Math.min(noteStr.length(), 45)) + "...";
                noteValue = Text.literal(truncated).formatted(
                        this.stash.getNote() != null && !this.stash.getNote().isEmpty()
                                ? Formatting.WHITE
                                : Formatting. DARK_GRAY,
                        Formatting.ITALIC
                );
            }

            context.drawText(
                    this.client.textRenderer,
                    noteLabel.copy().append(noteValue),
                    x + 10,
                    y + 66,
                    0xFFFFFF,
                    false
            );

            // === ROW 5: Created Date ===
            String dateStr = DATE_FORMAT.format(new Date(this.stash.getCreatedAt()));
            Text dateText = Text.literal("Created: " + dateStr).formatted(Formatting.DARK_GRAY);
            context. drawText(
                    this. client.textRenderer,
                    dateText,
                    x + 10,
                    y + 82,
                    0x666666,
                    false
            );

            // === BUTTONS ===
            // Burn button
            this.burnButton.setX(x + 220);
            this.burnButton. setY(y + 8);
            this.burnButton. render(context, mouseX, mouseY, delta);

            // Copy position button
            this.copyPosButton.setX(x + 220);
            this.copyPosButton.setY(y + 35);
            this.copyPosButton.render(context, mouseX, mouseY, delta);

            // Delete button
            this.deleteButton.setX(x + 330);
            this.deleteButton. setY(y + 35);
            this.deleteButton.render(context, mouseX, mouseY, delta);

            // Distance indicator (if player is in same dimension)
            if (this.client.player != null &&
                    this.client.world != null &&
                    this. client.world.getRegistryKey().equals(this.stash.getDimension())) {

                BlockPos playerPos = this.client.player. getBlockPos();
                double distance = Math.sqrt(playerPos.getSquaredDistance(this.stash.getPos()));

                Text distText = Text.literal(String.format("%.0f blocks away", distance))
                        . formatted(Formatting.GREEN);
                context.drawText(
                        this.client.textRenderer,
                        distText,
                        x + 220,
                        y + 65,
                        0x55FF55,
                        false
                );
            }
        }

        public boolean mouseClicked(double mouseX, double mouseY, int cardX, int cardY, int button) {
            return this.burnButton.mouseClicked(mouseX, mouseY, button)
                    || this.copyPosButton.mouseClicked(mouseX, mouseY, button)
                    || this.deleteButton. mouseClicked(mouseX, mouseY, button);
        }

        public void mouseReleased(double mouseX, double mouseY, int cardX, int cardY, int button) {
            this.burnButton.mouseReleased(mouseX, mouseY, button);
            this.copyPosButton.mouseReleased(mouseX, mouseY, button);
            this.deleteButton.mouseReleased(mouseX, mouseY, button);
        }

        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            return false;
        }

        public void tick() {
            // Update burn button text if needed
            this.burnButton.setMessage(this.getBurnButtonText());
        }
    }
}