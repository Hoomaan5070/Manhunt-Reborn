package com.hoomaan5070.manhuntreborn;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class ManhuntRebornMod implements ModInitializer {

    private static final String ROLE_OBJECTIVE = "mh.role";
    private static final String STATE_OBJECTIVE = "mh.state";
    private static final String SETUP_OBJECTIVE = "mh.setup";

    private static final String ACTIVE_TAG = "manhunt.active";
    private static final String LOBBY_TAG = "manhunt.lobby";
    private static final String ALIVE_TAG = "manhunt.alive";

    private static final String TRACKER_MARKER = "manhunt_tracker";
    private static final String TRACKER_NAME = "Manhunt Tracker";

    private static final int LOBBY_X = 8;
    private static final int LOBBY_Y = 248;
    private static final int LOBBY_Z = 9;

    private static final int START_CENTER_X = 14;
    private static final int START_CENTER_Z = 10;
    private static final double START_MIN_RADIUS = 20.0;

    private static final double[] SPAWN_RADIUS_STAGES = {
            100.0, 150.0, 200.0, 300.0, 500.0, 1000.0
    };

    private static final int SPAWN_ATTEMPTS_PER_PLAYER = 256;
    private static final double MIN_PLAYER_SEPARATION = 8.0;
    private static final int JOIN_SETUP_DELAY = 20;

    private static final java.util.Map<UUID, Integer> PENDING_JOIN_SETUP =
            new ConcurrentHashMap<>();

    private static int trackerUpdateTicks;
    private static int dimensionNoticeTicks;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> registerCommands(dispatcher)
        );

        registerPlayerEvents();

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            processPendingJoinSetups(server);
            updateAliveTags(server);

            trackerUpdateTicks++;
            dimensionNoticeTicks++;

            if (trackerUpdateTicks >= 5) {
                trackerUpdateTicks = 0;
                updateHunterTrackers(server);
            }
        });
    }

    // -------------------------------------------------------------------------
    // Player lifecycle
    // -------------------------------------------------------------------------

    private static void registerPlayerEvents() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();

            player.removeTag(ACTIVE_TAG);
            player.removeTag(ALIVE_TAG);
            player.removeTag(LOBBY_TAG);

            PENDING_JOIN_SETUP.put(player.getUUID(), JOIN_SETUP_DELAY);
        });

        // Disconnect callbacks may originate from a network thread. Run all
        // scoreboard, tag and datapack changes on the server thread.
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            PENDING_JOIN_SETUP.remove(player.getUUID());
            server.execute(() -> handleDisconnect(server, player));
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!(entity instanceof ServerPlayer player)) {
                return;
            }

            MinecraftServer server = player.level().getServer();
            if (server == null) {
                return;
            }

            player.removeTag(ACTIVE_TAG);
            player.removeTag(ALIVE_TAG);

            int role = roleOf(server, player);
            int state = matchState(server);

            if (role == 1 && (state == 1 || state == 2)) {
                run(server, "function manhunt_reborn:runner_killed");
            }
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                handleRespawn(newPlayer)
        );
    }

    private static void handleDisconnect(
            MinecraftServer server,
            ServerPlayer player
    ) {
        player.removeTag(ACTIVE_TAG);
        player.removeTag(ALIVE_TAG);

        int role = roleOf(server, player);
        int state = matchState(server);

        if (role == 1 && (state == 1 || state == 2)) {
            run(server, "function manhunt_reborn:runner_killed");
        } else if (role == 2
                && (state == 1 || state == 2)
                && !hasOtherLivingHunter(server, player)) {
            run(server, "function manhunt_reborn:hunters_left");
        }
    }

    private static void processPendingJoinSetups(MinecraftServer server) {
        for (var entry : new ArrayList<>(PENDING_JOIN_SETUP.entrySet())) {
            UUID uuid = entry.getKey();
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);

            if (player == null) {
                continue;
            }

            int remainingTicks = entry.getValue();
            if (remainingTicks > 1) {
                PENDING_JOIN_SETUP.replace(uuid, remainingTicks, remainingTicks - 1);
                continue;
            }

            if (!PENDING_JOIN_SETUP.remove(uuid, remainingTicks)) {
                continue;
            }

            if (isActive(player)) {
                applyLobbyState(server, player);
            }
        }
    }

    private static void updateAliveTags(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean eligible = isActive(player)
                    && !PENDING_JOIN_SETUP.containsKey(player.getUUID());

            if (eligible) {
                player.addTag(ALIVE_TAG);
            } else {
                player.removeTag(ALIVE_TAG);
            }
        }
    }

    private static void handleRespawn(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return;
        }

        int role = roleOf(server, player);
        int state = matchState(server);

        if (state == 0 || state == 3 || role == 0 || role == 1) {
            applyLobbyState(server, player);
            return;
        }

        if (role == 2 && (state == 1 || state == 2)) {
            player.addTag(ACTIVE_TAG);
            player.removeTag(LOBBY_TAG);
            player.addTag(ALIVE_TAG);

            runAs(server, player, "gamemode survival @s");

            if (state == 1) {
                runAs(server, player, "function manhunt_reborn:give_compass");
            }
        }
    }

    // -------------------------------------------------------------------------
    // Commands
    // -------------------------------------------------------------------------

    private static void registerCommands(
            CommandDispatcher<CommandSourceStack> dispatcher
    ) {
        dispatcher.register(
                Commands.literal("manhunt_lobby_spawn")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            applyLobbyState(context.getSource().getServer(), player);
                            return 1;
                        })
        );

        dispatcher.register(
                Commands.literal("manhunt_start_teleport")
                        .executes(context -> {
                            if (context.getSource().getEntity() != null) {
                                return 0;
                            }
                            return teleportActivePlayersToMatch(
                                    context.getSource().getServer()
                            ) ? 1 : 0;
                        })
        );

        dispatcher.register(
                Commands.literal("manhunt_assign_random_runner")
                        .executes(context -> {
                            if (context.getSource().getEntity() != null) {
                                return 0;
                            }
                            return assignRandomRunner(
                                    context.getSource().getServer()
                            ) ? 1 : 0;
                        })
        );

        dispatcher.register(
                Commands.literal("leave")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            handleLeave(context.getSource().getServer(), player);
                            return 1;
                        })
        );
    }

    private static void handleLeave(
            MinecraftServer server,
            ServerPlayer player
    ) {
        int role = roleOf(server, player);
        int state = matchState(server);

        if (role == 1 && (state == 1 || state == 2)) {
            run(server, "function manhunt_reborn:runner_killed");
        } else if (role == 2
                && (state == 1 || state == 2)
                && !hasOtherLivingHunter(server, player)) {
            run(server, "function manhunt_reborn:hunters_left");
        }

        applyLobbyState(server, player);
    }

    // -------------------------------------------------------------------------
    // One authoritative lobby transition
    // -------------------------------------------------------------------------

    private static void applyLobbyState(
            MinecraftServer server,
            ServerPlayer player
    ) {
        if (server == null || player == null || player.isRemoved()) {
            return;
        }

        setRole(server, player, 0);

        player.removeTag(ACTIVE_TAG);
        player.addTag(LOBBY_TAG);

        ServerLevel overworld = server.overworld();
        player.teleportTo(
                overworld,
                LOBBY_X + 0.5,
                LOBBY_Y,
                LOBBY_Z + 0.5,
                Set.of(),
                0.0F,
                0.0F,
                false
        );

        runAs(
                server,
                player,
                "spawnpoint @s " + LOBBY_X + " " + LOBBY_Y + " " + LOBBY_Z
        );

        // Clear all normal inventory slots, armor and offhand. No death is used.
        runAs(server, player, "clear @s");

        runAs(server, player, "gamemode adventure @s");
        runAs(server, player, "effect clear @s");
        runAs(server, player,
                "effect give @s minecraft:regeneration infinite 255 true");
        runAs(server, player,
                "effect give @s minecraft:resistance infinite 255 true");

        if (isActive(player)) {
            player.addTag(ALIVE_TAG);
        } else {
            player.removeTag(ALIVE_TAG);
        }
    }

    // -------------------------------------------------------------------------
    // Runner selection
    // -------------------------------------------------------------------------

    private static boolean assignRandomRunner(MinecraftServer server) {
        if (matchState(server) != 0) {
            tellAll(server,
                    "[Manhunt] Reset the match before assigning new roles.",
                    ChatFormatting.RED);
            return false;
        }

        Objective setupObjective = server.getScoreboard().getObjective(SETUP_OBJECTIVE);
        if (setupObjective == null) {
            tellAll(server,
                    "[Manhunt] Role setup is not initialized.",
                    ChatFormatting.RED);
            return false;
        }

        ReadOnlyScoreInfo setupScore = server.getScoreboard().getPlayerScoreInfo(
                ScoreHolder.forNameOnly("#match"),
                setupObjective
        );

        // RANDOM RUNNER is deliberately silent until ASSIGN ALL HUNTER succeeds.
        if (setupScore == null || setupScore.value() != 1) {
            return false;
        }

        List<ServerPlayer> hunters = server.getPlayerList().getPlayers().stream()
                .filter(ManhuntRebornMod::isActive)
                .filter(player -> roleOf(server, player) == 2)
                .toList();

        boolean runnerAlreadySelected = server.getPlayerList().getPlayers().stream()
                .filter(ManhuntRebornMod::isActive)
                .anyMatch(player -> roleOf(server, player) == 1);

        if (runnerAlreadySelected) {
            tellAll(server,
                    "[Manhunt] A Runner has already been selected. Use FULL RESET to choose again.",
                    ChatFormatting.RED);
            return false;
        }

        // At least two Hunters are needed so one can become Runner and one remain Hunter.
        if (hunters.size() < 2) {
            return false;
        }

        for (ServerPlayer hunter : hunters) {
            runAs(server, hunter, "clear @s minecraft:compass");
        }

        ServerPlayer runner = hunters.get(
                ThreadLocalRandom.current().nextInt(hunters.size())
        );

        setRole(server, runner, 1);
        run(server, "scoreboard players set #match " + SETUP_OBJECTIVE + " 2");

        String runnerName = runner.getGameProfile().name();

        run(server, "title @a[tag=" + ACTIVE_TAG + "] clear");
        run(server, "title @a[tag=" + ACTIVE_TAG + "] times 10 60 20");

        runAs(server, runner,
                "title @s title {\"text\":\"RUNNER\",\"color\":\"green\",\"bold\":true}");
        runAs(server, runner,
                "title @s subtitle {\"text\":\"KILL THE ENDER DRAGON\",\"color\":\"white\"}");

        String hunterSubtitle =
                "title @s subtitle [{\"text\":\"KILL \",\"color\":\"white\"},"
                        + "{\"text\":\"" + runnerName
                        + "\",\"color\":\"yellow\",\"bold\":true},"
                        + "{\"text\":\"!\",\"color\":\"white\"}]";

        for (ServerPlayer hunter : hunters) {
            if (hunter == runner) {
                continue;
            }

            runAs(server, hunter,
                    "title @s title {\"text\":\"HUNTER\",\"color\":\"red\",\"bold\":true}");
            runAs(server, hunter, hunterSubtitle);
        }

        tellAll(server,
                "[Manhunt] " + runnerName + " has been selected as the Runner.",
                ChatFormatting.GREEN);

        return true;
    }

    // -------------------------------------------------------------------------
    // Match teleport and safe spawn search
    // -------------------------------------------------------------------------

    private static boolean teleportActivePlayersToMatch(MinecraftServer server) {
        if (matchState(server) != 2) {
            return false;
        }

        Objective roleObjective = server.getScoreboard().getObjective(ROLE_OBJECTIVE);
        if (roleObjective == null) {
            return false;
        }

        List<ServerPlayer> participants = server.getPlayerList().getPlayers().stream()
                .filter(ManhuntRebornMod::isActive)
                .filter(player -> {
                    int role = scoreValue(server, player, roleObjective);
                    return role == 1 || role == 2;
                })
                .toList();

        boolean hasRunner = participants.stream()
                .anyMatch(player -> scoreValue(server, player, roleObjective) == 1);
        boolean hasHunter = participants.stream()
                .anyMatch(player -> scoreValue(server, player, roleObjective) == 2);

        if (participants.size() < 2 || !hasRunner || !hasHunter) {
            tellAll(server,
                    "[Manhunt] The match needs one Runner and at least one Hunter.",
                    ChatFormatting.RED);
            return false;
        }

        ServerLevel level = server.overworld();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        List<BlockPos> chosenPositions = null;
        double successfulRadius = 0.0;

        for (double maxRadius : SPAWN_RADIUS_STAGES) {
            List<BlockPos> stagePositions = new ArrayList<>();
            boolean stageSucceeded = true;

            for (int i = 0; i < participants.size(); i++) {
                BlockPos safe = findSafeMatchPosition(
                        level,
                        random,
                        stagePositions,
                        maxRadius
                );

                if (safe == null) {
                    stageSucceeded = false;
                    break;
                }
                stagePositions.add(safe);
            }

            if (stageSucceeded) {
                chosenPositions = stagePositions;
                successfulRadius = maxRadius;
                break;
            }
        }

        if (chosenPositions == null) {
            abortMatch(server, participants);
            return false;
        }

        if (successfulRadius > 100.0) {
            tellAll(server,
                    "[Manhunt] Safe spawn search expanded to "
                            + (int) successfulRadius + " blocks.",
                    ChatFormatting.YELLOW);
        }

        for (int i = 0; i < participants.size(); i++) {
            ServerPlayer player = participants.get(i);
            BlockPos pos = chosenPositions.get(i);
            float yaw = (float) (random.nextDouble() * 360.0 - 180.0);

            player.teleportTo(
                    level,
                    pos.getX() + 0.5,
                    pos.getY(),
                    pos.getZ() + 0.5,
                    Set.of(),
                    yaw,
                    player.getXRot(),
                    false
            );

            player.removeTag(LOBBY_TAG);
            player.addTag(ACTIVE_TAG);
        }

        return true;
    }

    private static void abortMatch(
            MinecraftServer server,
            List<ServerPlayer> participants
    ) {
        tellAll(server,
                "[Manhunt] No safe spawn positions found within 1000 blocks. Match aborted.",
                ChatFormatting.RED);

        run(server, "scoreboard players set #match " + STATE_OBJECTIVE + " 0");
        run(server, "scoreboard players set #match " + SETUP_OBJECTIVE + " 0");
        run(server, "scoreboard players set #travel mh.travel 0");
        run(server, "scoreboard players set #teleport_success mh.travel 0");

        for (ServerPlayer player : participants) {
            applyLobbyState(server, player);
        }
    }

    private static BlockPos findSafeMatchPosition(
            ServerLevel level,
            ThreadLocalRandom random,
            List<BlockPos> alreadyChosen,
            double maxRadius
    ) {
        for (int attempt = 0; attempt < SPAWN_ATTEMPTS_PER_PLAYER; attempt++) {
            double radius = Math.sqrt(random.nextDouble(
                    START_MIN_RADIUS * START_MIN_RADIUS,
                    maxRadius * maxRadius
            ));

            double angle = random.nextDouble(0.0, Math.PI * 2.0);
            int x = (int) Math.floor(
                    START_CENTER_X + 0.5 + Math.cos(angle) * radius
            );
            int z = (int) Math.floor(
                    START_CENTER_Z + 0.5 + Math.sin(angle) * radius
            );

            double distance = Math.hypot(
                    (x + 0.5) - (START_CENTER_X + 0.5),
                    (z + 0.5) - (START_CENTER_Z + 0.5)
            );

            if (distance < START_MIN_RADIUS || distance > maxRadius) {
                continue;
            }

            int y = level.getHeight(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    x,
                    z
            );

            if (y <= level.getMinY() || !level.isInsideBuildHeight(y + 1)) {
                continue;
            }

            BlockPos groundPos = new BlockPos(x, y - 1, z);
            BlockPos feetPos = new BlockPos(x, y, z);
            BlockPos headPos = new BlockPos(x, y + 1, z);

            var ground = level.getBlockState(groundPos);
            var feet = level.getBlockState(feetPos);
            var head = level.getBlockState(headPos);

            if (!level.getWorldBorder().isWithinBounds(feetPos)
                    || !ground.isFaceSturdy(level, groundPos, Direction.UP)
                    || !level.getFluidState(groundPos).isEmpty()
                    || !feet.isAir()
                    || !head.isAir()
                    || !level.getFluidState(feetPos).isEmpty()
                    || !level.getFluidState(headPos).isEmpty()
                    || ground.is(Blocks.MAGMA_BLOCK)
                    || ground.is(Blocks.CACTUS)
                    || ground.is(Blocks.CAMPFIRE)
                    || ground.is(Blocks.SOUL_CAMPFIRE)
                    || ground.is(Blocks.POWDER_SNOW)
                    || ground.is(Blocks.FIRE)
                    || ground.is(Blocks.SOUL_FIRE)
                    || ground.is(Blocks.WITHER_ROSE)
                    || ground.is(Blocks.SWEET_BERRY_BUSH)) {
                continue;
            }

            boolean tooClose = alreadyChosen.stream().anyMatch(other ->
                    Math.hypot(other.getX() - x, other.getZ() - z)
                            < MIN_PLAYER_SEPARATION
            );

            if (!tooClose) {
                return feetPos;
            }
        }

        return null;
    }

    // -------------------------------------------------------------------------
    // Tracker
    // -------------------------------------------------------------------------

    private static void updateHunterTrackers(MinecraftServer server) {
        Objective roleObjective = server.getScoreboard().getObjective(ROLE_OBJECTIVE);
        if (roleObjective == null || matchState(server) != 1) {
            dimensionNoticeTicks = 0;
            return;
        }

        ServerPlayer runner = null;
        for (ServerPlayer candidate : server.getPlayerList().getPlayers()) {
            if (isActive(candidate)
                    && scoreValue(server, candidate, roleObjective) == 1) {
                runner = candidate;
                break;
            }
        }

        if (runner == null) {
            dimensionNoticeTicks = 0;
            return;
        }

        GlobalPos target = GlobalPos.of(
                runner.level().dimension(),
                runner.blockPosition()
        );

        for (ServerPlayer hunter : server.getPlayerList().getPlayers()) {
            if (!isActive(hunter)
                    || scoreValue(server, hunter, roleObjective) != 2) {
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

            if (foundTracker
                    && !hunter.level().dimension().equals(runner.level().dimension())
                    && dimensionNoticeTicks >= 40) {
                hunter.sendSystemMessage(Component.literal(
                        "Runner is in another dimension; compass direction is unavailable here."
                ).withStyle(ChatFormatting.YELLOW), true);
            }
        }

        if (dimensionNoticeTicks >= 40) {
            dimensionNoticeTicks = 0;
        }
    }

    private static boolean isManhuntTracker(ItemStack stack) {
        if (stack == null || !stack.is(Items.COMPASS)) {
            return false;
        }

        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData != null
                && customData.copyTag().getBooleanOr(TRACKER_MARKER, false);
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

    // -------------------------------------------------------------------------
    // Scoreboard and command helpers
    // -------------------------------------------------------------------------

    private static int roleOf(MinecraftServer server, ServerPlayer player) {
        Objective objective = server.getScoreboard().getObjective(ROLE_OBJECTIVE);
        return objective == null ? 0 : scoreValue(server, player, objective);
    }

    private static int matchState(MinecraftServer server) {
        Objective objective = server.getScoreboard().getObjective(STATE_OBJECTIVE);
        if (objective == null) {
            return 0;
        }

        ReadOnlyScoreInfo score = server.getScoreboard().getPlayerScoreInfo(
                ScoreHolder.forNameOnly("#match"),
                objective
        );
        return score == null ? 0 : score.value();
    }

    private static int scoreValue(
            MinecraftServer server,
            ServerPlayer player,
            Objective objective
    ) {
        ReadOnlyScoreInfo score = server.getScoreboard().getPlayerScoreInfo(
                player,
                objective
        );
        return score == null ? 0 : score.value();
    }

    private static void setRole(
            MinecraftServer server,
            ServerPlayer player,
            int role
    ) {
        if (server == null || player == null || player.isRemoved()) {
            return;
        }
        runAs(server, player,
                "scoreboard players set @s " + ROLE_OBJECTIVE + " " + role);
    }

    private static boolean isActive(ServerPlayer player) {
        return player != null
                && player.isAlive()
                && !player.isRemoved()
                && !player.isSpectator();
    }

    private static boolean hasOtherLivingHunter(
            MinecraftServer server,
            ServerPlayer leavingPlayer
    ) {
        return server.getPlayerList().getPlayers().stream()
                .filter(player -> player != leavingPlayer)
                .filter(ManhuntRebornMod::isActive)
                .anyMatch(player -> roleOf(server, player) == 2);
    }

    private static void runAs(
            MinecraftServer server,
            ServerPlayer player,
            String command
    ) {
        if (server == null
                || player == null
                || player.isRemoved()
                || command == null
                || command.isBlank()) {
            return;
        }

        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack(),
                "execute as "
                        + player.getGameProfile().name()
                        + " at @s run "
                        + command
        );
    }

    private static void run(MinecraftServer server, String command) {
        if (server == null || command == null || command.isBlank()) {
            return;
        }

        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack(),
                command
        );
    }

    private static void tellAll(
            MinecraftServer server,
            String message,
            ChatFormatting color
    ) {
        if (server == null || message == null) {
            return;
        }

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(
                    Component.literal(message).withStyle(color)
            );
        }
    }
}
