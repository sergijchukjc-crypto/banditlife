package com.banditlife.world;

import com.banditlife.capability.PlayerData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

public class ArenaManager {

    public static void setupInitialLairAndTeleport(ServerPlayer player, PlayerData data) {
        if (data.isInitialized() || !(player.level() instanceof ServerLevel level)) return;

        BlockPos spawn = level.getSharedSpawnPos();
        BlockPos villagePos = level.findNearestMapStructure(StructureTags.VILLAGE, spawn, 100, false);
        BlockPos baseAnchor = (villagePos != null) ? villagePos : spawn;

        BlockPos lairCenter = baseAnchor.offset(120, 0, 120);
        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lairCenter.getX(), lairCenter.getZ());
        BlockPos lairPos = new BlockPos(lairCenter.getX(), Math.max(62, surfaceY - 8), lairCenter.getZ());

        buildLairRoom(level, lairPos);
        data.setLairPos(lairPos);
        data.setCampPos(lairPos);
        data.setInitialized(true);

        player.teleportTo(level, lairPos.getX() + 0.5, lairPos.getY() + 1, lairPos.getZ() + 0.5, 0, 0);
        player.sendSystemMessage(Component.literal("§6[Життя Бандита] §fВи прибули до свого таємного Лігва! Натисніть §e[G]§f для відкриття меню класу."));
    }

    private static void buildLairRoom(ServerLevel level, BlockPos center) {
        for (int x = -3; x <= 3; x++) {
            for (int y = 0; y <= 3; y++) {
                for (int z = -3; z <= 3; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    boolean isWall = Math.abs(x) == 3 || Math.abs(z) == 3 || y == 0 || y == 3;
                    if (isWall) {
                        level.setBlock(pos, Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        level.setBlock(center.offset(0, 1, 0), Blocks.LANTERN.defaultBlockState(), 3);
        level.setBlock(center.offset(2, 1, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
    }

    public static void teleportToLair(ServerPlayer player, PlayerData data) {
        if (data.getWantedLevel() > 0) {
            player.sendSystemMessage(Component.literal("§cНе можна телепортуватися в Лігво під час розшуку! Зніміть зірки розшуку."));
            return;
        }
        BlockPos pos = data.getLairPos();
        if (pos.equals(BlockPos.ZERO)) {
            setupInitialLairAndTeleport(player, data);
            return;
        }
        player.teleportTo(player.serverLevel(), pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.sendSystemMessage(Component.literal("§aВи повернулися в Лігво."));
    }

    public static void setCampHere(ServerPlayer player, PlayerData data) {
        data.setCampPos(player.blockPosition());
        player.sendSystemMessage(Component.literal("§eТочку Привалу встановлено на поточних координатах!"));
    }

    public static void teleportToCamp(ServerPlayer player, PlayerData data) {
        if (data.getWantedLevel() > 0) {
            player.sendSystemMessage(Component.literal("§cНе можна телепортуватися на Привал під час розшуку!"));
            return;
        }
        BlockPos pos = data.getCampPos();
        if (pos.equals(BlockPos.ZERO)) {
            player.sendSystemMessage(Component.literal("§cПривал ще не встановлено!"));
            return;
        }
        player.teleportTo(player.serverLevel(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.sendSystemMessage(Component.literal("§aВи перемістилися на Привал."));
    }
}
