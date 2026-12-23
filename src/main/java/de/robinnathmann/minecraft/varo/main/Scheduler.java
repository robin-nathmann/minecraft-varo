package de.robinnathmann.minecraft.varo.main;

import de.robinnathmann.minecraft.varo.methods.KistenMenu;
import de.robinnathmann.minecraft.varo.methods.Siegermusik;
import de.robinnathmann.minecraft.varo.methods.Welten;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bukkit.Bukkit;
import de.robinnathmann.minecraft.varo.methods.Server;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scoreboard.Team;
import de.robinnathmann.minecraft.varo.methods.Discord;
import de.robinnathmann.minecraft.varo.methods.HashMapKeysByValues;
import de.robinnathmann.minecraft.varo.methods.PlayerNearNoKick;
import de.robinnathmann.minecraft.varo.methods.RandomFirework;

public class Scheduler {
	
	/** Nur bei Änderung senden, sonst ginge jeden Tick ein Paket an alle Spieler. */
	private static void setTabName(Player p, String name) {
		if(!name.equals(p.getPlayerListName())) {
			p.setPlayerListName(name);
		}
	}
	
	public static void registerScheduler(Plugin plugin) {
		
		Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, new Runnable() {

			@SuppressWarnings("deprecation")
			@Override
			public void run() {
				
				World w = Welten.spielwelt();
				
				if(Main.currentbordervalue != null && w.getWorldBorder().getSize() <= Main.currentbordervalue) {
					
					Main.currentbordervalue = null;
					
				}
				
				if(Main.worldborderqueue != null && !Main.worldborderqueue.isEmpty() && Main.currentbordervalue == null) {
					
					Integer max = Collections.max(Main.worldborderqueue);					
					
					double vorher = (w.getWorldBorder().getSize() - 1)/2;
					double nacher = (max - 1)/2;
					double unterschied = vorher - nacher;
					Integer unterschiedint = (int) unterschied;
					
					Bukkit.broadcastMessage("§3Die Weltgrenze wird durch den Tod von §e" + Main.worldborderqueueplayer.get(max) + " §3um §e" + unterschiedint + " §3Blöcke innerhalb von §e10 §3Minuten verkleinert");
					Discord.sendBroadcast("Die Weltgrenze wird durch den Tod von " + Main.worldborderqueueplayer.get(max) + " um " + unterschiedint + " Blöcke innerhalb von 10 Minuten verkleinert");
					
					Main.worldborderqueue.remove(max);
					Main.currentbordervalue = max;
					Main.worldborderqueueplayer.remove(max);
					
					for(World worlds : Bukkit.getWorlds()) {
						
						if(!Welten.istLobby(worlds)) {
							
							worlds.getWorldBorder().changeSize(max, 600 * 20L);
							
						}
						
					}
					
				}
				
				// Neuer Tag in der eingestellten Zeitzone: Spielzeiten zurücksetzen
				if(!Server.jetzt().toLocalDate().equals(Main.spieltag)) {
					
					Main.spieltag = Server.jetzt().toLocalDate();
					
					Main.onlinetimeatday.clear();
					Main.coordstrike.clear();
					
				}
				
				if(Main.end == true) {
					
					for(Player players : Bukkit.getOnlinePlayers()) {
                    	
                    	Siegermusik.hinzufuegen(players);
                    	
                    }
				
					if (Siegermusik.istVorbei()) {

						for (Player players : Bukkit.getOnlinePlayers()) {

							players.sendTitle("§6The End", "§bThanks for playing");
								
							if(players.getGameMode() != GameMode.SPECTATOR) {
								
								RandomFirework.getManager().launchRandomFirework(players.getLocation());
								
							}
							
							Main.firework = 1;

						}

						Siegermusik.stop();
						Main.end = false;

					}

				}
				
				if(Main.firework == 100) {
					
					for(Player players : Bukkit.getOnlinePlayers()) {
						
						if(players.getGameMode() != GameMode.SPECTATOR) {
							
							RandomFirework.getManager().launchRandomFirework(players.getLocation());
							
						}
											
					}
					
					Main.firework = 1;
					
				}
				
				if(Main.firework != 0) {
					
					Main.firework++;
					
				}
												
				for(World worlds : Bukkit.getWorlds()) {
					
					if(!Welten.istLobby(worlds)) {
						
						if(worlds.getWorldBorder().getDamageAmount() != 0) {
							
							worlds.getWorldBorder().setDamageAmount(0);
							
						}
						
						if(worlds.getWorldBorder().getDamageBuffer() != 0) {
							
							worlds.getWorldBorder().setDamageBuffer(0);
							
						}
						
						if(worlds.getWorldBorder().getWarningDistance() != 0) {
							
							worlds.getWorldBorder().setWarningDistance(0);
							
						}
						
						if(worlds.getWorldBorder().getWarningTimeTicks() != Integer.MAX_VALUE) {
							
							worlds.getWorldBorder().setWarningTimeTicks(Integer.MAX_VALUE);
							
						}
						
					}
					
				}

				if(plugin.getConfig().getBoolean("beforegame") == true) {
					
					for (World worlds : Bukkit.getWorlds()) {
						
						if(Welten.istLobby(worlds)) {						
							
						} else {
							
							// Nether und Co. haben seit 26.1 keine eigene Uhr
							if(worlds.getEnvironment() == World.Environment.NORMAL) {
								worlds.setFullTime(0);
							}
							
							if(worlds.getWorldBorder().getSize() != Main.defaultworldborder) {
								worlds.getWorldBorder().setSize(Main.defaultworldborder);
							}
							
						}
						
					}
					
					for (Player players : Bukkit.getOnlinePlayers()) {
						players.setFoodLevel(20);
						players.setSaturation(20);
						players.setFireTicks(0);
						
						if(players.getGameMode() == GameMode.SURVIVAL) {
							
							players.setGameMode(GameMode.ADVENTURE);
							
						}
						
					}
					
				} else {
					
					if(Bukkit.getScoreboardManager().getMainScoreboard().getTeams().size() == 1) {
						
						if(plugin.getConfig().getBoolean("end") == false) {
							
							for(Team teams : Bukkit.getScoreboardManager().getMainScoreboard().getTeams()) {
								
								Bukkit.broadcastMessage("§aDas Team §e" + teams.getName() + " §ahat §eVaro §agewonnen!");
								Discord.sendBroadcast("Das Team " + teams.getName() + " hat Varo gewonnen!");
								
							}
							
							for(World worlds : Bukkit.getWorlds()) {
								
								if(!Welten.istLobby(worlds)) {
									
									worlds.getWorldBorder().setSize(Main.defaultworldborder);
									
								}
								
							}
							
							Main.end = true;
							plugin.getConfig().set("end", true);
							plugin.saveConfig();
							
							Siegermusik.start(Main.f);
							
						}
						
					}
					
					for (Player players : Bukkit.getOnlinePlayers()) {
						
						if(players.getGameMode() == GameMode.ADVENTURE) {
							
							players.setGameMode(GameMode.SURVIVAL);
							
						}
						
					}
					
					for(Team teams : Bukkit.getScoreboardManager().getMainScoreboard().getTeams()) {
						
						if(teams.getEntries().size() < 1) {
							
							if(Main.savedchest.containsValue(teams.getName())) {
								
								for(String all : HashMapKeysByValues.getKeysByValue(Main.savedchest, teams.getName())) {
									
									Main.savedchest.remove(all);
									
									plugin.getConfig().set("lockchest." + all, null);	
								    plugin.saveConfig();
									
								}
								
							}
							
							teams.unregister();
							
						}
						
					}
					
				}
				
				for(Player players : Bukkit.getOnlinePlayers()) {
					
					if(Main.openplayer.containsKey(players)) {
						
						if(!KistenMenu.istMenu(players.getOpenInventory().getTopInventory())) {
							
							players.openInventory(new KistenMenu().getInventory());
							
						}
						
					}
					
					if(players.hasPermission("varo.admin")) {
						players.setDisplayName("§4" + players.getName());
					} else {
						players.setDisplayName("§a" + players.getName());
					}
					
					if(players.getScoreboard().getPlayerTeam(players) != null) {
						
					    setTabName(players, "§e#" + players.getScoreboard().getPlayerTeam(players).getDisplayName() + "§1 - " + players.getDisplayName());
						
					} else {					
					    setTabName(players, players.getDisplayName());
					}
					
					if(players.getUniqueId().toString().equals(Main.specuuid)) {
						
						if(players.getGameMode() != GameMode.SPECTATOR && players.getGameMode() != GameMode.CREATIVE) {
							
							players.setGameMode(GameMode.SPECTATOR);
							
						}
						
						if(players.isOp() == false) {
							
							players.setOp(true);
							
						}
						
						for(Player allplayers : Bukkit.getOnlinePlayers()) {
							
							allplayers.hidePlayer(plugin, players);
							
						}
						
						
					} else {
						
						if(Main.startprotection.containsKey(players)) {
							
							Main.startprotection.put(players, Math.max(0, Main.startprotection.get(players) + 1));
							
						}
						
						if(!Main.onlinetimeatday.containsKey(players.getName())) {
							
							Main.onlinetimeatday.put(players.getName(), 0);
							
						} else {
							
							if(plugin.getConfig().getBoolean("beforegame") == false) {
								
								if(!Main.startprotection.containsKey(players)) {
									
									if(!Main.nokick.contains(players)) {
										
										Main.onlinetimeatday.put(players.getName(), Math.max(0, Main.onlinetimeatday.get(players.getName()) + 1));
										
									} else {
										
										players.sendActionBar(ChatColor.RED + "Es ist ein Spieler in der Nähe, du kannst nicht gekickt werden");

									}
									
								}
								
								
							}
							
						}
						
						if(Main.startprotection.containsKey(players)) {
							
							players.setRemainingAir(Main.oxygen.get(players));
							
							for(PotionEffect pe : players.getActivePotionEffects()) {
								players.removePotionEffect(pe.getType());
							}								
							players.addPotionEffects(Main.statuseffects.get(players));
							
							players.setFireTicks(Main.fireticks.get(players));
							
							if(Main.startprotection.get(players) == 100) {					
								Bukkit.broadcastMessage("§e" + players.getName() + " §3ist in §e5 §3Sekunden angreifbar");
								players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);	
							}
							
							if(Main.startprotection.get(players) == 120) {					
								Bukkit.broadcastMessage("§e" + players.getName() + " §3ist in §e4 §3Sekunden angreifbar");
								players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);	
							}
							
							if(Main.startprotection.get(players) == 140) {					
								Bukkit.broadcastMessage("§e" + players.getName() + " §3ist in §e3 §3Sekunden angreifbar");
								players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
							}
							
							if(Main.startprotection.get(players) == 160) {					
								Bukkit.broadcastMessage("§e" + players.getName() + " §3ist in §e2 §3Sekunden angreifbar");
								players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
							}
							
							if(Main.startprotection.get(players) == 180) {					
								Bukkit.broadcastMessage("§e" + players.getName() + " §3ist in §eeiner §3Sekunde angreifbar");
								players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
							}
							
							if(Main.startprotection.get(players) > 199) {					
								Bukkit.broadcastMessage("§e" + players.getName() + " §3ist nun angreifbar");	
								players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);
								Main.startprotection.remove(players);
								Main.oxygen.remove(players);
								Main.statuseffects.remove(players);
								Main.fireticks.remove(players);
							}
							
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 6000) {
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e10 §3Minuten zur Halbzeit gekickt");	
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 12000) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e5 §3Minuten zur Halbzeit gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 16800) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §eeiner §3Minute zur Halbzeit gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17000) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e50 §3Sekunden zur Halbzeit gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17200) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e40 §3Sekunden zur Halbzeit gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17400) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e30 §3Sekunden zur Halbzeit gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17600) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e20 §3Sekunden zur Halbzeit gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17700) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e15 §3Sekunden zur Halbzeit gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17800) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e10 §3Sekunden zur Halbzeit gekickt");			
						}
						

						if(Main.onlinetimeatday.get(players.getName()) > 17800 && Main.onlinetimeatday.get(players.getName()) < 18000) {
							
							PlayerNearNoKick.shouldPlayerBeKicked(players, plugin);
							
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17900) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e5 §3Sekunden zur Halbzeit gekickt");
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);		
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17920) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e4 §3Sekunden zur Halbzeit gekickt");	
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);		
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17940) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e3 §3Sekunden zur Halbzeit gekickt");	
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);		
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17960) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e2 §3Sekunden zur Halbzeit gekickt");
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 17980) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §eeiner §3Sekunde zur Halbzeit gekickt");	
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 18000) {								
							players.kickPlayer("§4Du hast die Halbzeit von §e15 §4Minuten erreicht\n\n§aDu kannst jetzt oder zu einem späteren Zeitpunkt am heutigen Tag vor " + Server.schliesstUm() + " Uhr weiterspielen\n\n§4BITTE BEACHTE: §eParagraph 7 Absatz 1");
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);
							Main.onlinetimeatday.put(players.getName(), 18001);
						}
						
						//###############################
						
						if(Main.onlinetimeatday.get(players.getName()) == 24000) {
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e10 §3Minuten gekickt");	
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 30000) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e5 §3Minuten gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 34800) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §eeiner §3Minute gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35000) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e50 §3Sekunden gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35200) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e40 §3Sekunden gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35400) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e30 §3Sekunden gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35600) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e20 §3Sekunden gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35700) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e15 §3Sekunden gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35800) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e10 §3Sekunden gekickt");			
						}
						
						if(Main.onlinetimeatday.get(players.getName()) > 35800 && Main.onlinetimeatday.get(players.getName()) < 36000) {
							
							PlayerNearNoKick.shouldPlayerBeKicked(players, plugin);
							
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35900) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e5 §3Sekunden gekickt");
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);		
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35920) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e4 §3Sekunden gekickt");	
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);		
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35940) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e3 §3Sekunden gekickt");	
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);		
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35960) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §e2 §3Sekunden gekickt");
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
						}
						
						if(Main.onlinetimeatday.get(players.getName()) == 35980) {		
							Bukkit.broadcastMessage("§e" + players.getName() + " §3wird in §eeiner §3Sekunde gekickt");	
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
						}
									
						if(Main.onlinetimeatday.get(players.getName()) > 35999) {	
							players.kickPlayer("§4Du hast die Maximale Onlinezeit von §e30 §4Minuten überschritten\n\n§aDu kannst Morgen weiterspielen");
							players.playSound(players.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);
						}
						
					}
					
				}

			}

		}, 0, 0);
		
	}

}
