package de.robinnathmann.minecraft.varo.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandSendEvent;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;

/** Nur Admins sehen Befehlsvorschläge; alle anderen kennen nur /ping und /zeit. */
public class TabCompleteListener implements Listener {

	@EventHandler
	public void onCommandSend(PlayerCommandSendEvent e) {
		if (!e.getPlayer().hasPermission("varo.admin")) {
			e.getCommands().removeIf(cmd -> !cmd.equals("ping") && !cmd.equals("zeit"));
		}
	}

	@EventHandler
	public void onTabComplete(AsyncTabCompleteEvent e) {
		if (!e.getSender().hasPermission("varo.admin")) {
			e.setCancelled(true);
		}
	}

}
