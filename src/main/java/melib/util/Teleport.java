package melib.util;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.DyeColor;
import net.minecraft.core.world.Dimension;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.player.PlayerServer;
import org.jetbrains.annotations.NotNull;

public class Teleport {

	/** Teleports within the player's current dimension. Works in singleplayer and on a server. */
	public static void teleport(double x, double y, double z, @NotNull Player player){
		player.world.playSoundAtEntity(null, player, "mob.ghast.fireball", 1f, 2f);
		//singleplayer moves the local player directly; a dedicated server has to send a teleport packet
		if (player instanceof PlayerServer){
			((PlayerServer) player).playerNetServerHandler.teleport(x, y + 0.2, z);
		} else {
			player.setPos(x, y + player.bbHeight + 0.2, z);
		}
		player.world.playSoundAtEntity(null, player, "mob.ghast.fireball", 1f, 2f);
	}

	/** Teleports across dimensions, sending the player through first if needed. */
	public static void teleport(double x, double y, double z, @NotNull Player player, @NotNull Dimension dimension){
		if (player.dimension != dimension.id && player instanceof PlayerServer) {
			MinecraftServer.getInstance().playerList.sendPlayerToOtherDimension((PlayerServer) player, dimension.id, DyeColor.WHITE, false);
		}
		teleport(x, y, z, player);
	}
}
