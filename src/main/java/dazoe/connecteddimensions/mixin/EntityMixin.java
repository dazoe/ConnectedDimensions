package dazoe.connecteddimensions.mixin;

import dazoe.connecteddimensions.ConnectedDimensions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class EntityMixin {
	@Unique
	private int spamTicks;

	@Inject(method = "move", at = @At("HEAD"))
	private void onMove(MoverType type, Vec3 movement, CallbackInfo cbi) {
		var entity = (Entity)(Object)this;
		if (entity.level().isClientSide()) {
			return;
		}
		if (!entity.canUsePortal(false)) {
			return;
		}
		var level = entity.level();
		var dimension = level.dimension();
		var minY = level.getMinY()-1;
		var maxY = level.getMinY()+level.getHeight()+1;
		//TODO: try entity getheight and round up?
		var posY = entity.getY();
		if (dimension != Level.NETHER && posY < minY) {
			TeleportTransition teleportTransition = ConnectedDimensions.portalDown.getPortalDestination((ServerLevel) level, entity, entity.blockPosition());
			if (teleportTransition == null) {
				ConnectedDimensions.LOGGER.info("teleportTransition is null");
				return;
			}
			entity.teleport(teleportTransition);
		} else if (dimension != Level.END && posY > maxY) {
			TeleportTransition teleportTransition = ConnectedDimensions.portalUp.getPortalDestination((ServerLevel) level, entity, entity.blockPosition());
			if (teleportTransition == null) {
				ConnectedDimensions.LOGGER.info("teleportTransition is null");
				return;
			}
			entity.teleport(teleportTransition);
		}
	}
}
