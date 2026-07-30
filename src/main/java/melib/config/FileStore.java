package melib.config;

import com.b100.utils.FileUtils;
import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import melib.Melib;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A directory of JSON files, one per entry, cached in memory.
 * Used for user files and for named entries like roles.
 *
 * <pre>{@code
 * public static final FileStore<UUID, User> USERS =
 *     FileStore.byUuid(new File(dir, "users"), gson, User.class, User::new, user -> user.uuid);
 * }</pre>
 */
public class FileStore<K, T> {

	private final File dir;
	private final Gson gson;
	private final Class<T> type;
	private final Function<K, String> keyToName;
	private final Function<K, T> factory;
	private final Function<T, K> keyOf;

	private final Map<K, T> cache = new HashMap<>();

	/** Runs with the file's base name before each file is parsed, for adapters that need it. */
	private Consumer<String> beforeLoad;
	/** Runs after any change that hits disk, for cache invalidation or display refreshes. */
	private Runnable afterChange;

	public FileStore(File dir, Gson gson, Class<T> type, Function<K, String> keyToName, Function<K, T> factory, Function<T, K> keyOf) {
		this.dir = dir;
		this.gson = gson;
		this.type = type;
		this.keyToName = keyToName;
		this.factory = factory;
		this.keyOf = keyOf;
	}

	public static <T> FileStore<UUID, T> byUuid(File dir, Gson gson, Class<T> type, Function<UUID, T> factory, Function<T, UUID> keyOf) {
		return new FileStore<>(dir, gson, type, UUID::toString, factory, keyOf);
	}

	public static <T> FileStore<String, T> byName(File dir, Gson gson, Class<T> type, Function<String, T> factory, Function<T, String> keyOf) {
		return new FileStore<>(dir, gson, type, Function.identity(), factory, keyOf);
	}

	public FileStore<K, T> beforeLoad(Consumer<String> beforeLoad) {
		this.beforeLoad = beforeLoad;
		return this;
	}

	public FileStore<K, T> afterChange(Runnable afterChange) {
		this.afterChange = afterChange;
		return this;
	}

	public T get(K key) {
		return cache.get(key);
	}

	public T getOrCreate(K key) {
		if (!cache.containsKey(key)) {
			create(key);
		}
		return get(key);
	}

	public T create(K key) {
		T entry = factory.apply(key);
		cache.put(key, entry);
		save(key);
		return entry;
	}

	public boolean contains(K key) {
		return cache.containsKey(key);
	}

	public Map<K, T> map() {
		return cache;
	}

	public Collection<T> values() {
		return cache.values();
	}

	public boolean isEmpty() {
		return cache.isEmpty();
	}

	public int size() {
		return cache.size();
	}

	public void save(K key) {
		File file = FileUtils.createNewFile(fileFor(key));
		try (FileWriter writer = new FileWriter(file)) {
			gson.toJson(getOrCreate(key), type, writer);
		} catch (IOException e) {
			Melib.LOGGER.error("{} failed to save!", file.getName(), e);
			return;
		}
		changed();
	}

	public void saveAll() {
		for (K key : cache.keySet()) {
			save(key);
		}
	}

	public void delete(K key) {
		cache.remove(key);
		File file = fileFor(key);
		if (file.exists() && !file.delete()) {
			Melib.LOGGER.error("(IO ERROR) Could not delete {}", file.getName());
		}
		changed();
	}

	public void reload() {
		cache.clear();
		dir.mkdirs();
		File[] files = dir.listFiles();
		if (files == null) {
			Melib.LOGGER.error("{} does not exist!", dir);
			return;
		}
		for (File child : files) {
			if (!child.getName().endsWith(".json")) continue;
			if (beforeLoad != null) {
				beforeLoad.accept(child.getName().replace(".json", ""));
			}
			try (JsonReader reader = new JsonReader(new FileReader(child))) {
				T entry = gson.fromJson(reader, type);
				if (entry != null) {
					cache.put(keyOf.apply(entry), entry);
				}
			} catch (FileNotFoundException e) {
				Melib.LOGGER.error("Could not find file {} while reloading!", child);
			} catch (IOException e) {
				Melib.LOGGER.error("Could not read file {} while reloading!", child, e);
			}
		}
		changed();
	}

	private File fileFor(K key) {
		return new File(dir, keyToName.apply(key) + ".json");
	}

	private void changed() {
		if (afterChange != null) {
			afterChange.run();
		}
	}
}
