package com.insidethecube.land.mixin.sodium;

import java.util.List;
import java.util.Set;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** These only go in when Sodium (or for one of them, Iris) is there. */
public final class SodiumPlugin implements IMixinConfigPlugin {
	@Override
	public boolean shouldApplyMixin(String target, String mixin) {
		return FabricLoader.getInstance().isModLoaded(mixin.endsWith("IrisIdsMixin") ? "iris" : "sodium");
	}

	@Override
	public void onLoad(String mixinPackage) {}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public void acceptTargets(Set<String> mine, Set<String> others) {}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}

	@Override
	public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
