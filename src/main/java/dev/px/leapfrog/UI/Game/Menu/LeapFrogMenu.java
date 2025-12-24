package dev.px.leapfrog.UI.Game.Menu;

import dev.px.leapfrog. Leapfrog;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft. client.gui.widget.TextWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.client.option.KeyBinding;
import net. minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util. Formatting;

public class LeapFrogMenu extends Screen {
    private final Screen parent;
    private final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this);
    private KeybindingListWidget keybindingList;
    private FriendsListWidget friendsList;
    private StashListWidget stashList;
    private NotificationSettingsWidget notificationSettings;
    private ButtonWidget resetAllButton;
    private ButtonWidget doneButton;
    private ButtonWidget keybindsTabButton;
    private ButtonWidget friendsTabButton;
    private ButtonWidget stashTabButton;
    private ButtonWidget notificationsTabButton;

    private MenuTab currentTab = MenuTab.KEYBINDS;

    // Consistent content area positioning
    private static final int CONTENT_TOP = 52;
    private static final int STASH_FILTER_OFFSET = 25;

    public LeapFrogMenu(Screen parent) {
        super(Text.literal("LeapFrog Menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.layout.addHeader(new TextWidget(this.title, this.textRenderer));

        // Create tab buttons (4 tabs now)
        int tabWidth = 100;
        int totalTabsWidth = tabWidth * 4 + 6;
        int startX = this.width / 2 - totalTabsWidth / 2;

        this.keybindsTabButton = ButtonWidget.builder(Text.literal("Keybinds"), (button) -> {
            this.switchTab(MenuTab.KEYBINDS);
        }).dimensions(startX, 32, tabWidth, 20).build();

        this.friendsTabButton = ButtonWidget.builder(Text.literal("Friends"), (button) -> {
            this.switchTab(MenuTab.FRIENDS);
        }).dimensions(startX + tabWidth + 2, 32, tabWidth, 20).build();

        this.stashTabButton = ButtonWidget. builder(Text.literal("Stashes"), (button) -> {
            this.switchTab(MenuTab. STASH);
        }).dimensions(startX + (tabWidth + 2) * 2, 32, tabWidth, 20).build();

        this.notificationsTabButton = ButtonWidget.builder(Text.literal("Notifications"), (button) -> {
            this.switchTab(MenuTab.NOTIFICATIONS);
        }).dimensions(startX + (tabWidth + 2) * 3, 32, tabWidth, 20).build();

        this.addDrawableChild(this.keybindsTabButton);
        this.addDrawableChild(this.friendsTabButton);
        this.addDrawableChild(this.stashTabButton);
        this.addDrawableChild(this.notificationsTabButton);

        // Create scrollable keybinding list
        this.keybindingList = new KeybindingListWidget(
                this.client,
                this.width,
                this.height - 116,
                CONTENT_TOP,
                25
        );

        this.keybindingList.addKeybinding(Leapfrog.KEYBINDING. CSGOGUI_KEY);
        this.keybindingList.addKeybinding(Leapfrog.KEYBINDING.DROPDOWNGUI_KEY);
        this.keybindingList.addKeybinding(Leapfrog.KEYBINDING.GLOWGUI_KEY);

        // Create scrollable friends list
        this.friendsList = new FriendsListWidget(
                this.client,
                this. width,
                this.height - 116,
                CONTENT_TOP,
                Leapfrog.SOCIAL
        );

        // Create scrollable stash list - content starts lower due to filter buttons
        this.stashList = new StashListWidget(
                this.client,
                this. width,
                this.height - 116 - STASH_FILTER_OFFSET,
                CONTENT_TOP + STASH_FILTER_OFFSET,
                Leapfrog.STASH
        );

        // Create notification settings widget
        this.notificationSettings = new NotificationSettingsWidget(
                this.client,
                this.width,
                this.height - 116,
                CONTENT_TOP,
                Leapfrog. NOTIFICATION. getRegisterManager()
        );

        this.addSelectableChild(this.keybindingList);
        this.addSelectableChild(this.friendsList);
        this.addSelectableChild(this.stashList);
        this.addSelectableChild(this.notificationSettings);

        // Create centered Reset All button (above Done button)
        this.resetAllButton = ButtonWidget.builder(Text.translatable("controls.resetAll"), (button) -> {
            if (this.currentTab == MenuTab.KEYBINDS) {
                Leapfrog.KEYBINDING.CSGOGUI_KEY.setBoundKey(Leapfrog. KEYBINDING.CSGOGUI_KEY.getDefaultKey());
                Leapfrog.KEYBINDING. DROPDOWNGUI_KEY.setBoundKey(Leapfrog.KEYBINDING.DROPDOWNGUI_KEY.getDefaultKey());
                Leapfrog.KEYBINDING. GLOWGUI_KEY.setBoundKey(Leapfrog.KEYBINDING.GLOWGUI_KEY.getDefaultKey());

                this.keybindingList.update();
                KeyBinding.updateKeysByCode();
                this.client.options.write();
            }
        }).dimensions(this.width / 2 - 100, this.height - 52, 200, 20).build();

        // Create centered Done button (below Reset All)
        this.doneButton = ButtonWidget.builder(ScreenTexts.DONE, (button) -> {
            this.close();
        }).dimensions(this.width / 2 - 100, this.height - 28, 200, 20).build();

        this.addDrawableChild(this. resetAllButton);
        this.addDrawableChild(this. doneButton);

        // Add stash filter buttons to the screen
        this.addDrawableChild(this.stashList. getFilterAllButton());
        this.addDrawableChild(this.stashList.getFilterServerButton());

        this.initTabNavigation();
        this.updateTabButtons();
    }

    private void switchTab(MenuTab tab) {
        this.currentTab = tab;
        this.updateTabButtons();
    }

    private void updateTabButtons() {
        // All text white, but selected tab is underlined
        this.keybindsTabButton.setMessage(Text.literal("Keybinds").formatted(Formatting.WHITE));
        this.friendsTabButton.setMessage(Text.literal("Friends").formatted(Formatting. WHITE));
        this.stashTabButton.setMessage(Text. literal("Stashes").formatted(Formatting.WHITE));
        this.notificationsTabButton.setMessage(Text.literal("Notifications").formatted(Formatting.WHITE));

        this.resetAllButton.visible = false;
        this.stashList.getFilterAllButton().visible = false;
        this.stashList. getFilterServerButton().visible = false;

        switch (this.currentTab) {
            case KEYBINDS:
                this.keybindsTabButton.setMessage(Text.literal("Keybinds").formatted(Formatting.WHITE, Formatting.UNDERLINE));
                this.resetAllButton.visible = true;
                break;
            case FRIENDS:
                this.friendsTabButton. setMessage(Text.literal("Friends").formatted(Formatting.WHITE, Formatting.UNDERLINE));
                break;
            case STASH:
                this.stashTabButton.setMessage(Text.literal("Stashes").formatted(Formatting.WHITE, Formatting.UNDERLINE));
                this.stashList.getFilterAllButton().visible = true;
                this. stashList.getFilterServerButton().visible = true;
                break;
            case NOTIFICATIONS:
                this.notificationsTabButton.setMessage(Text.literal("Notifications").formatted(Formatting. WHITE, Formatting.UNDERLINE));
                break;
        }
    }

    @Override
    protected void initTabNavigation() {
        this.layout.refreshPositions();
    }

    @Override
    public void close() {
        if (this.parent != null) {
            this. client.setScreen(this.parent);
        } else {
            super.close();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        // Render consistent background for ALL tabs - always starts at CONTENT_TOP
        int contentHeight = this.height - 116;
        context.fillGradient(0, CONTENT_TOP, this.width, CONTENT_TOP + contentHeight, 0xC0101010, 0xD0101010);

        // Render the appropriate list based on current tab
        switch (this.currentTab) {
            case KEYBINDS:
                this.keybindingList.render(context, mouseX, mouseY, delta);
                // Update Reset All button state
                boolean anyNonDefault = ! Leapfrog.KEYBINDING.CSGOGUI_KEY.isDefault()
                        || ! Leapfrog.KEYBINDING.DROPDOWNGUI_KEY.isDefault()
                        || !Leapfrog. KEYBINDING.GLOWGUI_KEY.isDefault();
                this.resetAllButton. active = anyNonDefault;
                break;
            case FRIENDS:
                this.friendsList.render(context, mouseX, mouseY, delta);
                break;
            case STASH:
                this.stashList.render(context, mouseX, mouseY, delta);
                break;
            case NOTIFICATIONS:
                this. notificationSettings.render(context, mouseX, mouseY, delta);
                break;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        switch (this.currentTab) {
            case KEYBINDS:
                return this.keybindingList. mouseClicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
            case FRIENDS:
                return this.friendsList.mouseClicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
            case STASH:
                return this.stashList. mouseClicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
            case NOTIFICATIONS:
                return this.notificationSettings.mouseClicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        switch (this.currentTab) {
            case KEYBINDS:
                return this.keybindingList.mouseReleased(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
            case FRIENDS:
                return this.friendsList.mouseReleased(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
            case STASH:
                return this.stashList.mouseReleased(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
            case NOTIFICATIONS:
                return this.notificationSettings.mouseReleased(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        switch (this.currentTab) {
            case KEYBINDS:
                return this.keybindingList.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
                        || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
            case FRIENDS:
                return this.friendsList.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
                        || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
            case STASH:
                return this.stashList.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
                        || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
            case NOTIFICATIONS:
                return this. notificationSettings.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
                        || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.currentTab == MenuTab. KEYBINDS) {
            return this.keybindingList.keyPressed(keyCode, scanCode, modifiers)
                    || super.keyPressed(keyCode, scanCode, modifiers);
        } else if (this.currentTab == MenuTab.STASH) {
            return this.stashList.keyPressed(keyCode, scanCode, modifiers)
                    || super.keyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.currentTab == MenuTab.STASH) {
            this.stashList.tick();
        }
    }

    private enum MenuTab {
        KEYBINDS,
        FRIENDS,
        STASH,
        NOTIFICATIONS
    }
}