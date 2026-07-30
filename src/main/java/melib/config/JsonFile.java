package melib.config;

import com.b100.utils.FileUtils;
import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import melib.Melib;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.function.Supplier;

/**
 * A single JSON file holding one value, written with defaults the first time it is read.
 *
 * <pre>{@code
 * public static final JsonFile<Config> CONFIG =
 *     new JsonFile<>(new File(dir, "config.json"), gson, Config.class, Config::new);
 * }</pre>
 */
public class JsonFile<T> {

	private final File file;
	private final Gson gson;
	private final Type type;
	private final Supplier<T> defaults;

	private T value;

	public JsonFile(File file, Gson gson, Type type, Supplier<T> defaults) {
		this.file = file;
		this.gson = gson;
		this.type = type;
		this.defaults = defaults;
		this.value = defaults.get();
	}

	public T get() {
		return value;
	}

	public void set(T value) {
		this.value = value;
	}

	public void save() {
		File target = FileUtils.createNewFile(file);
		try (FileWriter writer = new FileWriter(target)) {
			gson.toJson(value, type, writer);
		} catch (IOException e) {
			Melib.LOGGER.error("{} failed to save!", file.getName(), e);
		}
	}

	/** Reloads from disk, writing the defaults out if the file is missing. */
	public void reload() {
		if (!file.exists()) {
			save();
			return;
		}
		try (JsonReader reader = new JsonReader(new FileReader(file))) {
			T loaded = gson.fromJson(reader, type);
			//a blank or "null" file must not wipe the in-memory value
			value = loaded != null ? loaded : defaults.get();
		} catch (IOException e) {
			Melib.LOGGER.error("Could not read {}, using defaults!", file.getName(), e);
		}
	}
}
