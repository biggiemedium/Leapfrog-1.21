package dev.px.leapfrog.Manager.Thread;

import dev.px.leapfrog.Leapfrog;
import dev.px.leapfrog.UI.CustomMainMenu;
import dev.px.leapfrog.Util.Discord.DiscordEventHandlers;
import dev.px.leapfrog.Util.Discord.DiscordRPC;
import dev.px.leapfrog.Util.Discord.DiscordRichPresence;
import dev.px.leapfrog.Util.Discord.DiscordUser;
import dev.px.leapfrog.Util.Global;
import net.minecraft.client.gui.screen.TitleScreen;

import java.util.Random;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class DiscordManager implements Global {

    private final DiscordEventHandlers handlers = new DiscordEventHandlers();
    private final DiscordRichPresence presence = new DiscordRichPresence();
    private final DiscordUser user;
    private final DiscordRPC rpc;

    private ScheduledFuture<?> updateTask;

    private final String applicationId = "830252222372773908";
    private final String steamId = "";

    private long lastStateUpdate = 0;
    private final long stateUpdateInterval = 5_000;

    /**
     * Creates and initializes the Discord RPC manager
     */
    public DiscordManager() {
        this.rpc = DiscordRPC.INSTANCE;
        this.user = new DiscordUser();
        start();
    }

    /**
     * Starts the Discord RPC integration and schedules periodic updates
     */
    public void start() {
        System.out.println("Starting RPC");

        handlers.ready = (user) -> System.out.println("Ready to start RPC!");
        rpc.Discord_Initialize(applicationId, handlers, true, steamId);

        presence.largeImageKey = "leapfrog512";
        presence.details = setDetails();
        presence.state = setState();
        rpc.Discord_UpdatePresence(presence);

        // Schedule periodic RPC updates using ThreadManager
        updateTask = Leapfrog.THREAD.scheduleAtFixedRate(
                this::updatePresence,
                0,
                2,
                TimeUnit.SECONDS
        );
    }

    /**
     * Updates the Discord Rich Presence information
     */
    private void updatePresence() {
        try {
            rpc.Discord_RunCallbacks();
            presence.details = setDetails();

            long currentTime = System.currentTimeMillis();
            if (currentTime - lastStateUpdate >= stateUpdateInterval) {
                presence.state = setState();
                lastStateUpdate = currentTime;
            }

            rpc.Discord_UpdatePresence(presence);
        } catch (Exception e) {
            Leapfrog.LOGGER.error("Error updating Discord presence", e);
        }
    }

    /**
     * Shuts down the Discord RPC integration
     */
    public void shutDown() {
        System.out.println("Shutting Down RPC");

        // Cancel the scheduled update task
        if (updateTask != null && !updateTask.isDone() && !updateTask.isCancelled()) {
            updateTask.cancel(false);
        }

        // Execute shutdown on a separate thread to avoid blocking
        Leapfrog.THREAD.task().execute(() -> {
            rpc.Discord_ClearPresence();
            rpc.Discord_Shutdown();
        });
    }

    /**
     * Determines the state message to display in Discord
     * @return The current state message
     */
    private String setState() {
        if (mc.currentScreen instanceof TitleScreen || mc.currentScreen instanceof CustomMainMenu) {
            return "Idle...";
        } else {
            Random r = new Random();
            int index = r.nextInt(states().length);
            return states()[index];
        }
    }

    /**
     * Array of possible status messages to display
     * @return Array of status messages
     */
    private String[] states() {
        return new String[] {
                "LeapFrog on top!",
                "New bypasses!",
                "Sponsored by Kermit!",
                "Always one leap ahead",
                "Frog gang rise up",
                "Ribbit.exe is running",
                "No new bypasses since 2019!",
                "Its a \"Utility\" mod",
                "Suck at the game? Install Leapfrog!",
                "Small step for man. Big LEAP for clients",
                "Biggest skid of 2025!"
        };
    }

    /**
     * Determines the details message to display in Discord
     * @return The current details message
     */
    private String setDetails() {
        if (mc.player == null)
            return "Main Menu";

        if (mc.isInSingleplayer()) {
            return mc.player.getName() + " | " + "Singleplayer";
        }

        if (mc.player != null && !mc.isInSingleplayer() && mc.getServer() != null
                && mc.getServer().getServerIp() != null) {
            return mc.player.getName() + " | " + "Multiplayer";
        }

        return presence.details;
    }
}
