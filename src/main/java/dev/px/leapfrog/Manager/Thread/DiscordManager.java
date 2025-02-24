package dev.px.leapfrog.Manager.Thread;

import dev.px.leapfrog.UI.CustomMainMenu;
import dev.px.leapfrog.Util.Discord.DiscordEventHandlers;
import dev.px.leapfrog.Util.Discord.DiscordRPC;
import dev.px.leapfrog.Util.Discord.DiscordRichPresence;
import dev.px.leapfrog.Util.Discord.DiscordUser;
import dev.px.leapfrog.Util.Global;
import net.minecraft.client.gui.screen.TitleScreen;

import java.util.Random;

public class DiscordManager implements Global {

    private DiscordEventHandlers handlers = new DiscordEventHandlers();
    private DiscordRichPresence presence = new DiscordRichPresence();
    private DiscordUser user;
    private DiscordRPC rpc;
    public Thread thread;

    private String applicationId = "830252222372773908";
    private String steamId = "";

    private long lastStateUpdate = 0;
    private final long stateUpdateInterval = 5_000;


    public DiscordManager() {
        this.rpc = DiscordRPC.INSTANCE;
        this.user = new DiscordUser();
        start();
    }

    public void start() {
        System.out.println("Starting RPC");
        handlers.ready = (user) -> System.out.println("Ready to start RPC!");
        rpc.Discord_Initialize(applicationId, handlers, true, steamId);

        rpc.Discord_UpdatePresence(presence);
        presence.largeImageKey = "leapfrog512";
        this.thread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                rpc.Discord_RunCallbacks();
                presence.details = setDetails();

                long currentTime = System.currentTimeMillis();
                if (currentTime - lastStateUpdate >= stateUpdateInterval) {
                    presence.state = setState();
                    lastStateUpdate = currentTime;
                }

                rpc.Discord_UpdatePresence(presence);
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {
                }
            }
        }, "LeapFrog-RPC-Handler");
        thread.start();
    }

    public void shutDown() {
        System.out.println("Shutting Down RPC");
        if(!this.thread.isInterrupted() || thread.isAlive()) {
            this.thread.interrupt();
            this.rpc.Discord_Shutdown();
            this.rpc.Discord_ClearPresence();
            return;
        }
    }

    private String setState() {
        String s = "";

        if(mc.currentScreen instanceof TitleScreen || mc.currentScreen instanceof CustomMainMenu) {
            s = "Idle...";
        } else {
            //s = "LeapFrog on top!";
            Random r = new Random();
            int index = r.nextInt(states().length);
            s = states()[index];
        }

        return s;
    }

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

    private String setDetails() {
        String detail = presence.details;

        if(mc.player == null)
            return "Main Menu";

        if(mc.isInSingleplayer()) {
            return mc.player.getName() + " | " + "Singleplayer";
        }

        if(mc.player != null && !mc.isInSingleplayer() && mc.getServer() != null && mc.getServer().getServerIp() != null) {
            return mc.player.getName() + " | " + "Multiplayer";
        }

        return detail;
    }

}
