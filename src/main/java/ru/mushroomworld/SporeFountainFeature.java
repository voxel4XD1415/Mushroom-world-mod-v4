package ru.mushroomworld;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SporeFountainFeature extends Feature<NoneFeatureConfiguration> {
    public SporeFountainFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos ground = context.origin().below();
        if (!level.isEmptyBlock(context.origin()) || !level.getBlockState(ground).is(BlockTags.DIRT)) return false;
        setBlock(level, ground, MushroomWorld.FOUNTAIN.defaultBlockState());
        level.scheduleTick(ground, MushroomWorld.FOUNTAIN, 40 + context.random().nextInt(100));
        return true;
    }
}
