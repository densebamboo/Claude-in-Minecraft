package com.claudemod.commands;

import com.claudemod.context.PlayerContext;
import com.claudemod.context.PlayerProfile;
import com.claudemod.director.ClaudeLife;
import com.claudemod.entity.ClaudeEntity;
import com.claudemod.entity.ClaudeSpawner;
import com.claudemod.llm.ChatListener;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class ClaudeCommands {
    private ClaudeCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            LiteralArgumentBuilder.<CommandSourceStack>literal("claude")
                .then(Commands.literal("ask")
                    .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String message = StringArgumentType.getString(ctx, "message");
                            player.sendSystemMessage(Component.literal("<" + player.getGameProfile().getName() + "> " + message));
                            ChatListener.respond(player, message, true);
                            return 1;
                        })))
                .then(Commands.literal("summon")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        var g = ClaudeEntity.activeFor(player);
                        if (g.isPresent()) ClaudeLife.relocateNear(g.get(), player, 3, 6);
                        else if (ClaudeEntity.any(player.getServer()).isEmpty()) ClaudeSpawner.join(player.getServer(), player);
                        return 1;
                    }))
                .then(Commands.literal("stop")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        ClaudeEntity.activeFor(player).ifPresent(g -> {
                            ClaudeLife.stopAll(g);
                        });
                        gray(player, "claude stopped what he was doing");
                        return 1;
                    }))
                .then(Commands.literal("where")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        var found = ClaudeEntity.activeFor(player);
                        if (found.isEmpty()) {
                            gray(player, "claude is not in the world near you (try /claude summon)");
                            return 1;
                        }
                        ClaudeEntity g = found.get();
                        gray(player, "claude at " + g.blockPosition().toShortString() + " (" + (int) g.distanceTo(player) + " blocks), "
                                + g.skillQueue.size() + " plan steps, " + g.tasks.size() + " actions queued"
                                + (g.goal.isBlank() ? "" : ", goal: " + g.goal));
                        gray(player, "inventory: " + g.inventory.summary());
                        if (!g.prefs.isEmpty()) gray(player, "standing instructions: " + g.prefs);
                        var base = PlayerProfile.baseOrigin(player);
                        gray(player, "his place: " + (base == null ? "not started" : base.toShortString()));
                        return 1;
                    }))
                .then(Commands.literal("head") // (which head has him, changed while he plays: Mind.leads is read each tick)
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("mind").executes(ctx -> head(ctx.getSource(), "mind")))
                    .then(Commands.literal("legacy").executes(ctx -> head(ctx.getSource(), "legacy"))))
                .then(Commands.literal("mind") // (the API or a session, changed while he plays: Mind.session is read each tick)
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.literal("api").executes(ctx -> mind(ctx.getSource(), "api")))
                    .then(Commands.literal("session").executes(ctx -> mind(ctx.getSource(), "session"))))
                .then(Commands.literal("lag") // (what fills the ticks: a minute of it, in the log)
                    .requires(src -> src.hasPermission(2))
                    .executes(ctx -> {
                        boolean on = com.claudemod.LagWatch.sample(60);
                        ctx.getSource().sendSuccess(() -> Component.literal(on ? "watching the server thread for a minute, then it's in the log" : "one is at it already").withStyle(ChatFormatting.GRAY), false);
                        return on ? 1 : 0;
                    }))
                .then(Commands.literal("context")
                    .requires(src -> src.hasPermission(2))
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        for (String line : PlayerContext.buildPromptBlock(player).split("\n")) gray(player, line);
                        return 1;
                    }))
        );
    }

    private static int head(CommandSourceStack src, String which) {
        com.claudemod.Config.HEAD.set(which); com.claudemod.Config.HEAD.save();
        boolean on = which.equals("legacy") || com.claudemod.mind.Mind.leads(); // (the new one needs the key and enableLlm)
        src.sendSuccess(() -> Component.literal("claude's head: " + which + (on ? "" : ", but it has no key to think with: the old one still has him")).withStyle(ChatFormatting.GRAY), true);
        return 1;
    }

    private static int mind(CommandSourceStack src, String which) {
        com.claudemod.Config.MIND.set(which); com.claudemod.Config.MIND.save();
        src.sendSuccess(() -> Component.literal("claude's mind: " + which + (com.claudemod.mind.Mind.leads() ? "" : ", once his head is mind")).withStyle(ChatFormatting.GRAY), true);
        return 1;
    }

    private static void gray(ServerPlayer player, String text) {
        player.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.GRAY));
    }
}
