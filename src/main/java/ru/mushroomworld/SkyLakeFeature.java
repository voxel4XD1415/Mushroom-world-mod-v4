package ru.mushroomworld;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Озеро на острове. Создаётся только там, где вода не выльется. */
public class SkyLakeFeature extends Feature<NoneFeatureConfiguration> {
    public SkyLakeFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos center = context.origin().below();
        int radius = 3 + context.random().nextInt(3);
        int outer = radius + 1;

        for (int x = -outer; x <= outer; x++) {
            for (int z = -outer; z <= outer; z++) {
                int d = x * x + z * z;
                if (d > outer * outer) continue;
                for (int y = -depth(d, radius) - 1; y <= 0; y++) {
                    BlockPos p = center.offset(x, y, z);
                    if (!level.getBlockState(p).isSolidRender(level, p)) return false;
                }
            }
        }

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                int d = x * x + z * z;
                if (d > radius * radius) continue;
                for (int y = -depth(d, radius) + 1; y <= 0; y++) {
                    setBlock(level, center.offset(x, y, z), Blocks.WATER.defaultBlockState());
                }
                for (int y = 1; y <= 3; y++) {
                    setBlock(level, center.offset(x, y, z), Blocks.AIR.defaultBlockState());
                }
                if (context.random().nextInt(10) == 0) {
                    setBlock(level, center.offset(x, 1, z), Blocks.LILY_PAD.defaultBlockState());
                }
            }
        }

        // фонарики вокруг озера
        for (int i = 0; i < 2; i++) {
            double angle = context.random().nextDouble() * Math.PI * 2;
            int x = (int) Math.round(Math.cos(angle) * outer);
            int z = (int) Math.round(Math.sin(angle) * outer);
            LanternFeature.grow(level, center.offset(x, 1, z), context.random());
        }
        return true;
    }

    private static int depth(int distanceSq, int radius) {
        return Math.max(1, Math.round(3f * (1f - (float) distanceSq / (radius * radius))));
    }
}
