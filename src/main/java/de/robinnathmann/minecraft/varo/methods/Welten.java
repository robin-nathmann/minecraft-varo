package de.robinnathmann.minecraft.varo.methods;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

import de.robinnathmann.minecraft.varo.main.Main;

public class Welten {

	/** Ist keine Wartelobby gesetzt, gilt keine Welt als Lobby. */
	public static boolean istLobby(World world) {
		return world.getName().equals(Main.pl.getConfig().getString("wartelobby.World"));
	}

	/** Die Welt, in der gespielt wird: die erste Oberwelt, die nicht die Wartelobby ist. */
	public static World spielwelt() {
		for (World world : Bukkit.getWorlds()) {
			if (world.getEnvironment() == World.Environment.NORMAL && !istLobby(world)) {
				return world;
			}
		}
		return Bukkit.getWorlds().get(0);
	}

	/** Liest eine Position aus der Config; fehlt sie oder die Welt, wird der Spawn der Spielwelt genommen. */
	public static Location ausConfig(String pfad) {
		ConfigurationSection c = Main.pl.getConfig().getConfigurationSection(pfad);
		World world = c == null ? null : Bukkit.getWorld(c.getString("World", ""));
		if (world == null) {
			return spielwelt().getSpawnLocation();
		}
		return new Location(world, c.getDouble("X"), c.getDouble("Y"), c.getDouble("Z"), (float) c.getDouble("Yaw"), (float) c.getDouble("Pitch"));
	}

}
