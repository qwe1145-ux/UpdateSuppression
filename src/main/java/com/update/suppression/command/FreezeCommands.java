package com.update.suppression.command;

import com.mojang.brigadier.CommandDispatcher;
import com.update.suppression.FreezeManager;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public final class FreezeCommands {
	private FreezeCommands() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
			Commands.literal("qwe")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.executes(context -> freeze(context.getSource()))
		);
		dispatcher.register(
			Commands.literal("unqwe")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.executes(context -> unfreeze(context.getSource()))
		);
	}

	private static int freeze(CommandSourceStack source) {
		MinecraftServer server = source.getServer();
		if (!FreezeManager.freeze(server)) {
			source.sendFailure(Component.translatable("commands.update_suppression.qwe.already_frozen")
				.withStyle(ChatFormatting.RED));
			return 0;
		}

		source.sendSuccess(() -> Component.translatable("commands.update_suppression.qwe.frozen")
			.withStyle(ChatFormatting.AQUA), true);
		return 1;
	}

	private static int unfreeze(CommandSourceStack source) {
		MinecraftServer server = source.getServer();
		if (!FreezeManager.unfreeze(server)) {
			source.sendFailure(Component.translatable("commands.update_suppression.unqwe.not_frozen")
				.withStyle(ChatFormatting.RED));
			return 0;
		}

		source.sendSuccess(() -> Component.translatable("commands.update_suppression.unqwe.unfrozen")
			.withStyle(ChatFormatting.GREEN), true);
		return 1;
	}
}
