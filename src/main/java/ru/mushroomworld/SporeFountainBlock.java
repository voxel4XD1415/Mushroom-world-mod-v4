package ru.mushroomworld;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Споровый фонтан. Под водой работает как жерло вулкана. */
public class SporeFountainBlock extends Block {
    private static final boolean SOFT_LANDING = true; // false: урон от падения как обычно
    private static final Map<LivingEntity, Integer> LAUNCHED = new HashMap<>();

    public SporeFountainBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        if (!level.isClientSide) level.scheduleTick(pos, this, 40);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) level.scheduleTick(pos, this, 20);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, 60 + random.nextInt(100)); // раз в 3-8 секунд

        int depth = 0;
        while (depth < 12 && level.getFluidState(pos.above(depth + 1)).is(FluidTags.WATER)) depth++;
        boolean water = depth > 0;

        int height;
        if (water) height = 20 + random.nextInt(11);                        // вулкан: 20-30
        else if (random.nextInt(3) == 0) height = 15 + random.nextInt(16);  // мощный: 15-30
        else height = 3 + random.nextInt(2);                                // слабый: 3-4

        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;
        double top = pos.getY() + 1 + depth;

        ParticleOptions particle = water ? ParticleTypes.CLOUD : ParticleTypes.HAPPY_VILLAGER;
        double spread = water ? 0.8 : 0.2;
        for (double y = 0; y <= height; y += 0.5) {
            level.sendParticles(particle, x, top + y, z, water ? 4 : 3, spread, 0.2, spread, 0.01);
        }
        level.playSound(null, pos, SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.BLOCKS, 1.0f, 0.6f);

        double reach = water ? 3.0 : 0.25;
        AABB box = new AABB(pos.getX() - reach, pos.getY() + 1, pos.getZ() - reach,
                pos.getX() + 1 + reach, top + 1.5, pos.getZ() + 1 + reach);
        for (Entity entity : level.getEntities((Entity) null, box, Entity::isAlive)) {
            if (entity.isSpectator()) continue;
            if (water) entity.teleportTo(entity.getX(), top, entity.getZ());
            double gravity = entity instanceof ItemEntity ? 0.04 : 0.08;
            Vec3 v = entity.getDeltaMovement();
            entity.setDeltaMovement(v.x, velocityFor(height, gravity), v.z);
            entity.hurtMarked = true; // отправить новую скорость игроку
            if (SOFT_LANDING && entity instanceof LivingEntity living) LAUNCHED.put(living, 0);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        level.addParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + random.nextDouble(),
                pos.getY() + 1.1, pos.getZ() + random.nextDouble(), 0, 0, 0);
    }

    /** Убирает урон от падения после броска, без всяких эффектов на игроке. */
    static void tickLaunched() {
        LAUNCHED.entrySet().removeIf(entry -> {
            LivingEntity entity = entry.getKey();
            int age = entry.getValue() + 1;
            entry.setValue(age);
            entity.resetFallDistance();
            return entity.isRemoved() || age > 600 || (age > 10 && (entity.onGround() || entity.isInWater()));
        });
    }

    private static double velocityFor(double height, double gravity) {
        double v = 0.3;
        while (v < 3.9 && rise(v, gravity) < height) v += 0.05;
        return v;
    }

    private static double rise(double v, double gravity) {
        double total = 0;
        while (v > 0) {
            total += v;
            v = (v - gravity) * 0.98;
        }
        return total;
    }
}
