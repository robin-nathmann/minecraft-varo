package de.robinnathmann.minecraft.varo.methods;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import de.robinnathmann.minecraft.varo.main.Main;

public class Server {

	private static ZoneId zone = ZoneId.of("Europe/Berlin");
	private static int von = 16;
	private static int bis = 21;

	public static void laden() {
		von = Main.pl.getConfig().getInt("oeffnungszeit.von");
		bis = Main.pl.getConfig().getInt("oeffnungszeit.bis");
		String name = Main.pl.getConfig().getString("oeffnungszeit.zeitzone");
		try {
			zone = ZoneId.of(name);
		} catch (DateTimeException e) {
			Main.pl.getLogger().warning("Unbekannte Zeitzone '" + name + "', es gilt " + zone);
		}
	}

	/** Aktuelle Zeit in der eingestellten Zeitzone, egal in welcher der Server läuft. Sommer-/Winterzeit ist berücksichtigt. */
	public static ZonedDateTime jetzt() {
		return ZonedDateTime.now(zone);
	}

	public static boolean isServerOpen() {
		return istOffen(jetzt());
	}

	public static boolean istOffen(ZonedDateTime zeit) {
		int hour = zeit.withZoneSameInstant(zone).getHour();
		return hour >= von && hour < bis;
	}

	/** z.B. "16 bis 21 Uhr" */
	public static String zeiten() {
		return von + " bis " + bis + " Uhr";
	}

	public static int schliesstUm() {
		return bis;
	}

}
