package de.robinnathmann.minecraft.varo.methods;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

import de.robinnathmann.minecraft.varo.main.Main;
import github.scarsz.discordsrv.DiscordSRV;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;

public class Discord {

	public static void sendBroadcast(String msg) {
		msg = ChatColor.stripColor(msg);
		if (!Bukkit.getPluginManager().isPluginEnabled("DiscordSRV")) {
			Main.pl.getLogger().info("Discord (nicht installiert): " + msg);
		} else if (Srv.send(msg)) {
			Main.pl.getLogger().info("Discord: " + msg);
		} else {
			Main.pl.getLogger().warning("Discord: Nachricht nicht gesendet, kein Hauptkanal in DiscordSRV eingerichtet: " + msg);
		}
	}

	/** Eigene Klasse, damit sie ohne DiscordSRV gar nicht erst geladen wird. */
	private static class Srv {

		static boolean send(String msg) {
			TextChannel channel = DiscordSRV.getPlugin().getMainTextChannel();
			if (channel == null) {
				return false;
			}
			channel.sendMessage(msg).queue();
			return true;
		}

	}

}
