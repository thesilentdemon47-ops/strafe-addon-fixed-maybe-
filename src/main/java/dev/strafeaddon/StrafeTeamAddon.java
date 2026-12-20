package dev.strafeaddon;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.strafeai.bot.BotPlayer;
import dev.strafeai.bot.Teams;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class StrafeTeamAddon implements ModInitializer {
    private static final List<SpawnJob> JOBS = new ArrayList<>();

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("strafeaddon")
                .then(CommandManager.literal("massspawn")
                    .then(CommandManager.argument("count", IntegerArgumentType.integer(1, 500))
                        .then(CommandManager.argument("team", StringArgumentType.word())
                            .executes(ctx -> startSpawn(ctx.getSource(),
                                IntegerArgumentType.getInteger(ctx, "count"),
                                StringArgumentType.getString(ctx, "team"))))))));

        ServerTickEvents.END_SERVER_TICK.register(StrafeTeamAddon::tickJobs);
    }

    private static int startSpawn(ServerCommandSource source, int count, String team) {
        MinecraftServer server = source.getServer();
        Set<UUID> before = new HashSet<>();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player instanceof BotPlayer) before.add(player.getUuid());
        }

        // Delegate spawning to StrafeAI itself so its normal bot creation logic is preserved.
        try {
            server.getCommandManager().getDispatcher().execute("strafe mass_spawn " + count, source);
        } catch (CommandSyntaxException e) {
            source.sendError(net.minecraft.text.Text.literal(
                "StrafeAI could not spawn the bots: " + e.getMessage()));
            return 0;
        }
        JOBS.add(new SpawnJob(server, before, team.toLowerCase(java.util.Locale.ROOT), count, 400));
        source.sendFeedback(() -> net.minecraft.text.Text.literal(
            "StrafeAI spawn requested: " + count + " bot(s). Assigning new bots to team '" + team + "'."), false);
        return count;
    }

    private static void tickJobs(MinecraftServer server) {
        Iterator<SpawnJob> iterator = JOBS.iterator();
        while (iterator.hasNext()) {
            SpawnJob job = iterator.next();
            if (job.server != server) continue;

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (player instanceof BotPlayer && !job.before.contains(player.getUuid())
                        && job.assigned.add(player.getUuid())) {
                    Teams.set(player.getUuid(), job.team);
                }
            }

            job.ticksLeft--;
            if (job.assigned.size() >= job.requested || job.ticksLeft <= 0) {
                int assigned = job.assigned.size();
                server.sendMessage(net.minecraft.text.Text.literal(
                    "[StrafeTeamAddon] Assigned " + assigned + "/" + job.requested
                        + " newly spawned bot(s) to team '" + job.team + "'."));
                iterator.remove();
            }
        }
    }

    private static final class SpawnJob {
        final MinecraftServer server;
        final Set<UUID> before;
        final String team;
        final int requested;
        final Set<UUID> assigned = new HashSet<>();
        int ticksLeft;

        SpawnJob(MinecraftServer server, Set<UUID> before, String team, int requested, int ticksLeft) {
            this.server = server;
            this.before = before;
            this.team = team;
            this.requested = requested;
            this.ticksLeft = ticksLeft;
        }
    }
}
