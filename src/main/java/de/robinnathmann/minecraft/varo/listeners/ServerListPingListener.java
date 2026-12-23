package de.robinnathmann.minecraft.varo.listeners;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;

import de.robinnathmann.minecraft.varo.main.Main;
import de.robinnathmann.minecraft.varo.methods.Server;

public class ServerListPingListener implements Listener {

	private Main plugin;

	public ServerListPingListener(Main plugin) {
	    this.plugin = plugin;
	}

	@EventHandler
	public void onServerListPing(PaperServerListPingEvent e) {

		e.setMaxPlayers(plugin.getConfig().getInt("maxplayer"));

		// Der Spectator taucht weder in der Anzahl noch in der Namensliste auf
		e.getListedPlayers().clear();
		int anzahl = 0;
		for (Player players : Bukkit.getOnlinePlayers()) {
			if (!players.getUniqueId().toString().equals(Main.specuuid)) {
				String farbe = players.hasPermission("varo.admin") ? "§4" : "§a";
				e.getListedPlayers().add(new PaperServerListPingEvent.ListedPlayerInfo(farbe + players.getName(), new UUID(0, ++anzahl)));
			}
		}
		e.setNumPlayers(anzahl);

		if (!Server.isServerOpen()) {
			e.setProtocolVersion(-1);
			e.setVersion("Nur von " + Server.zeiten() + " betretbar");
		}

	}

}
