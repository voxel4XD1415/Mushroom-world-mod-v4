package ru.mushroomworld;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SpreadingSnowyDirtBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/** Ускоряет рост растений в грибном мире. */
public class FastGrowth {
    private static final int SPEED = 10;  // во сколько раз быстрее
    private static final int RADIUS = 6; // чанков вокруг игрока

    public static void tick(ServerLevel level) {
        if (level.dimension() != MushroomWorld.SKY) return; // удали строку, чтобы ускорить во всех мирах
        int extra = level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING) * (SPEED - 1);
        if (extra <= 0) return;

        Set<ChunkPos> chunks = new HashSet<>();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            ChunkPos center = player.chunkPosition();
            for (int x = -RADIUS; x <= RADIUS; x++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    chunks.add(new ChunkPos(center.x + x, center.z + z));
                }
            }
        }

        RandomSource random = level.getRandom();
        for (ChunkPos pos : chunks) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
            if (chunk == null) continue;
            LevelChunkSection[] sections = chunk.getSections();
            for (int i = 0; i < sections.length; i++) {
                LevelChunkSection section = sections[i];
                if (!section.isRandomlyTicking()) continue;
                int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
                for (int n = 0; n < extra; n++) {
                    int x = random.nextInt(16);
                    int y = random.nextInt(16);
                    int z = random.nextInt(16);
                    BlockState state = section.getBlockState(x, y, z);
                    if (state.isRandomlyTicking() && isPlant(state.getBlock())) {
                        BlockPos at = new BlockPos(pos.getMinBlockX() + x, baseY + y, pos.getMinBlockZ() + z);
                        state.randomTick(level, at, random);
                    }
                }
            }
        }
    }

    private static boolean isPlant(Block block) {
        if (block instanceof SpreadingSnowyDirtBlock) return false;
        return block instanceof BonemealableBlock || block instanceof SugarCaneBlock
                || block instanceof CactusBlock || block instanceof NetherWartBlock
                || block instanceof VineBlock || block instanceof ChorusFlowerBlock;
    }
}
