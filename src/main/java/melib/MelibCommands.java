package melib;

import java.util.ArrayList;
import java.util.List;

/**
 * Command registration hook. Melib owns the Better with Utilities Suites' single CommandManager mixin so each mod does
 * not need its own copy; mods add a registrar, and it runs when the game registers commands.
 *
 * <p>Registering after commands have already been set up runs the registrar immediately,
 * so load order between Melib and its dependents cannot silently drop commands.
 */
public class MelibCommands {

	private static final List<Runnable> serverRegistrars = new ArrayList<>();
	private static final List<Runnable> clientRegistrars = new ArrayList<>();

	private static boolean serverFired = false;
	private static boolean clientFired = false;

	public static void onServerRegister(Runnable registrar) {
		serverRegistrars.add(registrar);
		if (serverFired) {
			run(registrar);
		}
	}

	public static void onClientRegister(Runnable registrar) {
		clientRegistrars.add(registrar);
		if (clientFired) {
			run(registrar);
		}
	}

	public static void fireServer() {
		serverFired = true;
		for (Runnable registrar : new ArrayList<>(serverRegistrars)) {
			run(registrar);
		}
	}

	public static void fireClient() {
		clientFired = true;
		for (Runnable registrar : new ArrayList<>(clientRegistrars)) {
			run(registrar);
		}
	}

	//one mod failing to register its commands must not stop the others
	private static void run(Runnable registrar) {
		try {
			registrar.run();
		} catch (Exception e) {
			Melib.LOGGER.error("A mod failed to register its commands", e);
		}
	}
}
