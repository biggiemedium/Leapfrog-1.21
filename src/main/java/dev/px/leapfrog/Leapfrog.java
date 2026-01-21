package dev.px.leapfrog;

import com.google.common.eventbus.EventBus;
import dev.px.leapfrog.Manager.Client.*;
import dev.px.leapfrog.Manager.Game.*;
import dev.px.leapfrog.Manager.Game.Entity.CrystalManager;
import dev.px.leapfrog.Manager.Game.Entity.TargetManager;
import dev.px.leapfrog.Manager.Notification.NotificationManager;
import dev.px.leapfrog.Manager.Thread.*;
import dev.px.leapfrog.Manager.Visuals.*;
import dev.px.leapfrog.Util.Release.Release;
import dev.px.leapfrog.Util.Release.ReleaseHandler;
import dev.px.leapfrog.Util.Render.Notification.NotificationUtil;
import dev.px.leapfrog.Util.Render.RenderUtil;
import net.fabricmc.api.ClientModInitializer;

import net.minecraft.client.RunArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TODO:
 *
 * Fix Element class -> rework our elements to work with our new implementation
 * Text Element Rework -> Add FontUtil and NanoVG Font options. Set default to NanoVG
 * Fix NanoVG Text scaling -> FontRenderer uses sizePx / 2f while NanoVG directly uses the size -> THIS IS A BIG TASK YOU WILL HAVE TO REWRITE YOUR GUI CODE
 */
public class Leapfrog implements ClientModInitializer {

	public static final String MOD_ID = "leapfrog";
	public static final String NAME = "LeapFrog";
	public static final String VERSION = "1.0";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static EventBus EVENT_BUS = new EventBus();
	public static Leapfrog LEAPFROG = new Leapfrog();
	public static ReleaseHandler RELEASE = ReleaseHandler.initialize(Release.DEVELOPMENT);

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
	/**
	 * @see dev.px.leapfrog.mixin.MixinMinecraftClient  we call this on preinit
	 * @see dev.px.leapfrog.mixin.Render.MixinGameRenderer
	 */
	public static NanoVGManager NANOVG;

	public static ConfigManager CONFIG;
	public static SpotifyManager SPOTIFY;
	public static InventoryManager INVENTORY;
	public static AntiCheatManager ANTICHEAT;
	public static RotationManager ROTATION;
	public static TPSManager TICK;
	public static CrystalManager CRYSTAL;
	public static InteractionManager INTERACTION;
	public static BlockRendererManager RENDERER;
	public static ShaderManager SHADER;
	public static SessionManager SESSION;
	public static KeybindingManager KEYBINDING;
	public static AccountManager ACCOUNT;
	public static SoundManager SOUND;
    public static StashManager STASH;
    public static NotificationManager NOTIFICATION;
    public static ArmorManager ARMOR;


	/**
	 * This registers a little bit later than the actual fabric injection point
	 * Anything that depends on fabric shouldn't be in here
	 *
	 * @see dev.px.leapfrog.mixin.MixinMinecraftClient#start(RunArgs, CallbackInfo)  
	 */
	public void initClient() {
		LOGGER.info(MOD_ID + " initialized!");
		EVENT_BUS.register(this);

		THREAD = new ThreadManager();
		LOGGER.info("ThreadManager initialized successfully.");

		DISCORD = new DiscordManager();
		LOGGER.info("DiscordManager initialized successfully.");

		SPOTIFY = new SpotifyManager();
		LOGGER.info("SpotifyManager initialized successfully.");

		FONT = new FontManager(); // moved to mixins with NVG manager
		LOGGER.info("FontManager initialized successfully.");

		ACCOUNT = new AccountManager();
		LOGGER.info("AccountManager initialized successfully.");

		MODULE = new ModuleManager();
		LOGGER.info("ModuleManager initialized successfully.");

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

        STASH = new StashManager();
        LOGGER.info("StashManager initialized successfully.");

		//NANOVG = new NanoVGManager(); We don't need this here

		ELEMENT = new ElementManager();
		LOGGER.info("ElementManager initialized successfully.");

		EVENT = new EventManager(); // comes after element & Color manager due to dropdownGUI
		LOGGER.info("EventManager initialized successfully.");

        NOTIFICATION = new NotificationManager();
        LOGGER.info("NotificationManager initialized successfully.");

		HOLE = new HoleManager();
		LOGGER.info("HoleManager initialized successfully.");

		POSITION = new PositionManager();
		LOGGER.info("PositionManager initialized successfully.");

		CONFIG = new ConfigManager();
		LOGGER.info("ConfigManager initialized successfully.");

		INVENTORY = new InventoryManager();
		LOGGER.info("InventoryManager initialized successfully.");

		ANTICHEAT = new AntiCheatManager();
		LOGGER.info("AntiCheatManager initialized successfully.");

		ROTATION = new RotationManager();
		LOGGER.info("RotationManager initialized successfully.");

		TICK = new TPSManager();
		LOGGER.info("TickManager initialized successfully.");

		CRYSTAL = new CrystalManager();
		LOGGER.info("CrystalManager initialized successfully.");

		INTERACTION = new InteractionManager();
		LOGGER.info("InteractionManager initialized successfully.");

		RENDERER = new BlockRendererManager();
		LOGGER.info("BlockRendererManager initialized successfully.");

		SHADER = new ShaderManager();
		LOGGER.info("ShaderManager initialized successfully.");

		SESSION = new SessionManager();
		LOGGER.info("SessionManager initialized successfully.");

        ARMOR = new ArmorManager(INVENTORY);
        LOGGER.info("ArmorManager initialized successfully.");

        NotificationUtil.initialize();
		RenderUtil.initShaders();
		LOGGER.info("Shaders initialized successfully.");
		onShutdownHook();
	}

	public static void onShutdownHook() {
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			if (NANOVG != null) {
				NANOVG.shutdown();
			}
			if (FONT != null) {
				FONT.shutdown();
			}
			DISCORD.shutDown();
			HOLE.shutdown();
			SESSION.shutdown();
			THREAD.shutdown(); // Thread must come after everything that depends on it
		}));
	}

	// Should've used MCP...
	@Override
	public void onInitializeClient() {
		// THESE ENTRY POINTS RELY ON FABRIC AND NEED TO GO IN AT THE FABRIC ENTRY POINT

		KEYBINDING = new KeybindingManager();
		LOGGER.info("KeybindingManager initialized successfully.");

		SOUND = new SoundManager();
		LOGGER.info("SoundManager initialized successfully.");
	}

}