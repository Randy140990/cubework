package com.insidethecube.retromon.game;

import java.util.ArrayList;
import java.util.List;

import com.insidethecube.retromon.engine.Species;

/**
 * (0.79, John's 28 Nov 16:31: "The water fountain shouldn't be accessible") Round places on the map you can't walk into
 * (data/keep_out.tsv: the raised fountains, GOLDENROD's two by the MAGNET TRAIN station, the NATIONAL PARK's,
 * CELADON's): the client stops your feet at their edge, as it does at the water's (KeyboardInputMixin), and the server
 * puts you back if you're ever in one (Game.keepAshore). Out in the world only.
 */
public final class KeepOut {
	private KeepOut() {}

	private record Spot(String name, double x, double z, double r, double y0, double y1) {}

	private static List<Spot> spots;

	private static List<Spot> spots() {
		if (spots != null) return spots;
		List<Spot> out = new ArrayList<>();
		try {
			for (String[] r : Species.table("keep_out.tsv")) {
				if (r.length < 6) continue;
				try {
					out.add(new Spot(r[0], Double.parseDouble(r[1].trim()), Double.parseDouble(r[2].trim()), Double.parseDouble(r[3].trim()),
							Double.parseDouble(r[4].trim()), Double.parseDouble(r[5].trim())));
				} catch (NumberFormatException ignored) {
					// A stray line.
				}
			}
		} catch (IllegalStateException e) {
			// (No file: nowhere's kept out.)
		}
		return spots = out;
	}

	/** Whether a spot (a body pad wide round it) is in one of the places you can't walk into. */
	public static boolean in(double x, double y, double z, double pad) {
		for (Spot s : spots()) {
			if (y < s.y0() || y > s.y1()) continue;
			double dx = x - s.x(), dz = z - s.z(), r = s.r() + pad;
			if (dx * dx + dz * dz < r * r) return true;
		}
		return false;
	}
}
