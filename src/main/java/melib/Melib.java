package melib;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import turniplabs.halplibe.HalpLibe;

/**
 * Shared plumbing for the Better with Utilities Suite family of mods: command feedback, config storage,
 * command registration, and server lifecycle hooks.
 */
public class Melib implements ModInitializer {

	public static final String MOD_ID = HalpLibe.registerMod("melib", true);
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final boolean isServer = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;

	@Override
	public void onInitialize() {
		LOGGER.info("Melib initialized!");
	}
}
