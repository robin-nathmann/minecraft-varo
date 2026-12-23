package de.robinnathmann.minecraft.varo.listeners;

import org.bukkit.block.Block;
import org.bukkit.block.data.type.Chest;
import org.bukkit.util.Vector;
import de.robinnathmann.minecraft.varo.methods.KistenMenu;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

import de.robinnathmann.minecraft.varo.main.Main;

public class BlockPlaceListener implements Listener {
	
	private Main plugin;
	public BlockPlaceListener(Main plugin) {
	    this.plugin = plugin;
	}
	
	@SuppressWarnings("deprecation")
	@EventHandler
	public void onBlockPlace(BlockPlaceEvent e) {
		
		Player p = e.getPlayer();
		
		if(plugin.getConfig().getStringList("protectedblocks").contains(e.getBlock().getLocation().toString())) {
			
			e.setCancelled(true);
			e.getPlayer().sendMessage("§cDu kannst an dieser Stelle nicht bauen");
			return;
			
		}
			
		if(e.getBlock().getType() == Material.CHEST) {
			
			if(p.getScoreboard().getPlayerTeam(p) == null) {
				e.setCancelled(true);
				p.sendMessage("§cDu bist in keinen Team");
				return;
			}
			
			String team = p.getScoreboard().getPlayerTeam(p).getName();
			Block nachbar = andereHaelfte(e.getBlock());
			
			if(nachbar != null) {
				
				String besitzer = Main.savedchest.get(key(nachbar));
				
				if(besitzer == null) {
					return;
				}
				
				if(!besitzer.equals(team)) {
					e.setCancelled(true);
					p.sendMessage("§cDu kannst nicht die Teamkiste eines anderen Teams erweitern");
					return;
				}
				
				Main.savedchest.put(key(e.getBlock()), team);
				plugin.getConfig().set("lockchest." + key(e.getBlock()), team);
				plugin.saveConfig();
				p.sendMessage("§aDu hast deine Teamkiste erweitert");
				p.playSound(p.getLocation(), Sound.BLOCK_PISTON_EXTEND, 1, 1);
				return;
				
			}
			
			p.openInventory(new KistenMenu().getInventory());
			Main.openplayer.put(p, e.getBlock().getLocation());
			
		}
		
	}
	
	private static String key(Block b) {
		return b.getWorld().getName() + "," + b.getX() + "," + b.getY() + "," + b.getZ();
	}
	
	/** Seit 1.13 verbinden sich benachbarte Kisten nicht mehr automatisch, daher zählt der Blockzustand. */
	private static Block andereHaelfte(Block b) {
		Chest chest = (Chest) b.getBlockData();
		if(chest.getType() == Chest.Type.SINGLE) {
			return null;
		}
		Vector v = chest.getFacing().getDirection();
		int seite = chest.getType() == Chest.Type.LEFT ? 1 : -1;
		return b.getRelative((int) -v.getZ() * seite, 0, (int) v.getX() * seite);
	}
	
}
