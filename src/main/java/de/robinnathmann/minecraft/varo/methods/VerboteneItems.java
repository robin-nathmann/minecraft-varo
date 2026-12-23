package de.robinnathmann.minecraft.varo.methods;

import java.util.EnumSet;
import java.util.Set;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

import de.robinnathmann.minecraft.varo.main.Main;

/**
 * Entspricht der alten Liste mit Damage-Werten aus 1.8: erlaubt sind nur Wasser, Seltsamer Trank,
 * Heilung I/II und Schwäche (auch als Wurftrank).
 */
public class VerboteneItems {

	private static final Set<PotionType> TRINKBAR = EnumSet.of(PotionType.WATER, PotionType.AWKWARD, PotionType.HEALING,
			PotionType.STRONG_HEALING, PotionType.WEAKNESS, PotionType.LONG_WEAKNESS);
	private static final Set<PotionType> WERFBAR = EnumSet.of(PotionType.WEAKNESS, PotionType.LONG_WEAKNESS);

	/** Zusätzliche Verbote aus der Config, vor allem Items, die es 1.8 noch nicht gab. */
	private static final Set<Material> ZUSAETZLICH = EnumSet.noneOf(Material.class);

	public static void laden() {
		ZUSAETZLICH.clear();
		for (String name : Main.pl.getConfig().getStringList("verboteneitems")) {
			Material material = Material.matchMaterial(name);
			if (material == null) {
				Main.pl.getLogger().warning("verboteneitems: unbekanntes Item '" + name + "'");
			} else if (material == Material.SHULKER_BOX) {
				ZUSAETZLICH.addAll(Tag.SHULKER_BOXES.getValues()); // alle Farben
			} else {
				ZUSAETZLICH.add(material);
			}
		}
	}

	public static boolean istVerboten(ItemStack item) {
		if (item == null) {
			return false;
		}
		Material type = item.getType();
		if (Tag.BEDS.isTagged(type) || ZUSAETZLICH.contains(type)) {
			return true;
		}
		switch (type) {
		case SADDLE:
		case ENDER_CHEST:
		case ENCHANTED_GOLDEN_APPLE:
		case LINGERING_POTION:
			return true;
		case POTION:
			return !hatTrank(item, TRINKBAR);
		case SPLASH_POTION:
			return !hatTrank(item, WERFBAR);
		default:
			return false;
		}
	}

	private static boolean hatTrank(ItemStack item, Set<PotionType> erlaubt) {
		PotionMeta meta = (PotionMeta) item.getItemMeta();
		return !meta.hasCustomEffects() && (meta.getBasePotionType() == null || erlaubt.contains(meta.getBasePotionType()));
	}

	public static String name(ItemStack item) {
		if (item.getItemMeta() instanceof PotionMeta && ((PotionMeta) item.getItemMeta()).getBasePotionType() != null) {
			return item.getType() + ":" + ((PotionMeta) item.getItemMeta()).getBasePotionType();
		}
		return item.getType().toString();
	}

	public static void entfernen(Inventory inventory) {
		for (int i = 0; i < inventory.getSize(); i++) {
			if (istVerboten(inventory.getItem(i))) {
				inventory.setItem(i, null);
			}
		}
	}

}
