package ru.mushroomworld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Подвесной мост через пропасть: между островами и шляпками грибов. */
public class BridgeFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MAX = 16; // дальше генератор писать не разрешает

    public BridgeFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        if (!solid(level, origin.below())) return false;
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(context.random());

        // идём до обрыва
        int edge = 0;
        int edgeY = origin.getY();
        int i = 1;
        for (; i < MAX; i++) {
            int y = top(level, origin.relative(dir, i));
            if (y < edgeY - 2) break;
            if (y > edgeY + 1) return false;
            edge = i;
            edgeY = y;
        }
        if (i >= MAX) return false;

        // ищем другой берег
        int land = -1;
        int landY = 0;
        for (i = edge + 1; i <= MAX; i++) {
            BlockPos column = origin.relative(dir, i);
            int y = top(level, column);
            int gap = i - edge - 1;
            if (gap < 4) {
                if (y >= edgeY - 2) return false;
            } else if (Math.abs(y - edgeY) <= Math.min(5, (i - edge) / 2)
                    && solid(level, new BlockPos(column.getX(), y - 1, column.getZ()))) {
                land = i;
                landY = y;
                break;
            }
            if (y > edgeY + 5) return false;
        }
        if (land < 0) return false;

        int steps = land - edge;
        BlockPos start = origin.relative(dir, edge);
        Direction side = dir.getClockWise();

        // место свободно?
        for (int k = 1; k < steps; k++) {
            int y = Math.floorDiv(halfHeight(edgeY, landY, k, steps) - 1, 2);
            for (int w = -2; w <= 2; w++) {
                for (int up = 0; up <= 3; up++) {
                    BlockPos p = start.relative(dir, k).relative(side, w);
                    if (!level.isEmptyBlock(new BlockPos(p.getX(), y + up, p.getZ()))) return false;
                }
            }
        }

        BlockState fence = Blocks.SPRUCE_FENCE.defaultBlockState();
        fence = dir.getAxis() == Direction.Axis.X
                ? fence.setValue(FenceBlock.EAST, true).setValue(FenceBlock.WEST, true)
                : fence.setValue(FenceBlock.NORTH, true).setValue(FenceBlock.SOUTH, true);

        for (int k = 1; k < steps; k++) {
            int half = halfHeight(edgeY, landY, k, steps);
            int y = Math.floorDiv(half - 1, 2);
            BlockState slab = Blocks.SPRUCE_SLAB.defaultBlockState()
                    .setValue(SlabBlock.TYPE, half % 2 == 0 ? SlabType.TOP : SlabType.BOTTOM);
            BlockPos line = new BlockPos(start.relative(dir, k).getX(), y, start.relative(dir, k).getZ());
            for (int w = -1; w <= 1; w++) {
                setBlock(level, line.relative(side, w), slab);
            }
            for (int w = -2; w <= 2; w += 4) {
                BlockPos rail = line.relative(side, w);
                setBlock(level, rail, fence);
                setBlock(level, rail.above(), fence);
                if (k % 5 == 2) setBlock(level, rail.above(2), Blocks.LANTERN.defaultBlockState());
            }
        }
        return true;
    }

    /** Высота настила в полублоках, с провисанием посередине. */
    private static int halfHeight(int from, int to, int k, int steps) {
        double t = (double) k / steps;
        double surface = from + (to - from) * t - steps / 8.0 * Math.sin(Math.PI * t);
        return (int) Math.round(surface * 2);
    }

    private static int top(WorldGenLevel level, BlockPos pos) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
    }

    private static boolean solid(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).isSolidRender(level, pos);
    }
}
