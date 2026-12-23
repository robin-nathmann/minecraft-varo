package de.robinnathmann.minecraft.varo.methods;

import java.util.Arrays;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** Abfrage "Möchtest du die Kiste sichern?". Wird am Holder erkannt, nicht mehr am Titel. */
public class KistenMenu implements InventoryHolder {

	private final Inventory inventory = Bukkit.createInventory(this, 27, "§6Möchtest du die Kiste sichern?");

	public KistenMenu() {
		inventory.setItem(11, knopf(Material.EMERALD_BLOCK, "§aJa", "§7Falls du eine andere Kiste gesichert hast,", "§7wird die Sicherung der anderen Kiste entfernt"));
		inventory.setItem(15, knopf(Material.REDSTONE_BLOCK, "§cNein"));
	}

	private static ItemStack knopf(Material material, String name, String... lore) {
		ItemStack item = new ItemStack(material);
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(name);
		meta.setLore(Arrays.asList(lore));
		item.setItemMeta(meta);
		return item;
	}

	@Override
	public Inventory getInventory() {
		return inventory;
	}

	public static boolean istMenu(Inventory inventory) {
		return inventory.getHolder(false) instanceof KistenMenu;
	}

}
