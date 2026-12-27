package ru.mushroomworld;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Светящийся гриб-фонарик. */
public class LanternFeature extends Feature<NoneFeatureConfiguration> {
    public LanternFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return grow(context.level(), context.origin(), context.random());
    }

    static boolean grow(WorldGenLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockState(pos.below()).isSolidRender(level, pos.below())) return false;
        int height = 1 + random.nextInt(2);
        for (int y = 0; y <= height; y++) {
            if (!level.isEmptyBlock(pos.above(y))) return false;
        }
        for (int y = 0; y < height; y++) {
            level.setBlock(pos.above(y), Blocks.MUSHROOM_STEM.defaultBlockState(), 2);
        }
        Block light = switch (random.nextInt(3)) {
            case 0 -> Blocks.PEARLESCENT_FROGLIGHT;
            case 1 -> Blocks.VERDANT_FROGLIGHT;
            default -> Blocks.OCHRE_FROGLIGHT;
        };
        level.setBlock(pos.above(height), light.defaultBlockState(), 2);
        return true;
    }
}
