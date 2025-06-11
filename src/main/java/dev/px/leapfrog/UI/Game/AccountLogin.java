package dev.px.leapfrog.UI.Game;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Client.AccountManager;
import dev.px.leapfrog.Util.Account.Account;
import dev.px.leapfrog.Util.Account.MicrosoftAuth;
import dev.px.leapfrog.mixin.Accessor.IMixinMinecraftClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.client.session.Session;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

/**
 * Account login screen that provides Microsoft OAuth authentication functionality
 *
 * @see dev.px.leapfrog.Util.Account.MicrosoftAuth
 * @see dev.px.leapfrog.Manager.Client.AccountManager
 */
public class AccountLogin extends Screen {

    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int HEADER_HEIGHT = 60;
    private static final int FOOTER_HEIGHT = 80;

    private AccountListWidget accountList;
    private ButtonWidget addAccountButton;
    private ButtonWidget logoutButton;
    private ButtonWidget backButton;

    private String statusMessage = "";
    private int statusColor = 0xFFFFFF;
    private boolean isLoggingIn = false;
    private CompletableFuture<Void> currentLoginTask;

    public AccountLogin() {
        super(Text.literal("Account Manager"));
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int listTop = HEADER_HEIGHT;
        int listBottom = this.height - FOOTER_HEIGHT;

        /**
         * Updated init method section for AccountListWidget instantiation
         */
        this.accountList = new AccountListWidget(
                this.client,
                this.width,
                this.height,
                listTop,
                listBottom
        );

        this.addSelectableChild(this.accountList);

        this.addAccountButton = ButtonWidget.builder(
                        Text.literal("Add Microsoft Account"),
                        button -> this.loginWithMicrosoft()
                )
                .dimensions(centerX - BUTTON_WIDTH / 2, this.height - 65, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addDrawableChild(this.addAccountButton);

        this.logoutButton = ButtonWidget.builder(
                        Text.literal("Logout Current Account"),
                        button -> this.logoutCurrentAccount()
                )
                .dimensions(centerX - BUTTON_WIDTH / 2, this.height - 40, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addDrawableChild(this.logoutButton);

        this.backButton = ButtonWidget.builder(
                        Text.literal("Back"),
                        button -> this.close()
                )
                .dimensions(centerX - BUTTON_WIDTH / 2, this.height - 15, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addDrawableChild(this.backButton);

        refreshAccountList();
        updateButtonStates();
    }

    /**
     * Refreshes the account list display
     */
    private void refreshAccountList() {
        this.accountList.clearAllEntries();

        if (Leapfrog.ACCOUNT != null && !Leapfrog.ACCOUNT.isEmpty()) {
            for (Account account : Leapfrog.ACCOUNT.getAllAccounts()) {
                this.accountList.addAccountEntry(new AccountEntry(account));
            }
        }
    }

    /**
     * Gets the current username to display in the UI
     */
    private String getCurrentUsername() {
        if (this.client != null && this.client.getSession() != null) {
            String username = this.client.getSession().getUsername();
            return username.equals("Player") ? "Not logged in" : username;
        }
        return "Not logged in";
    }

    /**
     * Updates button states based on current login status and session state
     */
    private void updateButtonStates() {
        boolean hasCurrentSession = this.client != null &&
                this.client.getSession() != null &&
                !this.client.getSession().getUsername().equals("Player");

        this.addAccountButton.active = !isLoggingIn;
        this.logoutButton.active = hasCurrentSession && !isLoggingIn;
    }

    /**
     * Initiates the Microsoft OAuth login process by opening browser and starting authentication flow
     */
    private void loginWithMicrosoft() {
        if (isLoggingIn) return;

        isLoggingIn = true;
        setStatusMessage("Starting Microsoft login...", 0xFFFFFF);
        updateButtonStates();

        String state = UUID.randomUUID().toString();

        URI authUrl = MicrosoftAuth.getMSAuthLink(state);
        if (authUrl != null) {
            setStatusMessage("Opening browser... Please complete login", 0xFFFFFF);
            Util.getOperatingSystem().open(authUrl);

            this.currentLoginTask = this.performMicrosoftLogin(state);
        } else {
            setStatusMessage("Failed to generate login URL", 0xFF5555);
            isLoggingIn = false;
            updateButtonStates();
        }
    }

    /**
     * Performs the complete Microsoft authentication flow
     */
    private CompletableFuture<Void> performMicrosoftLogin(String state) {
        return CompletableFuture.supplyAsync(() -> {
                    try {
                        setStatusMessage("Waiting for authorization code...", 0xFFFFFF);
                        String authCode = MicrosoftAuth.acquireMSAuthCode(state, MinecraftClient.getInstance()).get();

                        setStatusMessage("Exchanging authorization code...", 0xFFFFFF);
                        Map<String, String> tokens = MicrosoftAuth.acquireMSAccessTokens(authCode, MinecraftClient.getInstance()).get();

                        setStatusMessage("Authenticating with Xbox Live...", 0xFFFFFF);
                        String accessToken = tokens.get("access_token");
                        String refreshToken = tokens.get("refresh_token");

                        String xboxToken = MicrosoftAuth.acquireXboxAccessToken(accessToken, MinecraftClient.getInstance()).get();

                        setStatusMessage("Getting Xbox XSTS token...", 0xFFFFFF);
                        Map<String, String> xstsData = MicrosoftAuth.acquireXboxXstsToken(xboxToken, MinecraftClient.getInstance()).get();

                        setStatusMessage("Authenticating with Minecraft...", 0xFFFFFF);
                        String xstsToken = xstsData.get("Token");
                        String userHash = xstsData.get("uhs");

                        String mcToken = MicrosoftAuth.acquireMCAccessToken(xstsToken, userHash, MinecraftClient.getInstance()).get();

                        setStatusMessage("Getting Minecraft profile...", 0xFFFFFF);
                        Session session = MicrosoftAuth.login(mcToken, MinecraftClient.getInstance()).get();

                        return new LoginResult(session, accessToken, refreshToken, mcToken);
                    } catch (Exception e) {
                        throw new RuntimeException("Authentication failed", e);
                    }
                }, MinecraftClient.getInstance())
                .thenCompose(result ->
                        CompletableFuture.runAsync(() -> {
                            ((IMixinMinecraftClient) this.client).setSession(result.session);

                            Account account = new Account(
                                    result.refreshToken,
                                    result.accessToken,
                                    result.session.getUsername()
                            );

                            initializeAccountManagerIfNeeded();
                            registerAccountIfManagerExists(account);

                            setStatusMessage("Successfully added account: " + result.session.getUsername(), 0x55FF55);
                            Leapfrog.LOGGER.info("Successfully logged in as: " + result.session.getUsername());

                            isLoggingIn = false;
                            refreshAccountList();
                            updateButtonStates();
                        }, MinecraftClient.getInstance())
                )
                .exceptionally(throwable -> {
                    Leapfrog.LOGGER.error("Microsoft login failed", throwable);

                    MinecraftClient.getInstance().execute(() -> {
                        setStatusMessage("Login failed: " + (throwable.getCause() != null ?
                                throwable.getCause().getMessage() : throwable.getMessage()), 0xFF5555);
                        isLoggingIn = false;
                        updateButtonStates();
                    });

                    return null;
                });
    }

    /**
     * Sets the status message with color
     */
    private void setStatusMessage(String message, int color) {
        this.statusMessage = message;
        this.statusColor = color;
    }

    /**
     * Switches to the specified account
     */
    private void switchToAccount(Account account) {
        if (account == null) return;

        try {
            Session session = new Session(
                    account.getUsername(),
                    UUID.randomUUID(),
                    account.getAccessToken(),
                    java.util.Optional.empty(),
                    java.util.Optional.empty(),
                    Session.AccountType.MSA
            );

            ((IMixinMinecraftClient) this.client).setSession(session);

            if (Leapfrog.ACCOUNT != null) {
                Leapfrog.ACCOUNT.setCurrentAccount(account);
            }

            setStatusMessage("Switched to account: " + account.getUsername(), 0x55FF55);
            updateButtonStates();
            refreshAccountList();
            Leapfrog.LOGGER.info("Switched to account: " + account.getUsername());
        } catch (Exception e) {
            setStatusMessage("Failed to switch accounts: " + e.getMessage(), 0xFF5555);
            Leapfrog.LOGGER.error("Failed to switch accounts", e);
        }
    }

    /**
     * Removes the specified account from the manager
     */
    private void removeAccount(Account account) {
        if (account == null || Leapfrog.ACCOUNT == null) return;

        boolean wasCurrentAccount = isCurrentAccount(account);

        if (Leapfrog.ACCOUNT.removeAccount(account.getUsername())) {
            if (wasCurrentAccount) {
                logoutCurrentAccount();
            }
            setStatusMessage("Removed account: " + account.getUsername(), 0x55FF55);
            refreshAccountList();
            updateButtonStates();
        } else {
            setStatusMessage("Failed to remove account: " + account.getUsername(), 0xFF5555);
        }
    }

    /**
     * Checks if the given account is the current account
     */
    private boolean isCurrentAccount(Account account) {
        if (this.client == null || this.client.getSession() == null || account == null) {
            return false;
        }
        return this.client.getSession().getUsername().equals(account.getUsername());
    }

    /**
     * Logs out the current account and creates an offline session
     */
    private void logoutCurrentAccount() {
        if (this.client != null && this.client.getSession() != null) {
            String username = this.client.getSession().getUsername();

            Session offlineSession = new Session(
                    "Player",
                    UUID.randomUUID(),
                    "",
                    java.util.Optional.empty(),
                    java.util.Optional.empty(),
                    Session.AccountType.LEGACY
            );

            ((IMixinMinecraftClient) this.client).setSession(offlineSession);

            if (Leapfrog.ACCOUNT != null) {
                Leapfrog.ACCOUNT.setCurrentAccount(null);
            }

            setStatusMessage("Logged out from: " + username, 0x55FF55);
            updateButtonStates();
            refreshAccountList();
            Leapfrog.LOGGER.info("Logged out from account: " + username);
        }
    }

    /**
     * Initializes the AccountManager if it doesn't exist yet
     */
    private void initializeAccountManagerIfNeeded() {
        if (Leapfrog.ACCOUNT == null) {
            Leapfrog.ACCOUNT = new AccountManager();
            Leapfrog.LOGGER.info("AccountManager initialized for login screen");
        }
    }

    /**
     * Registers the account with the AccountManager if it exists
     */
    private void registerAccountIfManagerExists(Account account) {
        if (Leapfrog.ACCOUNT != null) {
            try {
                if (!Leapfrog.ACCOUNT.hasAccount(account.getUsername())) {
                    Leapfrog.ACCOUNT.register(account);
                }
                Leapfrog.ACCOUNT.setCurrentAccount(account);
            } catch (Exception e) {
                Leapfrog.LOGGER.warn("Failed to register account with manager: " + e.getMessage());
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        this.accountList.render(context, mouseX, mouseY, delta);

        super.render(context, mouseX, mouseY, delta);

        context.getMatrices().push();
        context.getMatrices().translate(0.0f, 0.0f, 1000.0f);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                20,
                0xFFFFFF
        );

        String currentAccountText = "Current: " + getCurrentUsername();
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                currentAccountText,
                this.width / 2,
                35,
                isCurrentAccount(null) ? 0x888888 : 0x55FF55
        );

        if (!statusMessage.isEmpty()) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    statusMessage,
                    this.width / 2,
                    this.height - 100,
                    statusColor
            );
        }

        if (isLoggingIn) {
            String loadingText = "Adding account" + ".".repeat((int) ((System.currentTimeMillis() / 500) % 4));
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    loadingText,
                    this.width / 2,
                    this.height - 85,
                    0xFFFFFF
            );
        }

        context.getMatrices().pop();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        if (currentLoginTask != null && !currentLoginTask.isDone()) {
            currentLoginTask.cancel(true);
        }

        isLoggingIn = false;
        super.close();
    }

    @Override
    public void tick() {
        super.tick();
        updateButtonStates();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return !isLoggingIn;
    }

    /**
     * Custom list widget for displaying accounts with built-in scrolling functionality.
     * Extends AlwaysSelectedEntryListWidget to provide native Minecraft scrolling behavior.
     */
    private class AccountListWidget extends AlwaysSelectedEntryListWidget<AccountEntry> {

        private static final int ROW_WIDTH = 300;
        private static final int DEFAULT_ITEM_HEIGHT = 25;

        public AccountListWidget(MinecraftClient client, int width, int height, int top, int bottom) {
            super(client, width, height, top, DEFAULT_ITEM_HEIGHT);
        }

        @Override
        public int getRowWidth() {
            return ROW_WIDTH;
        }

        @Override
        protected void drawMenuListBackground(DrawContext context) {
            context.fill(
                    this.getX(),
                    this.getY(),
                    this.getX() + this.getWidth(),
                    this.getY() + this.getHeight(),
                    0x40000000
            );
        }

        /**
         * Public method to clear all entries from the list.
         * This is a workaround for the protected clearEntries() method.
         */
        public void clearAllEntries() {
            this.children().clear();
            this.setSelected(null);
        }

        /**
         * Public method to add an entry to the list.
         *
         * @param entry The account entry to add
         * @return The index of the added entry
         */
        public int addAccountEntry(AccountEntry entry) {
            return this.addEntry(entry);
        }
    }

    /**
     * Individual account entry representing a single account in the scrollable list.
     * Contains interactive buttons for switching and removing accounts.
     */
    private class AccountEntry extends AlwaysSelectedEntryListWidget.Entry<AccountEntry> {

        private static final int BUTTON_WIDTH = 50;
        private static final int BUTTON_HEIGHT = 18;
        private static final int TEXT_PADDING = 5;
        private static final int BUTTON_SPACING = 5;
        private static final int CURRENT_ACCOUNT_COLOR = 0x8000AA00;
        private static final int HOVERED_COLOR = 0x40FFFFFF;
        private static final int DEFAULT_COLOR = 0x20000000;
        private static final int TEXT_COLOR = 0xFFFFFF;
        private static final int CURRENT_TEXT_COLOR = 0x888888;

        private final Account account;
        private final ButtonWidget switchButton;
        private final ButtonWidget removeButton;

        public AccountEntry(Account account) {
            this.account = account;

            this.switchButton = ButtonWidget.builder(
                            Text.literal("Switch"),
                            button -> switchToAccount(this.account)
                    )
                    .dimensions(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT)
                    .build();

            this.removeButton = ButtonWidget.builder(
                            Text.literal("Remove"),
                            button -> removeAccount(this.account)
                    )
                    .dimensions(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT)
                    .build();
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
                           int mouseX, int mouseY, boolean hovered, float tickDelta) {
            boolean isCurrent = isCurrentAccount(this.account);

            renderEntryBackground(context, x, y, entryWidth, entryHeight, isCurrent, hovered);
            renderAccountName(context, x, y, entryHeight, isCurrent);
            renderButtons(context, x, y, entryWidth, entryHeight, mouseX, mouseY, tickDelta, isCurrent);
        }

        /**
         * Renders the background of the account entry with appropriate highlighting.
         */
        private void renderEntryBackground(DrawContext context, int x, int y, int entryWidth, int entryHeight,
                                           boolean isCurrent, boolean hovered) {
            int backgroundColor = isCurrent ? CURRENT_ACCOUNT_COLOR :
                    (hovered ? HOVERED_COLOR : DEFAULT_COLOR);
            context.fill(x, y, x + entryWidth, y + entryHeight, backgroundColor);
        }

        /**
         * Renders the account username with current account indicator if applicable.
         */
        private void renderAccountName(DrawContext context, int x, int y, int entryHeight, boolean isCurrent) {
            String displayName = this.account.getUsername();
            Text nameText = Text.literal(displayName);

            if (isCurrent) {
                nameText = nameText.copy().formatted(Formatting.GREEN);
            }

            int nameX = x + TEXT_PADDING;
            int nameY = y + (entryHeight - 8) / 2;

            context.drawTextWithShadow(
                    AccountLogin.this.textRenderer,
                    nameText,
                    nameX,
                    nameY,
                    TEXT_COLOR
            );

            if (isCurrent) {
                int currentLabelX = nameX + AccountLogin.this.textRenderer.getWidth(displayName) + TEXT_PADDING;
                context.drawTextWithShadow(
                        AccountLogin.this.textRenderer,
                        Text.literal("(Current)").formatted(Formatting.GRAY),
                        currentLabelX,
                        nameY,
                        CURRENT_TEXT_COLOR
                );
            }
        }

        /**
         * Renders the interactive buttons for switching and removing accounts.
         */
        private void renderButtons(DrawContext context, int x, int y, int entryWidth, int entryHeight,
                                   int mouseX, int mouseY, float tickDelta, boolean isCurrent) {
            int buttonY = y + (entryHeight - BUTTON_HEIGHT) / 2;

            if (!isCurrent) {
                this.switchButton.setX(x + entryWidth - (BUTTON_WIDTH * 2) - (BUTTON_SPACING * 2));
                this.switchButton.setY(buttonY);
                this.switchButton.render(context, mouseX, mouseY, tickDelta);
            }

            this.removeButton.setX(x + entryWidth - BUTTON_WIDTH - BUTTON_SPACING);
            this.removeButton.setY(buttonY);
            this.removeButton.render(context, mouseX, mouseY, tickDelta);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (!isCurrentAccount(this.account) &&
                    this.switchButton.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
            if (this.removeButton.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public Text getNarration() {
            String currentStatus = isCurrentAccount(this.account) ? " (Current Account)" : "";
            return Text.literal("Account: " + this.account.getUsername() + currentStatus);
        }
    }

    /**
     * Data container for authentication results from Microsoft OAuth flow.
     * Holds all necessary tokens and session information for account management.
     */
    private static class LoginResult {
        final Session session;
        final String accessToken;
        final String refreshToken;
        final String minecraftToken;

        /**
         * Creates a new LoginResult with the provided authentication data.
         *
         * @param session The authenticated Minecraft session
         * @param accessToken The Microsoft access token
         * @param refreshToken The Microsoft refresh token for token renewal
         * @param minecraftToken The Minecraft-specific access token
         */
        LoginResult(Session session, String accessToken, String refreshToken, String minecraftToken) {
            this.session = session;
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.minecraftToken = minecraftToken;
        }
    }
}