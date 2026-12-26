package ru.spark108.fixes.skyblock;

import de.melanx.skyblockbuilder.SkyblockBuilder;
import de.melanx.skyblockbuilder.config.common.InventoryConfig;
import de.melanx.skyblockbuilder.config.common.WorldConfig;
import de.melanx.skyblockbuilder.data.SkyblockSavedData;
import de.melanx.skyblockbuilder.data.Team;
import de.melanx.skyblockbuilder.util.RandomUtility;
import de.melanx.skyblockbuilder.util.SkyComponents;
import de.melanx.skyblockbuilder.util.WorldUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class SafeIslandDeletion {

    private static final Map<UUID, PendingDeletion> PENDING = new HashMap<>();
    private static final int MINIMUM_UNLOAD_TICKS = 100;
    private static boolean active;
    private static boolean canUnloadDimensions;

    private SafeIslandDeletion() {}

    public static void register(boolean hasInfiniverse) {
        active = true;
        canUnloadDimensions = hasInfiniverse;
        NeoForge.EVENT_BUS.addListener(SafeIslandDeletion::onServerTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> PENDING.clear());
    }

    public static ScheduleResult schedule(ServerPlayer requester, Team team) {
        if (!active || team == null || team.isSpawn() || (WorldConfig.DimensionPerTeam.enabled && !canUnloadDimensions)) {
            return ScheduleResult.INVALID;
        }
        if (PENDING.containsKey(team.getId())) {
            return ScheduleResult.ALREADY_PENDING;
        }

        MinecraftServer server = requester.getServer();
        SkyblockSavedData data = SkyblockSavedData.get(requester.level());
        Set<UUID> members = new HashSet<>(team.getPlayers());
        Set<ResourceKey<Level>> dimensions = WorldConfig.DimensionPerTeam.enabled ? teamDimensions(team) : Set.of();
        PendingDeletion pending = new PendingDeletion(
                requester.getUUID(),
                team.getName(),
                dimensions,
                server.getTickCount() + MINIMUM_UNLOAD_TICKS
        );

        relocatePlayers(server, data, dimensions, members, true);
        data.removeAllPlayersFromTeam(team);
        PENDING.put(team.getId(), pending);

        boolean deleted = false;
        try {
            deleted = data.deleteTeam(team.getId());
            if (!deleted) return ScheduleResult.INVALID;
        } finally {
            if (!deleted) PENDING.remove(team.getId());
        }

        for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers()) {
            SkyblockBuilder.getNetwork().updateData(onlinePlayer, null);
        }
        server.getPlayerList().saveAll();
        return ScheduleResult.SCHEDULED;
    }

    public static boolean isPending(UUID teamId) {
        return PENDING.containsKey(teamId);
    }

    public static boolean shouldDeferDimensionRemoval(Team team) {
        return PENDING.containsKey(team.getId());
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        Iterator<Map.Entry<UUID, PendingDeletion>> iterator = PENDING.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, PendingDeletion> entry = iterator.next();
            PendingDeletion pending = entry.getValue();
            if (server.getTickCount() < pending.earliestTick()) {
                continue;
            }

            SkyblockSavedData data = SkyblockSavedData.get(server.overworld());
            if (relocatePlayers(server, data, pending.dimensions(), Set.of(), false) > 0 || hasLoadedChunks(server, pending.dimensions())) {
                continue;
            }

            for (ResourceKey<Level> dimension : pending.dimensions()) {
                if (server.getLevel(dimension) != null) {
                    DimensionRemoval.enqueue(dimension);
                }
            }
            iterator.remove();

            ServerPlayer requester = server.getPlayerList().getPlayer(pending.requestedBy());
            if (requester != null) {
                requester.sendSystemMessage(SkyComponents.SUCCESS_DELETE_ONE_TEAM.apply(pending.teamName()));
            }
        }
    }

    private static int relocatePlayers(MinecraftServer server, SkyblockSavedData data, Set<ResourceKey<Level>> dimensions, Set<UUID> members, boolean dropInventories) {
        Set<ServerPlayer> playersToRelocate = new HashSet<>();
        for (ServerPlayer onlinePlayer : server.getPlayerList().getPlayers()) {
            if (members.contains(onlinePlayer.getUUID()) || dimensions.contains(onlinePlayer.level().dimension())) {
                playersToRelocate.add(onlinePlayer);
            }
        }

        Team spawn = data.getSpawn();
        for (ServerPlayer onlinePlayer : playersToRelocate) {
            if (dropInventories && members.contains(onlinePlayer.getUUID()) && InventoryConfig.dropItems) {
                RandomUtility.dropInventories(onlinePlayer);
            }
            WorldUtil.teleportToIsland(onlinePlayer, spawn);
        }
        if (!playersToRelocate.isEmpty()) {
            server.getPlayerList().saveAll();
        }
        return playersToRelocate.size();
    }

    private static boolean hasLoadedChunks(MinecraftServer server, Set<ResourceKey<Level>> dimensions) {
        for (ResourceKey<Level> dimension : dimensions) {
            ServerLevel level = server.getLevel(dimension);
            if (level != null && level.getChunkSource().getLoadedChunksCount() > 0) {
                return true;
            }
        }
        return false;
    }

    private static Set<ResourceKey<Level>> teamDimensions(Team team) {
        String dimensionPrefix = team.getId().toString().replace("-", "");
        return Set.of(
                teamDimension(dimensionPrefix, "main"),
                teamDimension(dimensionPrefix, "overworld"),
                teamDimension(dimensionPrefix, "nether")
        );
    }

    private static ResourceKey<Level> teamDimension(String teamId, String suffix) {
        return ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("skyblockbuilder", teamId + "_" + suffix));
    }

    public enum ScheduleResult {
        SCHEDULED,
        ALREADY_PENDING,
        INVALID
    }

    private record PendingDeletion(UUID requestedBy, String teamName, Set<ResourceKey<Level>> dimensions, int earliestTick) {}
}
