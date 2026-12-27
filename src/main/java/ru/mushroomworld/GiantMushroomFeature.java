package ru.mushroomworld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Гриб-башня: 15 этажей, лестница внутри, комната в шляпке. */
public class GiantMushroomFeature extends Feature<NoneFeatureConfiguration> {
    private static final int FLOORS = 15;
    private static final int FLOOR_HEIGHT = 4;
    private static final int CAP_HEIGHT = 7;

    public GiantMushroomFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = context.origin();
        int height = FLOORS * FLOOR_HEIGHT;
        if (base.getY() + height + CAP_HEIGHT + 2 >= level.getMaxBuildHeight()) return false;

        BlockState ground = level.getBlockState(base.below());
        if (!ground.is(BlockTags.DIRT)) return false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos p = base.below().relative(side, 3);
            if (!level.getBlockState(p).isSolidRender(level, p)) return false;
        }

        BlockState stem = Blocks.MUSHROOM_STEM.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState light = Blocks.SHROOMLIGHT.defaultBlockState();
        boolean red = random.nextBoolean();
        BlockState cap = (red ? Blocks.RED_MUSHROOM_BLOCK : Blocks.BROWN_MUSHROOM_BLOCK).defaultBlockState();

        // ствол с этажами, окнами и входом
        for (int y = -4; y < height; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    int d = x * x + z * z;
                    if (d > 12) continue;
                    BlockPos p = base.offset(x, y, z);
                    if (y < 0) {
                        if (level.isEmptyBlock(p)) setBlock(level, p, stem);
                    } else if (d > 6) {
                        boolean door = y < 3 && z > 0 && Math.abs(x) <= 1;
                        boolean window = y % FLOOR_HEIGHT == 1
                                && ((x == 0 && z == 3) || (z == 0 && Math.abs(x) == 3));
                        setBlock(level, p, door ? air : window ? Blocks.GLASS.defaultBlockState() : stem);
                    } else {
                        boolean floor = y % FLOOR_HEIGHT == FLOOR_HEIGHT - 1;
                        setBlock(level, p, floor ? (x == 0 && z == 2 ? light : stem) : air);
                    }
                }
            }
        }

        // шляпка-купол
        int radius = 10 + random.nextInt(2);
        BlockPos top = base.above(height);
        for (int y = 0; y <= CAP_HEIGHT; y++) {
            double r = capRadius(radius, y);
            double inner = Math.min(capRadius(radius, y + 1), r) - 1.2;
            int size = (int) r;
            for (int x = -size; x <= size; x++) {
                for (int z = -size; z <= size; z++) {
                    int d = x * x + z * z;
                    if (d > r * r) continue;
                    boolean shell = y == 0 || y == CAP_HEIGHT || d > inner * inner;
                    BlockPos p = top.offset(x, y, z);
                    if (!shell || !level.isEmptyBlock(p)) continue;
                    BlockState block = cap;
                    if (y == 0 && d > (r - 2) * (r - 2) && random.nextInt(6) == 0) block = light;
                    else if (y > 0 && random.nextInt(12) == 0) block = red ? stem : light;
                    setBlock(level, p, block);
                }
            }
        }

        // лестница от земли до крыши
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
        for (int y = 0; y <= height + CAP_HEIGHT; y++) {
            if (y > height) setBlock(level, base.offset(0, y, -3), stem);
            setBlock(level, base.offset(0, y, -2), ladder);
        }

        // сундуки: 9 этаж, 13 этаж и зал в шляпке
        chest(level, random, base.offset(-2, 32, 0), Direction.EAST, "chests/tower");
        chest(level, random, base.offset(2, 48, 0), Direction.WEST, "chests/tower");
        chest(level, random, top.offset(-2, 1, 0), Direction.EAST, "chests/treasure");
        return true;
    }

    private void chest(WorldGenLevel level, RandomSource random, BlockPos pos, Direction facing, String table) {
        setBlock(level, pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
        RandomizableContainerBlockEntity.setLootTable(level, random, pos, MushroomWorld.id(table));
    }

    private static double capRadius(int radius, int y) {
        double t = y / (CAP_HEIGHT + 1.0);
        return radius * Math.sqrt(Math.max(0, 1 - t * t));
    }
}
