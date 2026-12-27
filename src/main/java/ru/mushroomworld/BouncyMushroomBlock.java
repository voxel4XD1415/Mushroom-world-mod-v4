package ru.mushroomworld;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Гриб-батут. Присядь (Shift), чтобы не подпрыгивать. */
public class BouncyMushroomBlock extends Block {
    public BouncyMushroomBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        // super не вызываем: урона от падения нет
        if (!level.isClientSide && fallDistance > 0.3f && entity instanceof LivingEntity living
                && !living.isSuppressingBounce()) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120));
        }
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        Vec3 v = entity.getDeltaMovement();
        if (v.y < -0.15 && !entity.isSuppressingBounce()) {
            entity.setDeltaMovement(v.x, 1.6, v.z);
        } else {
            super.updateEntityAfterFallOn(level, entity);
        }
    }
}
