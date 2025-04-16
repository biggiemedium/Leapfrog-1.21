package dev.px.leapfrog;

import com.google.common.eventbus.EventBus;
import dev.px.leapfrog.Manager.Client.*;
import dev.px.leapfrog.Manager.Game.*;
import dev.px.leapfrog.Manager.Game.Entity.CrystalManager;
import dev.px.leapfrog.Manager.Game.Entity.TargetManager;
import dev.px.leapfrog.Manager.Thread.*;
import dev.px.leapfrog.Manager.Visuals.*;
import dev.px.leapfrog.Util.Release.Release;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.fabricmc.api.ClientModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class Leapfrog implements ClientModInitializer {

	public static final String MOD_ID = "leapfrog";
	public static final String NAME = "LeapFrog";
	public static final String VERSION = "1.0";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static EventBus EVENT_BUS = new EventBus();
	public static Leapfrog LEAPFROG = new Leapfrog();
	public static Release RELEASE = Release.DEVELOPMENT;

	public static ThreadManager THREAD;
	public static ModuleManager MODULE;
	public static ColorManager COLOR;
	public static EventManager EVENT;
	public static SocialManager SOCIAL;
	public static DiscordManager DISCORD;
	public static TargetManager TARGET;
	public static CapeManager CAPE;
	public static CommandManager COMMAND;
	public static FontManager FONT;
	public static ElementManager ELEMENT;
	public static PositionManager POSITION;
	public static HoleManager HOLE;
	public static NanoVGManager NANOVG; /// @see dev.px.leapfrog.mixin.MixinMinecraftClient we call this on preinit
	public static NotificationManager NOTIFICATION;
	public static ConfigManager CONFIG;
	public static SpotifyManager SPOTIFY;
	public static InventoryManager INVENTORY;
	public static AntiCheatManager ANTICHEAT;
	public static RotationManager ROTATION;
	public static TickManager TICK;
	public static CrystalManager CRYSTAL;

	public void initClient() {
		LOGGER.info(MOD_ID + " initialized!");
		EVENT_BUS.register(this);

		THREAD = new ThreadManager();
		LOGGER.info("ThreadManager initialized successfully.");

		DISCORD = new DiscordManager();
		LOGGER.info("DiscordManager initialized successfully.");

		SPOTIFY = new SpotifyManager();

		FONT = new FontManager();

		MODULE = new ModuleManager();
		LOGGER.info("ModuleManager initialized successfully.");

		EVENT = new EventManager();
		LOGGER.info("EventManager initialized successfully.");

		COLOR = new ColorManager();
		LOGGER.info("ColorManager initialized successfully.");

		SOCIAL = new SocialManager();
		LOGGER.info("SocialManager initialized successfully.");

		TARGET = new TargetManager();
		LOGGER.info("TargetManager initialized successfully.");

		CAPE = new CapeManager();
		LOGGER.info("CapeManager initialized successfully.");

		COMMAND = new CommandManager();
		LOGGER.info("CommandManager initialized successfully.");

		//NANOVG = new NanoVGManager();

		ELEMENT = new ElementManager();

		HOLE = new HoleManager();

		POSITION = new PositionManager();

		NOTIFICATION = new NotificationManager();

		CONFIG = new ConfigManager();

		INVENTORY = new InventoryManager();

		ANTICHEAT = new AntiCheatManager();

		ROTATION = new RotationManager();

		TICK = new TickManager();

		CRYSTAL = new CrystalManager();

		RenderUtil.initShaders();
		LOGGER.info("Shaders initialized successfully.");

	}

	public static void onShutdownHook() {
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			if (NANOVG != null) {
				NANOVG.shutdown();
			}
			THREAD.shutdown();
		}));
	}

	// Should've used MCP...
	@Override
	public void onInitializeClient() {}

}