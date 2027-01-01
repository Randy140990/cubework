package com.insidethecube.land.mixin;

import com.insidethecube.land.SeatHolder;
import com.insidethecube.land.Seats;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Animals and monsters find their way over what's really there. */
@Mixin(PathNavigationRegion.class)
abstract class PathNavigationRegionMixin implements SeatHolder {
	@Shadow
	@Final
	protected Level level;

	@Override
	public Seats layoftheland$seats() {
		return Seats.at(level);
	}
}
