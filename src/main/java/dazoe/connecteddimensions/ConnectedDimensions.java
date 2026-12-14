package dazoe.connecteddimensions;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConnectedDimensions implements ModInitializer {
	public static final String MOD_ID = "connecteddimensions";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static ConnectedDimensionsPortal portalDown = new ConnectedDimensionsPortal(true);
	public static ConnectedDimensionsPortal portalUp = new ConnectedDimensionsPortal(false);

	@Override
	public void onInitialize() {
		LOGGER.info("ConnectedDimensions Initialized!");
		CommandRegistrationCallback.EVENT.register(
				(dispatcher, registryAccess, environment) -> {
					dispatcher.register(
							Commands.literal("cd")
									.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS))
									.executes((ctx) -> {
										var src = ctx.getSource();
										src.sendSuccess(() -> Component.literal(String.format("You are %s", src.getEntity().getClass().toString())),
												false);
										return 1;
									})
					);
				}
		);
	}
}
