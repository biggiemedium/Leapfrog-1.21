package dev.px.leapfrog.UI.Game;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.Manager.Client.AccountManager;
import dev.px.leapfrog.Util.Account.Account;
import dev.px.leapfrog.Util.Account.MicrosoftAuth;
import dev.px.leapfrog.Util.File.Impl.AccountConfig;
import dev.px.leapfrog.mixin.Accessor.IMixinMinecraftClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.session.Session;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.net.URI;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

/**
 * Account management screen with Microsoft OAuth integration
 */
public class AccountLogin extends Screen {

    private static final int PANEL_WIDTH = 400;
    private static final int PANEL_HEIGHT = 460;
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int SMALL_BUTTON_WIDTH = 95;
    private static final int BUTTON_SPACING = 10;

    private static final int BACKGROUND_COLOR = 0xC0101010;
    private static final int PANEL_COLOR = 0xFF2D2D30;
    private static final int BORDER_COLOR = 0xFF404040;
    private static final int SUCCESS_COLOR = 0xFF107C10;
    private static final int ERROR_COLOR = 0xFFD13438;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int SECONDARY_TEXT_COLOR = 0xFFB3B3B3;

    private AccountListWidget accountList;
    private ButtonWidget addAccountButton;
    private ButtonWidget logoutButton;
    private ButtonWidget backButton;
    private ButtonWidget refreshButton;

    private String statusMessage = "";
    private int statusColor = TEXT_COLOR;
    private boolean isLoggingIn = false;
    private CompletableFuture<Void> currentLoginTask;
    private ExecutorService executor;

    public AccountLogin() {
        super(Text.literal("Account Manager"));
        this.executor = Executors.newSingleThreadExecutor();
    }

    @Override
    protected void init() {
        super.init();

        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - PANEL_HEIGHT) / 2;
        int centerX = this.width / 2;

        int listTop = panelY + 70;
        int listBottom = panelY + PANEL_HEIGHT - 100;
        int listHeight = listBottom - listTop;

        /**
         * Create the account list with proper positioning
         */
        this.accountList = new AccountListWidget(
                this.client,
                PANEL_WIDTH,
                listHeight,
                listTop,
                36
        );

        this.accountList.setPosition(panelX, listTop);
        this.addSelectableChild(this.accountList);

        this.addAccountButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Add Microsoft Account"),
                button -> this.loginWithMicrosoft()
        ).dimensions(centerX - BUTTON_WIDTH / 2, panelY + PANEL_HEIGHT - 85, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        int totalSmallButtonsWidth = SMALL_BUTTON_WIDTH * 2 + BUTTON_SPACING;
        int smallButtonsStartX = centerX - totalSmallButtonsWidth / 2;

        this.logoutButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Logout"),
                button -> this.logoutCurrentAccount()
        ).dimensions(smallButtonsStartX, panelY + PANEL_HEIGHT - 60, SMALL_BUTTON_WIDTH, BUTTON_HEIGHT).build());

        this.refreshButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Refresh"),
                button -> this.refreshAccountList()
        ).dimensions(smallButtonsStartX + SMALL_BUTTON_WIDTH + BUTTON_SPACING, panelY + PANEL_HEIGHT - 60, SMALL_BUTTON_WIDTH, BUTTON_HEIGHT).build());

        this.backButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Back"),
                button -> this.close()
        ).dimensions(centerX - BUTTON_WIDTH / 2, panelY + PANEL_HEIGHT - 35, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        refreshAccountList();
        updateButtonStates();
    }

    private void refreshAccountList() {
        this.accountList.clearAllEntries();

        if (Leapfrog.ACCOUNT != null && !Leapfrog.ACCOUNT.isEmpty()) {
            for (Account account : Leapfrog.ACCOUNT.getAllAccounts()) {
                this.accountList.addAccountEntry(new AccountEntry(account));
            }
        }
    }

    private String getCurrentUsername() {
        if (this.client != null && this.client.getSession() != null) {
            String username = this.client.getSession().getUsername();
            return username.equals("Player") ? "Not logged in" : username;
        }
        return "Not logged in";
    }

    private void updateButtonStates() {
        boolean hasCurrentSession = this.client != null &&
                this.client.getSession() != null &&
                !this.client.getSession().getUsername().equals("Player");

        this.addAccountButton.active = !isLoggingIn;
        this.logoutButton.active = hasCurrentSession && !isLoggingIn;
        this.refreshButton.active = !isLoggingIn;
    }

    private void loginWithMicrosoft() {
        if (isLoggingIn) return;

        isLoggingIn = true;
        setStatusMessage("Starting Microsoft login...", TEXT_COLOR);
        updateButtonStates();

        String state = UUID.randomUUID().toString();
        URI authUrl = MicrosoftAuth.getMSAuthLink(state);

        if (authUrl != null) {
            setStatusMessage("Opening browser, please complete login", TEXT_COLOR);
            Util.getOperatingSystem().open(authUrl);
            this.currentLoginTask = this.performMicrosoftLogin(state);
        } else {
            setStatusMessage("Failed to generate login URL", ERROR_COLOR);
            isLoggingIn = false;
            updateButtonStates();
        }
    }

    private CompletableFuture<Void> performMicrosoftLogin(String state) {
        return CompletableFuture.supplyAsync(() -> {
                    try {
                        setStatusMessage("Waiting for authorization...", TEXT_COLOR);
                        String authCode = MicrosoftAuth.acquireMSAuthCode(state, this.executor).get();

                        setStatusMessage("Processing tokens...", TEXT_COLOR);
                        java.util.Map<String, String> tokens = MicrosoftAuth.acquireMSAccessTokens(authCode, this.executor).get();

                        setStatusMessage("Connecting to Xbox Live...", TEXT_COLOR);
                        String accessToken = tokens.get("access_token");
                        String refreshToken = tokens.get("refresh_token");
                        String xboxToken = MicrosoftAuth.acquireXboxAccessToken(accessToken, this.executor).get();

                        setStatusMessage("Getting Xbox authentication...", TEXT_COLOR);
                        java.util.Map<String, String> xstsData = MicrosoftAuth.acquireXboxXstsToken(xboxToken, this.executor).get();

                        setStatusMessage("Connecting to Minecraft...", TEXT_COLOR);
                        String xstsToken = xstsData.get("Token");
                        String userHash = xstsData.get("uhs");
                        String mcToken = MicrosoftAuth.acquireMCAccessToken(xstsToken, userHash, this.executor).get();

                        setStatusMessage("Getting profile...", TEXT_COLOR);
                        Session session = MicrosoftAuth.login(mcToken, this.executor).get();

                        return new LoginResult(session, accessToken, refreshToken, mcToken);
                    } catch (Exception e) {
                        throw new RuntimeException("Authentication failed: " + e.getMessage(), e);
                    }
                })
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

                            /**
                             * Save the account data encrypted to disk immediately after successful login
                             */
                            if (Leapfrog.CONFIG != null) {
                                AccountConfig accountConfig = Leapfrog.CONFIG.getConfig(AccountConfig.class);
                                if (accountConfig != null) {
                                    accountConfig.save();
                                    Leapfrog.LOGGER.info("Account data saved encrypted for: " + result.session.getUsername());
                                }
                            }

                            setStatusMessage("Successfully added: " + result.session.getUsername(), SUCCESS_COLOR);
                            Leapfrog.LOGGER.info("Account login successful: " + result.session.getUsername());

                            isLoggingIn = false;
                            refreshAccountList();
                            updateButtonStates();
                        })
                )
                .exceptionally(throwable -> {
                    Leapfrog.LOGGER.error("Microsoft authentication failed", throwable);

                    MinecraftClient.getInstance().execute(() -> {
                        String errorMsg = throwable.getCause() != null ?
                                throwable.getCause().getMessage() : throwable.getMessage();
                        setStatusMessage("Login failed: " + errorMsg, ERROR_COLOR);
                        isLoggingIn = false;
                        updateButtonStates();
                    });

                    return null;
                });
    }

    private void setStatusMessage(String message, int color) {
        this.statusMessage = message;
        this.statusColor = color;
    }

    /**
     * Fixed switchToAccount method that properly refreshes tokens and creates valid sessions
     */
    private void switchToAccount(Account account) {
        if (account == null) return;

        try {
            setStatusMessage("Switching to " + account.getUsername() + "...", TEXT_COLOR);

            /**
             * First try to refresh the Microsoft access token using the stored refresh token
             * This ensures we have a valid token for Minecraft authentication
             */
            CompletableFuture.supplyAsync(() -> {
                try {
                    /**
                     * Refresh the Microsoft access token using the stored refresh token
                     */
                    java.util.Map<String, String> refreshedTokens = MicrosoftAuth.refreshMSAccessTokens(
                            account.getRefreshToken(), this.executor).get();

                    String newAccessToken = refreshedTokens.get("access_token");
                    String newRefreshToken = refreshedTokens.get("refresh_token");

                    /**
                     * Update the account with the new tokens
                     */
                    account.setAccessToken(newAccessToken);
                    account.setRefreshToken(newRefreshToken);

                    /**
                     * Follow the complete authentication chain to get a valid Minecraft token
                     */
                    String xboxToken = MicrosoftAuth.acquireXboxAccessToken(newAccessToken, this.executor).get();
                    java.util.Map<String, String> xstsData = MicrosoftAuth.acquireXboxXstsToken(xboxToken, this.executor).get();
                    String xstsToken = xstsData.get("Token");
                    String userHash = xstsData.get("uhs");
                    String mcToken = MicrosoftAuth.acquireMCAccessToken(xstsToken, userHash, this.executor).get();

                    /**
                     * Get the fresh session with proper UUID and token
                     */
                    return MicrosoftAuth.login(mcToken, this.executor).get();

                } catch (Exception e) {
                    throw new RuntimeException("Token refresh failed: " + e.getMessage(), e);
                }
            }).thenAccept(session -> {
                /**
                 * Execute on the main thread to avoid threading issues
                 */
                MinecraftClient.getInstance().execute(() -> {
                    try {
                        /**
                         * Set the properly authenticated session
                         */
                        ((IMixinMinecraftClient) this.client).setSession(session);

                        if (Leapfrog.ACCOUNT != null) {
                            Leapfrog.ACCOUNT.setCurrentAccount(account);
                        }

                        /**
                         * Save the updated account with refreshed tokens
                         */
                        if (Leapfrog.CONFIG != null) {
                            AccountConfig accountConfig = Leapfrog.CONFIG.getConfig(AccountConfig.class);
                            if (accountConfig != null) {
                                accountConfig.save();
                            }
                        }

                        setStatusMessage("Successfully switched to: " + account.getUsername(), SUCCESS_COLOR);
                        updateButtonStates();
                        refreshAccountList();
                        Leapfrog.LOGGER.info("Account switched to: " + account.getUsername());

                    } catch (Exception e) {
                        setStatusMessage("Failed to set session: " + e.getMessage(), ERROR_COLOR);
                        Leapfrog.LOGGER.error("Session setting failed", e);
                    }
                });
            }).exceptionally(throwable -> {
                /**
                 * Handle token refresh failures on the main thread
                 */
                MinecraftClient.getInstance().execute(() -> {
                    String errorMsg = throwable.getCause() != null ?
                            throwable.getCause().getMessage() : throwable.getMessage();
                    setStatusMessage("Account switch failed: " + errorMsg, ERROR_COLOR);
                    Leapfrog.LOGGER.error("Account switch failed for " + account.getUsername(), throwable);
                });
                return null;
            });

        } catch (Exception e) {
            setStatusMessage("Failed to switch accounts: " + e.getMessage(), ERROR_COLOR);
            Leapfrog.LOGGER.error("Account switch failed", e);
        }
    }

    private void removeAccount(Account account) {
        if (account == null || Leapfrog.ACCOUNT == null) return;

        boolean wasCurrentAccount = isCurrentAccount(account);

        if (Leapfrog.ACCOUNT.removeAccount(account.getUsername())) {
            if (wasCurrentAccount) {
                logoutCurrentAccount();
            }
            setStatusMessage("Removed: " + account.getUsername(), SUCCESS_COLOR);
            refreshAccountList();
            updateButtonStates();
        } else {
            setStatusMessage("Failed to remove: " + account.getUsername(), ERROR_COLOR);
        }
    }

    private boolean isCurrentAccount(Account account) {
        if (this.client == null || this.client.getSession() == null || account == null) {
            return false;
        }
        return this.client.getSession().getUsername().equals(account.getUsername());
    }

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

            setStatusMessage("Logged out from: " + username, SUCCESS_COLOR);
            updateButtonStates();
            refreshAccountList();
            Leapfrog.LOGGER.info("Logged out from: " + username);
        }
    }

    private void initializeAccountManagerIfNeeded() {
        if (Leapfrog.ACCOUNT == null) {
            Leapfrog.ACCOUNT = new AccountManager();
            Leapfrog.LOGGER.info("AccountManager initialized");
        }
    }

    private void registerAccountIfManagerExists(Account account) {
        if (Leapfrog.ACCOUNT != null) {
            try {
                if (!Leapfrog.ACCOUNT.hasAccount(account.getUsername())) {
                    Leapfrog.ACCOUNT.register(account);
                }
                Leapfrog.ACCOUNT.setCurrentAccount(account);
            } catch (Exception e) {
                Leapfrog.LOGGER.warn("Account registration failed: " + e.getMessage());
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - PANEL_HEIGHT) / 2;

        context.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, PANEL_COLOR);
        context.drawBorder(panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, BORDER_COLOR);

        int centerX = panelX + PANEL_WIDTH / 2;

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                centerX,
                panelY + 15,
                TEXT_COLOR
        );

        context.fill(panelX + 20, panelY + 30, panelX + PANEL_WIDTH - 20, panelY + 31, BORDER_COLOR);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Current Account:"),
                centerX,
                panelY + 42,
                SECONDARY_TEXT_COLOR
        );

        String currentUser = getCurrentUsername();
        boolean isLoggedIn = !currentUser.equals("Not logged in");
        int currentAccountColor = isLoggedIn ? SUCCESS_COLOR : SECONDARY_TEXT_COLOR;

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(currentUser),
                centerX,
                panelY + 54,
                currentAccountColor
        );

        this.accountList.render(context, mouseX, mouseY, delta);

        for(Drawable drawable : this.drawables) {
            drawable.render(context, mouseX, mouseY, delta);
        }

        if (!statusMessage.isEmpty()) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.literal(statusMessage),
                    this.width / 2,
                    panelY + PANEL_HEIGHT + 15,
                    this.statusColor
            );
        }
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
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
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
     * Custom account list widget that properly centers content within the panel
     */
    private class AccountListWidget extends AlwaysSelectedEntryListWidget<AccountEntry> {

        private static final int ITEM_HEIGHT = 36;

        public AccountListWidget(MinecraftClient client, int width, int height, int top, int itemHeight) {
            super(client, width, height, top, itemHeight);
            this.centerListVertically = false;
        }

        @Override
        public int getRowWidth() {
            return PANEL_WIDTH - 40;
        }

        @Override
        public int getRowLeft() {
            return this.getX() + 20;
        }

        @Override
        protected int getScrollbarX() {
            return this.getX() + this.width - 16;
        }

        @Override
        protected void drawMenuListBackground(DrawContext context) {
            context.fill(this.getX() + 10, this.getY(), this.getX() + this.width - 10, this.getBottom(), 0x20000000);
        }

        @Override
        protected void enableScissor(DrawContext context) {
            context.enableScissor(this.getX() + 10, this.getY(), this.getX() + this.width - 10, this.getBottom());
        }

        public void clearAllEntries() {
            this.children().clear();
            this.setSelected(null);
        }

        public int addAccountEntry(AccountEntry entry) {
            return this.addEntry(entry);
        }
    }

    /**
     * Individual account entry with proper button positioning and spacing
     */
    private class AccountEntry extends AlwaysSelectedEntryListWidget.Entry<AccountEntry> {

        private final Account account;
        private final ButtonWidget switchButton;
        private final ButtonWidget removeButton;

        public AccountEntry(Account account) {
            this.account = account;

            this.switchButton = ButtonWidget.builder(
                    Text.literal("Switch"),
                    button -> switchToAccount(this.account)
            ).dimensions(0, 0, 50, 16).build();

            this.removeButton = ButtonWidget.builder(
                    Text.literal("Remove"),
                    button -> removeAccount(this.account)
            ).dimensions(0, 0, 50, 16).build();
        }

        @Override
        public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
                           int mouseX, int mouseY, boolean hovered, float tickDelta) {

            boolean isCurrent = isCurrentAccount(this.account);

            int backgroundColor = isCurrent ? 0x40107C10 : (hovered ? 0x40FFFFFF : 0x20000000);
            context.fill(x + 2, y + 2, x + entryWidth - 2, y + entryHeight - 2, backgroundColor);

            if (isCurrent) {
                context.drawBorder(x + 2, y + 2, entryWidth - 4, entryHeight - 4, SUCCESS_COLOR);
            }

            context.drawTextWithShadow(
                    AccountLogin.this.textRenderer,
                    Text.literal(this.account.getUsername()),
                    x + 8,
                    y + 8,
                    isCurrent ? SUCCESS_COLOR : TEXT_COLOR
            );

            String statusText = isCurrent ? "(Current)" : "Microsoft Account";
            context.drawTextWithShadow(
                    AccountLogin.this.textRenderer,
                    Text.literal(statusText),
                    x + 8,
                    y + 20,
                    SECONDARY_TEXT_COLOR
            );

            int buttonY = y + 10;
            int removeButtonX = x + entryWidth - 55;
            int switchButtonX = removeButtonX - 55;

            this.removeButton.setX(removeButtonX);
            this.removeButton.setY(buttonY);
            this.removeButton.render(context, mouseX, mouseY, tickDelta);

            if (!isCurrent) {
                this.switchButton.setX(switchButtonX);
                this.switchButton.setY(buttonY);
                this.switchButton.render(context, mouseX, mouseY, tickDelta);
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (!isCurrentAccount(this.account) &&
                    this.switchButton.isMouseOver(mouseX, mouseY) &&
                    this.switchButton.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }

            if (this.removeButton.isMouseOver(mouseX, mouseY) &&
                    this.removeButton.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }

            return false;
        }

        @Override
        public Text getNarration() {
            String status = isCurrentAccount(this.account) ? " (Currently Active)" : "";
            return Text.literal("Microsoft Account: " + this.account.getUsername() + status);
        }
    }

    private static class LoginResult {
        final Session session;
        final String accessToken;
        final String refreshToken;
        final String minecraftToken;

        LoginResult(Session session, String accessToken, String refreshToken, String minecraftToken) {
            this.session = session;
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.minecraftToken = minecraftToken;
        }
    }
}