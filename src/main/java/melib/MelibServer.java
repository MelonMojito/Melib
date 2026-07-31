package melib;

import java.util.ArrayList;
import java.util.List;

/**
 * Server lifecycle hooks. Melib owns the single MinecraftServer mixin so each mod does not
 * need its own copy.
 *
 * <p>A callback that throws is logged and unregistered rather than being left to take the
 * server down or spam the log every tick.
 */
public class MelibServer {

	private static final List<Runnable> startedCallbacks = new ArrayList<>();
	private static final List<Runnable> tickCallbacks = new ArrayList<>();
	private static final List<Runnable> stoppingCallbacks = new ArrayList<>();

	private static boolean hasStarted = false;

	/** Runs once after the server has finished starting, or immediately if it already has. */
	public static void onStarted(Runnable callback) {
		startedCallbacks.add(callback);
		if (hasStarted) {
			runOnce(callback, "server start");
		}
	}

	/** Runs every server tick. */
	public static void onTick(Runnable callback) {
		tickCallbacks.add(callback);
	}

	/** Runs as the server shuts down, for flushing and closing resources. */
	public static void onStopping(Runnable callback) {
		stoppingCallbacks.add(callback);
	}

	public static void fireStopping() {
		hasStarted = false;
		for (Runnable callback : new ArrayList<>(stoppingCallbacks)) {
			runOnce(callback, "server stop");
		}
	}

	public static void fireStarted() {
		hasStarted = true;
		for (Runnable callback : new ArrayList<>(startedCallbacks)) {
			runOnce(callback, "server start");
		}
	}

	public static void fireTick() {
		for (Runnable callback : new ArrayList<>(tickCallbacks)) {
			try {
				callback.run();
			} catch (Exception e) {
				tickCallbacks.remove(callback);
				Melib.LOGGER.error("A tick callback threw and has been unregistered", e);
			}
		}
	}

	private static void runOnce(Runnable callback, String phase) {
		try {
			callback.run();
		} catch (Exception e) {
			Melib.LOGGER.error("A {} callback threw", phase, e);
		}
	}
}
