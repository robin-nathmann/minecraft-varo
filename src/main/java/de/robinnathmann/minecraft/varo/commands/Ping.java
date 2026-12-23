package de.robinnathmann.minecraft.varo.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class Ping implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if(sender instanceof Player) {
			sender.sendMessage("§3Dein Ping: §e" + ((Player) sender).getPing() + " ms");
		}
		return true;
	}

}
