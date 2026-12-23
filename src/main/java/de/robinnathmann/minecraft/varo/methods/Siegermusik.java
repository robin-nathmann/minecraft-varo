package de.robinnathmann.minecraft.varo.methods;

import java.io.File;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.xxmicloxx.NoteBlockAPI.model.Song;
import com.xxmicloxx.NoteBlockAPI.songplayer.RadioSongPlayer;
import com.xxmicloxx.NoteBlockAPI.songplayer.SongPlayer;
import com.xxmicloxx.NoteBlockAPI.utils.NBSDecoder;

/** Spielt Win.nbs ab. Ohne NoteBlockAPI oder Songdatei gilt die Musik sofort als beendet. */
public class Siegermusik {

	private static Object player;

	public static void start(File datei) {
		if (Bukkit.getPluginManager().isPluginEnabled("NoteBlockAPI") && datei.exists()) {
			player = Nba.start(datei);
		}
	}

	public static void hinzufuegen(Player p) {
		if (player != null) {
			Nba.hinzufuegen(player, p);
		}
	}

	public static boolean istVorbei() {
		return player == null || Nba.istVorbei(player);
	}

	public static void stop() {
		if (player != null) {
			Nba.stop(player);
			player = null;
		}
	}

	/** Eigene Klasse, damit sie ohne NoteBlockAPI gar nicht erst geladen wird. */
	private static class Nba {

		static Object start(File datei) {
			Song song = NBSDecoder.parse(datei);
			if (song == null) {
				return null;
			}
			RadioSongPlayer sp = new RadioSongPlayer(song);
			sp.setAutoDestroy(false);
			sp.setVolume((byte) 1);
			sp.setPlaying(true);
			return sp;
		}

		static void hinzufuegen(Object o, Player p) {
			SongPlayer sp = (SongPlayer) o;
			if (!sp.getPlayerUUIDs().contains(p.getUniqueId())) {
				sp.addPlayer(p);
			}
		}

		static void stop(Object o) {
			((SongPlayer) o).destroy();
		}

		static boolean istVorbei(Object o) {
			SongPlayer sp = (SongPlayer) o;
			return !sp.isPlaying() || sp.getTick() >= sp.getSong().getLength();
		}

	}

}
