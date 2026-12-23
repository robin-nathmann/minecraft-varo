package de.robinnathmann.minecraft.varo.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.PortalCreateEvent;

import de.robinnathmann.minecraft.varo.main.Main;

public class PortalCreateListener implements Listener {
	
	private Main plugin;
	public PortalCreateListener(Main plugin) {
	    this.plugin = plugin;
	}
	
	@EventHandler
	public void onPortalCreate(PortalCreateEvent e) {
		
		// Die Endplattform löst seit 1.14 auch dieses Event aus und muss entstehen, sonst fällt man ins Leere
		if(plugin.getConfig().getBoolean("beforegame") == false && e.getReason() != PortalCreateEvent.CreateReason.END_PLATFORM) {
			
			e.setCancelled(true);
			
		}
		
	}

}
