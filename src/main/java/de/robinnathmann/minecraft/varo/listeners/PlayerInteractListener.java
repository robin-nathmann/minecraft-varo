package de.robinnathmann.minecraft.varo.listeners;

import org.bukkit.block.Block;
import org.bukkit.inventory.EquipmentSlot;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Chest;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import de.robinnathmann.minecraft.varo.main.Main;

public class PlayerInteractListener implements Listener {

	private Main plugin;

	public PlayerInteractListener(Main plugin) {
		this.plugin = plugin;
	}

	@SuppressWarnings("deprecation")
	@EventHandler
	public void onPlayerInteract(PlayerInteractEvent e) {

		Player p = e.getPlayer();

		if(e.getPlayer().getUniqueId().toString().equals(plugin.getConfig().getString("spectatoruuid")) && e.getPlayer().getGameMode() != GameMode.SPECTATOR) {
			
			e.setCancelled(true);
			
		}
		
		if(Main.startprotection.containsKey(p)) {
			
			e.setCancelled(true);
			p.updateInventory();
			return;
			
		}

		if (!(e.getAction() == Action.PHYSICAL)) {

			if (plugin.getConfig().getBoolean("beforegame") == true) {

				if (p.getGameMode() != GameMode.CREATIVE) {

					e.setCancelled(true);
					p.updateInventory();

					return;

				} else {
					
					if(e.getAction().equals(Action.RIGHT_CLICK_BLOCK) && e.getClickedBlock().getType() == Material.CHEST) {
						
						if(!(p.getInventory().getItemInMainHand().getType() == Material.BLAZE_ROD && p.getInventory().getItemInMainHand().getItemMeta().hasEnchant(Enchantment.FLAME))) {
							
							if(!(p.getInventory().getItemInMainHand().getType() == Material.BLAZE_ROD && p.getInventory().getItemInMainHand().getItemMeta().hasEnchant(Enchantment.INFINITY))) {
								
								e.setCancelled(true);
								p.sendMessage("§cDu kannst erst ab Spielstart in Kisten gucken");
								return;
								
							}
							
						}
						
					}
					
				}

			}

			// Seit 1.9 kommt das Event pro Hand einmal; ohne diese Abfrage würde z.B. ein Blockschutz sofort wieder entfernt
			if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getHand() == EquipmentSlot.OFF_HAND) {

				if (e.getClickedBlock().getType() == Material.CHEST && (istWerkzeug(p) || istFremdeKiste(p, e.getClickedBlock()))) {
					e.setCancelled(true);
				}
				return;

			}

			if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {

				if (p.getInventory().getItemInMainHand().getType() == Material.BLAZE_ROD && p.getInventory().getItemInMainHand().getItemMeta().hasEnchant(Enchantment.FLAME)) {

					e.setCancelled(true);

					if (plugin.getConfig().getStringList("protectedblocks")
							.contains(e.getClickedBlock().getLocation().toString())) {

						List<String> pb = plugin.getConfig().getStringList("protectedblocks");
						pb.remove(e.getClickedBlock().getLocation().toString());
						plugin.getConfig().set("protectedblocks", pb);
						plugin.saveConfig();

						p.playSound(p.getLocation(), Sound.BLOCK_ANVIL_DESTROY, 1, 1);

						p.sendMessage("§cDu hast den Block an den Koordinaten §e" + e.getClickedBlock().getX() + " "
								+ e.getClickedBlock().getY() + " " + e.getClickedBlock().getZ() + " §centsichert");

					} else {

						List<String> pb = plugin.getConfig().getStringList("protectedblocks");
						pb.add(e.getClickedBlock().getLocation().toString());
						plugin.getConfig().set("protectedblocks", pb);
						plugin.saveConfig();

						p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);

						p.sendMessage("§aDu hast den Block an den Koordinaten §e" + e.getClickedBlock().getX() + " "
								+ e.getClickedBlock().getY() + " " + e.getClickedBlock().getZ() + " §agesichert");

					}

				} else {

					if (p.getInventory().getItemInMainHand().getType() == Material.BLAZE_ROD && p.getInventory().getItemInMainHand().getItemMeta().hasEnchant(Enchantment.INFINITY)) {

						e.setCancelled(true);

						if (e.getClickedBlock().getType() == Material.CHEST) {

							Chest c = (Chest) e.getClickedBlock().getState();
							Inventory inv = c.getBlockInventory();

							inv.clear();

							Random r = new Random();
							int l = r.nextInt(16);

							List<ItemStack> items = new ArrayList<>();

							for (String all : plugin.getConfig().getStringList("randomchest")) {
								String[] array = all.split(", ");
								Material material = Material.matchMaterial(array[0]);
								if (material == null) {
									plugin.getLogger().warning("randomchest: unbekanntes Item '" + array[0] + "' (seit 1.13 Namen statt IDs verwenden, z.B. CARROT)");
									continue;
								}
								int amount = Integer.parseInt(array[1]);
								int chance = Integer.parseInt(array[2]);

								for (int i = 0; i < chance; i++) {
									items.add(new ItemStack(material, amount));
								}

							}

							while (l != 0 && !items.isEmpty()) {

								l--;

								Random r2 = new Random();

								Random r3 = new Random();

								int n2 = r2.nextInt(27);

								int n3 = r3.nextInt(items.size());

								inv.setItem(n2, items.get(n3));

							}

							p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);
							p.sendMessage("§aDu hast diese Kiste zufällig generiert");

						}

					} else {

						if (e.getClickedBlock().getType() == Material.CHEST) {
							
							if (p.isSneaking()) {

								if(p.getInventory().getItemInMainHand().getType() != Material.AIR) {

									if (p.getInventory().getItemInMainHand().getType().isBlock()) {
										
										return;

									} else {
										
										e.setCancelled(true);
										return;
										
									}

								}

							}
							
							String loc = e.getClickedBlock().getWorld().getName().toString() + "," + e.getClickedBlock().getX() + "," + e.getClickedBlock().getY() + "," + e.getClickedBlock().getZ();

							p.updateInventory();

							if (Main.savedchest.containsKey(loc)) {

								if (p.getScoreboard().getPlayerTeam(p) != null) {

									if (Main.savedchest.get(loc).equals(p.getScoreboard().getPlayerTeam(p).getName().toString())) {

										p.sendMessage("§aDu hast deine Teamkiste geöffnet");

									} else {

										e.setCancelled(true);
										p.sendMessage("§cDiese Kiste wurde von Team §e" + Main.savedchest.get(loc) + " §cgesichert");

									}

								} else {

									if (p.getGameMode() == GameMode.SPECTATOR) {

										p.sendMessage("§cDiese Kiste wurde von Team §e" + Main.savedchest.get(loc) + " §cgesichert");

									} else {

										e.setCancelled(true);
										p.sendMessage("§cDu bist in keinen Team");

									}

								}

							} else {

								p.sendMessage("§aDiese Kiste ist nicht gesichert");

							}

						}

					}

				}

			}

		}

	}

	private static boolean istWerkzeug(Player p) {
		ItemStack item = p.getInventory().getItemInMainHand();
		return item.getType() == Material.BLAZE_ROD && (item.containsEnchantment(Enchantment.FLAME) || item.containsEnchantment(Enchantment.INFINITY));
	}

	@SuppressWarnings("deprecation")
	private static boolean istFremdeKiste(Player p, Block b) {
		String team = Main.savedchest.get(b.getWorld().getName() + "," + b.getX() + "," + b.getY() + "," + b.getZ());
		return team != null && (p.getScoreboard().getPlayerTeam(p) == null || !team.equals(p.getScoreboard().getPlayerTeam(p).getName()));
	}

}
