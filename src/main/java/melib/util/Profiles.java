package melib.util;

import com.b100.json.JsonParser;
import com.b100.json.element.JsonObject;
import com.b100.utils.StringUtils;
import melib.Melib;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.collection.Pair;
import net.minecraft.core.util.helper.UUIDHelper;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Username and UUID lookups, backed by the online player list and the Mojang API. */
public class Profiles {

	private static final String url = "https://sessionserver.mojang.com/session/minecraft/profile/";
	private static final JsonParser jsonParser = new JsonParser();
	private static final Map<UUID, String> UUIDtoNameMap = new HashMap<>();

	/**
	 * Resolves a username to a (uuid, display name) pair, preferring the online player.
	 *
	 * @throws NullPointerException if no such player exists
	 */
	public static Pair<UUID, String> getProfileFromUsername(String username) throws NullPointerException {
		UUID uuid;
		String usernameOrDisplayName;

		Player target = MinecraftServer.getInstance().playerList.getPlayerEntity(username);

		if(target != null){
			uuid = target.uuid;
			usernameOrDisplayName = target.getDisplayName();
		} else {
			uuid = UUIDHelper.getUUIDFromName(username);
			if(uuid == null){
				throw new NullPointerException();
			}
			usernameOrDisplayName = username;
		}
		return Pair.of(uuid, usernameOrDisplayName);
	}

	/** Blocking Mojang API lookup, cached. Call it off the server thread. */
	public static @Nullable String getNameFromUUID(UUID uuid){
		if(uuid == null) return null;
		if(UUIDtoNameMap.containsKey(uuid)){
			return UUIDtoNameMap.get(uuid);
		}

		String string;
		try{
			string = StringUtils.getWebsiteContentAsString(url + uuid);
		}catch (Exception e) {
			Melib.LOGGER.error("Can't connect to Mojang API.", e);
			return null;
		}
		if(string.isEmpty()) {
			Melib.LOGGER.warn("UUID [{}] doesn't exist!", uuid);
			return null;
		}
		String username;
		try {
			JsonObject contentParsed = jsonParser.parse(string);
			username = contentParsed.getString("name");
		}catch (Exception e) {
			Melib.LOGGER.error("Could not parse the Mojang API response for UUID [{}]", uuid, e);
			return null;
		}

		UUIDtoNameMap.put(uuid, username);
		return username;
	}
}
