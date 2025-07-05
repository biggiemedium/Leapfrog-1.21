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
import java.util.concurrent.atomic.AtomicReference;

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

    // Use AtomicReference for thread-safe data
    private final AtomicReference<String> currentDetails = new AtomicReference<>("Main Menu");
    private final AtomicReference<String> currentState = new AtomicReference<>("Idle...");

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
        presence.details = currentDetails.get();
        presence.state = currentState.get();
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
            // First, update our data on the game thread
            Leapfrog.THREAD.task().onGameThread().execute(() -> { // We have to make sure were running off the game thread or presence wont update
                // Fetch details on game thread
                currentDetails.set(fetchDetails());

                long currentTime = System.currentTimeMillis();
                if (currentTime - lastStateUpdate >= stateUpdateInterval) {
                    currentState.set(fetchState());
                    lastStateUpdate = currentTime;
                }
            });

            // Then update the RPC with our safely obtained data
            rpc.Discord_RunCallbacks();
            presence.details = currentDetails.get();
            presence.state = currentState.get();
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
    private String fetchState() {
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
    public String[] states() {
        return new String[] {
                "LeapFrog on top!",
                "New bypasses!",
                "Sponsored by Kermit!",
                "Frog gang rise up",
                "Ribbit.exe is running",
                "No new bypasses since 2019!",
                "Its a \"Utility\" mod",
                "Suck at the game? Install Leapfrog!",
                "Biggest skid of 2025!",
                "Tadpole in godmode",
                "Made with ChatGPT",
                "Bug? Feature.",
                "Your move, Grim",
                "Undetectable. Probably",
                "Optimized for amphibious environments",
        };
    }

    /**
     * Determines the details message to display in Discord
     * @return The current details message
     */
    private String fetchDetails() {
        if (mc.player == null)
            return "Main Menu";

        if (mc.isInSingleplayer()) {
            return mc.player.getName().getString() + " | " + "Singleplayer";
        }

        if (!mc.isInSingleplayer() && mc.getServer() != null && mc.getServer().getServerIp() != null) {
            return mc.player.getName().getString() + " | " + "Multiplayer";
        }

        return currentDetails.get();
    }
}