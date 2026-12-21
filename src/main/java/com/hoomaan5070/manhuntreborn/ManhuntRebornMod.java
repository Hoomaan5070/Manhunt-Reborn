package com.hoomaan5070.manhuntreborn;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;

import java.util.Optional;

public final class ManhuntRebornMod implements ModInitializer {
    private static final String ROLE_OBJECTIVE = "mh.role";
    private static final String STATE_OBJECTIVE = "mh.state";
    private static final String TRACKER_MARKER = "manhunt_tracker";
    private static final String TRACKER_NAME = "Manhunt Tracker";

    private static int trackerUpdateTicks;
    private static int dimensionNoticeTicks;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
            registerLeaveCommand(dispatcher)
        );

        // Update the target often enough to feel live without rewriting every inventory every tick.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            trackerUpdateTicks++;
            dimensionNoticeTicks++;
            if (trackerUpdateTicks >= 5) {
                trackerUpdateTicks = 0;
                updateHunterTrackers(server);
            }
        });
    }

    private static void updateHunterTrackers(MinecraftServer server) {
        var scoreboard = server.getScoreboard();
        Objective roleObjective = scoreboard.getObjective(ROLE_OBJECTIVE);
        Objective stateObjective = scoreboard.getObjective(STATE_OBJECTIVE);
        if (roleObjective == null || stateObjective == null) {
            return;
        }

        ReadOnlyScoreInfo matchState = scoreboard.getPlayerScoreInfo(
            ScoreHolder.forNameOnly("#match"), stateObjective
        );
        if (matchState == null || matchState.value() != 1) {
            return;
        }

        ServerPlayer runner = null;
        for (ServerPlayer candidate : server.getPlayerList().getPlayers()) {
            if (scoreValue(server, candidate, roleObjective) == 1 && candidate.isAlive()) {
                runner = candidate;
                break;
            }
        }
        if (runner == null) {
            return;
        }

        GlobalPos target = GlobalPos.of(runner.level().dimension(), runner.blockPosition());

        for (ServerPlayer hunter : server.getPlayerList().getPlayers()) {
            if (scoreValue(server, hunter, roleObjective) != 2) {
                continue;
            }

            boolean foundTracker = false;
            for (int slot = 0; slot < hunter.getInventory().getContainerSize(); slot++) {
                ItemStack stack = hunter.getInventory().getItem(slot);
                if (isManhuntTracker(stack)) {
                    updateTrackerStack(stack, target);
                    foundTracker = true;
                }
            }
            ItemStack offhand = hunter.getItemBySlot(EquipmentSlot.OFFHAND);
            if (isManhuntTracker(offhand)) {
                updateTrackerStack(offhand, target);
                foundTracker = true;
            }

            // The datapack gives the tracker at the end of the travel sequence.
            // This guard repairs its name/target if the item was created by an older command format.
            if (!foundTracker) {
                continue;
            }

            if (!hunter.level().dimension().equals(runner.level().dimension()) && dimensionNoticeTicks >= 40) {
                hunter.sendSystemMessage(
                    Component.literal("Runner is in another dimension; compass direction is unavailable here.")
                        .withStyle(ChatFormatting.YELLOW),
                    true
                );
            }
        }

        if (dimensionNoticeTicks >= 40) {
            dimensionNoticeTicks = 0;
        }
    }

    private static int scoreValue(MinecraftServer server, ServerPlayer player, Objective objective) {
        ReadOnlyScoreInfo score = server.getScoreboard().getPlayerScoreInfo(player, objective);
        return score == null ? 0 : score.value();
    }

    private static boolean isManhuntTracker(ItemStack stack) {
        if (!stack.is(Items.COMPASS)) {
            return false;
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData != null && customData.copyTag().getBooleanOr(TRACKER_MARKER, false);
    }

    private static void updateTrackerStack(ItemStack stack, GlobalPos target) {
        stack.set(
            DataComponents.LODESTONE_TRACKER,
            new LodestoneTracker(Optional.of(target), false)
        );
        stack.set(
            DataComponents.CUSTOM_NAME,
            Component.literal(TRACKER_NAME)
                .withStyle(ChatFormatting.GOLD)
                .withStyle(style -> style.withItalic(false))
        );
    }

    private static void registerLeaveCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("leave").executes(context -> {
            // No permission requirement: every player can use /leave.
            ServerPlayer player = context.getSource().getPlayerOrException();
            MinecraftServer server = player.level().getServer();

            // Run vanilla spawnpoint as the server so beds/previous spawn points are overridden.
            String playerName = player.getGameProfile().name();
            server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack(),
                "spawnpoint " + playerName + " 8 248 9"
            );

            // The player respawns at the lobby spawn after dying.
            player.kill(player.level());
            return 1;
        }));
    }
}
