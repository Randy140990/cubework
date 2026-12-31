package com.insidethecube.retromon.engine;

import java.util.Collection;
import java.util.List;

/**
 * (0.90) The sixteen GYM BADGEs, KANTO's eight and then JOHTO's, in the order they're won. A badge's number here is its
 * picture's (textures/gui/v/badge_0 to badge_15): our own designs, drawn by tools/uiviewer/screens2.js.
 */
public final class Badges {
	private Badges() {}

	public static final List<String> ALL = List.of("BOULDERBADGE", "CASCADEBADGE", "THUNDERBADGE", "RAINBOWBADGE", "SOULBADGE", "MARSHBADGE", "VOLCANOBADGE", "EARTHBADGE",
			"ZEPHYRBADGE", "HIVEBADGE", "PLAINBADGE", "FOGBADGE", "STORMBADGE", "MINERALBADGE", "GLACIERBADGE", "RISINGBADGE");

	/** The badge named in a line ("LEADER BROCK gave you the BOULDERBADGE!"), or -1. */
	public static int in(String line) {
		String u = line.toUpperCase(java.util.Locale.ROOT);
		for (int i = 0; i < ALL.size(); i++) if (u.contains(ALL.get(i))) return i;
		return -1;
	}

	/** A region's eight: 0 for KANTO's, 8 for JOHTO's is where they start. */
	public static int first(boolean johto) {
		return johto ? 8 : 0;
	}

	/** How many of a region's eight are among these. */
	public static int count(Collection<String> have, boolean johto) {
		int n = 0;
		for (int i = first(johto); i < first(johto) + 8; i++) if (have.contains(ALL.get(i))) n++;
		return n;
	}
}
