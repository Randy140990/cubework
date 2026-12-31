package com.insidethecube.retromon.client;

import java.util.ArrayList;
import java.util.List;

import com.insidethecube.retromon.engine.Mon;
import com.insidethecube.retromon.game.MonTag;
import com.insidethecube.retromon.game.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.nbt.CompoundTag;

/**
 * (0.90) The credits (game/Tale): at the end of KANTO (act 1), and at the end of it all (act 2), the names going up the
 * screen over the map of where you've been, your team walking along the foot of it. Hold A to hurry them; B ends them.
 */
public class CreditsScreen extends GameScreen {
	private record Line(String text, int kind) {}

	private static final int HEAD = 0, NAME = 1, SMALL = 2, GAP = 3, BIG = 4;
	private final List<Line> lines = new ArrayList<>();
	private final List<Mon> walkers = new ArrayList<>();
	private final int act;
	private float at;
	private boolean sent, fast;
	private int fastTicks;

	public CreditsScreen(CompoundTag t) {
		super("Credits");
		act = t.getIntOr("act", 1);
		walkers.addAll(MonTag.loadAll(t.getListOrEmpty("party")));
		if (act == 2) walkers.addAll(MonTag.loadAll(t.getListOrEmpty("away")));
		add(BIG, act == 1 ? "KANTO" : "THE END");
		add(SMALL, act == 1 ? "The first half" : "And home for tea");
		add(GAP, "");
		add(HEAD, "THE WORLD");
		add(NAME, "Built block by block by INSID3 TH3 CUB3");
		add(HEAD, "RETROMON");
		add(NAME, "The creatures, the battles, the rooms and the rest");
		add(SMALL, "INSID3 TH3 CUB3, with CLAUDE");
		if (act == 2) {
			add(HEAD, "THE STORY");
			add(NAME, "WREN, PROF. WYNN, ELIAS");
			add(NAME, "DIRECTOR CORVANE, VANCE, DR. FENN, MARA LISK");
			add(SMALL, "From RETROMON: KINSHIP");
		}
		add(HEAD, "THE OTHER LOOK");
		add(NAME, "Models and animations: the COBBLEMON team");
		add(SMALL, "Used under CC BY-NC. cobblemon.com");
		add(HEAD, act == 1 ? "YOUR TEAM" : "YOUR TEAMS");
		for (Mon m : walkers) add(NAME, m.name() + ", Lv " + m.level);
		add(GAP, "");
		String you = ClientState.data.name.isEmpty() ? "YOU" : ClientState.data.name;
		add(HEAD, "AND");
		add(BIG, you);
		add(GAP, "");
		add(SMALL, act == 1 ? "JOHTO is just over the hill." : "Thank you for playing.");
		Music.play("credits");
	}

	private void add(int kind, String s) {
		lines.add(new Line(s, kind));
	}

	private static float tall(int kind) {
		return switch (kind) {
			case HEAD -> 64;
			case NAME -> 38;
			case SMALL -> 32;
			case BIG -> 92;
			default -> 70;
		};
	}

	private float length() {
		float h = 0;
		for (Line l : lines) h += tall(l.kind());
		return h;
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
		if (fastTicks > 0) fastTicks--;
		fast = fastTicks > 0;
		at += speed();
		if (at > 720 + length() - 260) {
			// The last words stop in the middle of the screen a while.
			at = 720 + length() - 260;
			if (++held > 90) close();
		}
	}

	private int held;

	private float speed() {
		return fast ? 9 : 1.7F;
	}

	@Override
	protected boolean key(KeyEvent e) {
		if (Ui.isB(e)) close();
		else if (Ui.isA(e)) fastTicks = 10;
		return true;
	}

	@Override
	protected void clickAnywhere() {
		fastTicks = 30;
	}

	@Override
	protected void back() {
		close();
	}

	@Override
	public void onClose() {
	}

	@Override
	protected void draw(GuiGraphics g, float partial) {
		float secs = (ticks + partial) / 20F, y0 = 720 - (at + (held > 0 ? 0 : speed() * partial));
		// The map going slowly by, darkened, from where you began.
		g.fill(0, 0, width, height, 0xFF14305C);
		if (TownMap.ready()) {
			TownMap.upload();
			int[] a = TownMap.all;
			float k = 1.15F, w = TownMap.overW() * TownMap.OVER * k, h = TownMap.overH() * TownMap.OVER * k;
			double go = Math.min(1, at / (720 + length() - 260));
			double fx = act == 1 ? -800 + go * 480 : -300 - go * 1150, fz = act == 1 ? 700 - go * 300 : 560 + Math.sin(go * Math.PI * 2) * 170;
			float x = (float) (640 - (fx - a[0]) * k), y = (float) (330 - (fz - a[1]) * k);
			Ui.blitSmooth(g, TownMap.OVERVIEW, V.x(x), V.y(y), V.x(x + w), V.y(y + h), 0, 1, 0, 1, 0xFFFFFFFF);
		}
		g.fill(0, 0, width, height, 0x9A0B1836);
		for (Line l : lines) {
			float t = tall(l.kind());
			if (y0 > -90 && y0 < 740) {
				// (Fading in at the foot, and away at the top.)
				float f = Math.max(0, Math.min(1, Math.min((640 - y0) / 90, (y0 - 20) / 90)));
				if (f > 0.02F) switch (l.kind()) {
					case HEAD -> V.centred(g, l.text(), 640, y0 + 30, 17, Ui.alpha(0xFFFFD98A, f), true);
					case NAME -> V.centred(g, Look.text(l.text()), 640, y0 + 6, 25, Ui.alpha(0xFFFFFFFF, f), true);
					case SMALL -> V.centred(g, l.text(), 640, y0 + 4, 18, Ui.alpha(0xFFC9D8F2, f), false);
					case BIG -> V.titleCentred(g, l.text(), 640, y0 + 14, 60, Ui.alpha(0xFFFFFFFF, f));
					default -> {
					}
				}
			}
			y0 += t;
		}
		// Your team, along the foot of it, one after another.
		if (!walkers.isEmpty()) {
			V.rrv(g, -400, 596, 2080, 330, 0, 0x000B1836, 0xE60B1836);
			int n = walkers.size();
			float step = 250, span = Math.max(1500, n * step + 200);
			for (int i = 0; i < n; i++) {
				float x = 1280 + 90 - (secs * 62 - i * step) % span;
				if (secs * 62 - i * step < 0 || x < -120 || x > 1400) continue;
				float hop = (float) Math.abs(Math.sin(secs * 5 + i)) * 7;
				V.ellipse(g, x, 700, 34, 7, 0x50000000);
				V.img(g, Look.portrait(walkers.get(i).species.id()), x - 46, 608 - hop, 92, 92, 128, 128, 0xFFFFFFFF);
			}
		}
		V.hints(g, "A", "Hurry", "B", "Skip");
	}
}
