package de.robinnathmann.minecraft.varo.listeners;

import org.bukkit.entity.Player;
import de.robinnathmann.minecraft.varo.methods.VerboteneItems;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;

import de.robinnathmann.minecraft.varo.main.Main;

public class PlayerPickupItemListener implements Listener {
	
	private Main plugin;
	public PlayerPickupItemListener(Main plugin) {
	    this.plugin = plugin;
	}
	
	@EventHandler
	public void onPlayerPickupItem(EntityPickupItemEvent e) {
		
		if(!(e.getEntity() instanceof Player)) {
			return;
		}
		Player p = (Player) e.getEntity();
		
		if(VerboteneItems.istVerboten(e.getItem().getItemStack())) {
		
			e.setCancelled(true);
			
			p.sendMessage("§cDu darfst das Item §e" + VerboteneItems.name(e.getItem().getItemStack()) + " §cnicht benutzen");
			
			e.getItem().remove();
			
		} else {
			
			if(p.getUniqueId().toString().equals(plugin.getConfig().getString("spectatoruuid"))) {
				
				e.setCancelled(true);
				return;
				
			}
			
			if(Main.startprotection.containsKey(p)) {
				
				e.setCancelled(true);
				
			}
			
		}
			
	}
		
}

