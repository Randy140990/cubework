package com.insidethecube.retromon.client;

import java.util.List;

import com.insidethecube.retromon.engine.Mon;
import com.insidethecube.retromon.game.MonTag;
import com.insidethecube.retromon.game.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.nbt.CompoundTag;

/**
 * (0.90) The HALL OF FAME (game/Tale): your team, set down one at a time on the lit stand with its name, its level and
 * what it knows, each with its cry; then all of you together, for good. A goes on; it goes on by itself too.
 */
public class HallScreen extends GameScreen {
	private final List<Mon> team;
	private final boolean first;
	private final double played;
	/** Which of them's on the stand (the team's size: all of you), and since when (ticks). */
	private int at = -1, since;
	private boolean sent;
	private static final int EACH = 92;

	public HallScreen(CompoundTag t) {
		super("Hall of Fame");
		team = MonTag.loadAll(t.getListOrEmpty("party"));
		first = t.getBooleanOr("first", false);
		played = t.getDoubleOr("played", 0);
		Music.play("hall_of_fame");
	}

	private void next() {
		at++;
		since = ticks;
		if (at < team.size()) Sounds.cry(team.get(at).species.id(), 1F);
		else if (at == team.size()) Music.jingle("get_key_item");
		else close();
	}

	private void close() {
		if (sent) return;
		sent = true;
		ClientPlayNetworking.send(new Net.Act("tale_screen", new CompoundTag()));
		if (minecraft != null && minecraft.screen == this) minecraft.setScreen(null);
		Music.resumePlace();
	}

	@Override
	public void tick() {
		super.tick();
		if (at < 0 ? ticks > 34 : at < team.size() && ticks - since > EACH) next();
	}

	@Override
	protected boolean key(KeyEvent e) {
		if (Ui.isA(e) || Ui.isB(e)) press();
		return true;
	}

	private void press() {
		if (at >= 0 && ticks - since < 8) return;
		Sounds.press();
		next();
	}

	@Override
	protected void clickAnywhere() {
		press();
	}

	@Override
	protected void back() {
		press();
	}

	@Override
	public void onClose() {
	}

	@Override
	protected void draw(GuiGraphics g, float partial) {
		float secs = (ticks + partial) / 20F, t = (ticks - since + partial) / 20F;
		// A dark hall, warm at the floor, two soft beams crossing.
		V.backdrop(g, 0xFF1A1440, 0xFF4A2A5E);
		V.rays(g, 640, 860, 300, 1500, 0.05F, 0.2F, secs * 0.04, 0x16FFE9A8);
		V.radialSoft(g, 640, 620, 760, new float[] {0, 0.55F, 1}, new int[] {0x66FFD88A, 0x26E89A5A, 0x00E89A5A});
		float in = Math.min(1, secs / 0.8F);
		if (at < 0) {
			V.titleCentred(g, "HALL OF FAME", 640, 300, 64, Ui.alpha(0xFFFFE9A8, in));
			V.centred(g, first ? "KANTO" : "JOHTO", 640, 384, 24, Ui.alpha(0xFFFFFFFF, in), true);
			return;
		}
		if (at < team.size()) {
			Mon m = team.get(at);
			float k = Math.min(1, t / 0.4F), e = 1 - (1 - k) * (1 - k);
			Scenes.model(g, secs, m.species.id(), -0.9);
			// Its card, sliding in from the right.
			float x = 780 + (1 - e) * 90, y = 190;
			V.panel(g, x, y, 420, 300);
			V.pill(g, x + 26, y + 26, 74, 30, V.AMBER);
			V.centred(g, "No. " + (at + 1), x + 63, V.capsTop(y + 41, 16), 16, V.WHITE, true);
			String name = Look.text(m.name());
			V.title(g, name, x + 26, y + 72, 36, V.INK);
			String kind = Look.text(m.species.name());
			if (!kind.equals(name)) V.text(g, kind, x + 27, y + 118, 17, V.MUTED, true);
			V.right(g, "Lv " + m.level, x + 394, V.capsTop(y + 41, 24), 24, V.INK, true);
			float ty = x + 26;
			for (com.insidethecube.retromon.engine.Type c : new com.insidethecube.retromon.engine.Type[] {m.species.type1(), m.species.type2()}) {
				if (c == null || ty > x + 26 && c == m.species.type1()) continue;
				float w = V.width(c.name(), 15, true) + 28;
				V.pill(g, ty, y + 148, w, 28, 0xFF000000 | Ui.typeColor(c));
				V.centred(g, c.name(), ty + w / 2, V.capsTop(y + 162, 15), 15, V.WHITE, true);
				ty += w + 10;
			}
			for (int i = 0; i < m.moves.size(); i++) {
				com.insidethecube.retromon.engine.Move mv = com.insidethecube.retromon.engine.Move.ALL.get(m.moves.get(i));
				V.text(g, mv == null ? m.moves.get(i) : Lang.t(mv.name()), x + 28 + (i % 2) * 190, y + 200 + (i / 2) * 34, 18, V.TEXT, true);
			}
		} else {
			// All of you.
			float k = Math.min(1, t / 0.5F);
			V.titleCentred(g, "HALL OF FAME", 640, 70, 46, Ui.alpha(0xFFFFE9A8, k));
			String you = ClientState.data.name.isEmpty() ? "YOU" : ClientState.data.name;
			V.centred(g, you + ", " + (first ? "CHAMPION of KANTO" : "CHAMPION, twice over"), 640, 134, 24, Ui.alpha(0xFFFFFFFF, k), true);
			int n = Math.max(1, team.size());
			float w = 176, gap = 18, x0 = 640 - (n * w + (n - 1) * gap) / 2;
			for (int i = 0; i < team.size(); i++) {
				Mon m = team.get(i);
				float q = Math.max(0, Math.min(1, (t - 0.15F * i) / 0.4F)), e = 1 - (1 - q) * (1 - q), x = x0 + i * (w + gap), y = 220 + (1 - e) * 60;
				if (q <= 0) continue;
				V.panel(g, x, y, w, 236);
				V.img(g, Look.portrait(m.species.id()), x + 20, y + 14, w - 40, w - 40, 128, 128, 0xFFFFFFFF);
				String name = Look.text(m.name());
				float size = 18;
				while (size > 11 && V.width(name, size, true) > w - 20) size -= 1;
				V.centred(g, name, x + w / 2, V.capsTop(y + 170, size), size, V.INK, true);
				V.centred(g, "Lv " + m.level, x + w / 2, V.capsTop(y + 200, 16), 16, V.MUTED, true);
			}
			long s = (long) played;
			V.centred(g, "Play time " + s / 3600 + ":" + String.format("%02d", s / 60 % 60), 640, 500, 20, Ui.alpha(0xFFFFFFFF, k), true);
			if (t > 1.2F) V.hints(g, "A", "Go on");
		}
	}
}
