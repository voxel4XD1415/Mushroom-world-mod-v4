package ru.mushroomworld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;

/** Большой водяной вулкан: озеро в кратере, ручьи по склонам, гейзер. */
public class WaterVolcanoFeature extends Feature<NoneFeatureConfiguration> {
    private static final int CRATER = 4;

    public WaterVolcanoFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = context.origin();
        int radius = 13 + random.nextInt(3);
        int height = 16 + random.nextInt(6);
        if (base.getY() + height + 6 >= level.getMaxBuildHeight()) return false;
        if (!solid(level, base.below())) return false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!solid(level, base.below().relative(side, 6))) return false;
        }

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > radius) continue;
                double t = Mth.clamp((d - (CRATER + 1)) / (radius - CRATER - 1), 0.0, 1.0);
                int top = (int) Math.round(height * Math.pow(1 - t, 1.4));
                boolean crater = d <= CRATER;
                for (int y = -4; y <= (crater ? height - 6 : top); y++) {
                    setBlock(level, base.offset(x, y, z), rock(random));
                }
                if (crater) {
                    for (int y = height - 5; y < height; y++) {
                        setBlock(level, base.offset(x, y, z), Blocks.WATER.defaultBlockState());
                    }
                    for (int y = height; y <= height + 4; y++) {
                        setBlock(level, base.offset(x, y, z), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // четыре ручья через край кратера
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos spout = base.above(height - 1).relative(side, CRATER + 1);
            setBlock(level, spout, Blocks.WATER.defaultBlockState());
            setBlock(level, spout.above(), Blocks.AIR.defaultBlockState());
            level.scheduleTick(spout, Fluids.WATER, 5);
        }

        BlockPos vent = base.above(height - 6);
        setBlock(level, vent, MushroomWorld.FOUNTAIN.defaultBlockState());
        level.scheduleTick(vent, MushroomWorld.FOUNTAIN, 60);
        return true;
    }

    private static boolean solid(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).isSolidRender(level, pos);
    }

    private static BlockState rock(RandomSource random) {
        int n = random.nextInt(20);
        if (n < 11) return Blocks.STONE.defaultBlockState();
        if (n < 15) return Blocks.ANDESITE.defaultBlockState();
        if (n < 19) return Blocks.PRISMARINE.defaultBlockState();
        return Blocks.SEA_LANTERN.defaultBlockState();
    }
}
