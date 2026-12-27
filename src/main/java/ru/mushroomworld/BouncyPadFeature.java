package ru.mushroomworld;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Площадка 3x3 из батутов на земле. */
public class BouncyPadFeature extends Feature<NoneFeatureConfiguration> {
    public BouncyPadFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos p = origin.offset(x, 0, z);
                if (!level.isEmptyBlock(p) || !level.getBlockState(p.below()).isSolidRender(level, p.below())) return false;
            }
        }
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                setBlock(level, origin.offset(x, 0, z), MushroomWorld.BOUNCY.defaultBlockState());
            }
        }
        return true;
    }
}
