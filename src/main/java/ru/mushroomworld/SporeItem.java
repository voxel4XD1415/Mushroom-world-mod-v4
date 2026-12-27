package ru.mushroomworld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

public class SporeItem extends Item {
    public SporeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            p.getCooldowns().addCooldown(this, 60);
            if (level.dimension() == MushroomWorld.SKY) goBack(p, stack);
            else goToSky(p, stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void goToSky(ServerPlayer p, ItemStack stack) {
        ServerLevel sky = p.server.getLevel(MushroomWorld.SKY);
        if (sky == null) {
            p.sendSystemMessage(Component.literal("Грибной мир не найден. Попробуй создать новый мир."));
            return;
        }
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString("ReturnDim", p.level().dimension().location().toString());
        tag.putLong("ReturnPos", p.blockPosition().asLong());
        teleport(p, sky, findLanding(sky, p.blockPosition()));
    }

    private void goBack(ServerPlayer p, ItemStack stack) {
        ServerLevel target = p.server.overworld();
        BlockPos pos = target.getSharedSpawnPos();
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("ReturnDim")) {
            ServerLevel saved = p.server.getLevel(ResourceKey.create(Registries.DIMENSION,
                    new ResourceLocation(tag.getString("ReturnDim"))));
            if (saved != null) {
                target = saved;
                pos = BlockPos.of(tag.getLong("ReturnPos"));
            }
        }
        teleport(p, target, pos);
    }

    private BlockPos findLanding(ServerLevel sky, BlockPos from) {
        for (int ring = 0; ring <= 6; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    int x = from.getX() + dx * 24;
                    int z = from.getZ() + dz * 24;
                    sky.getChunk(x >> 4, z >> 4);
                    int y = sky.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                    if (y > 20 && y < 240 && sky.getFluidState(new BlockPos(x, y - 1, z)).isEmpty()) {
                        return new BlockPos(x, y, z);
                    }
                }
            }
        }
        BlockPos base = new BlockPos(from.getX(), 120, from.getZ());
        for (BlockPos b : BlockPos.betweenClosed(base.offset(-2, -1, -2), base.offset(2, -1, 2))) {
            sky.setBlockAndUpdate(b, Blocks.MUSHROOM_STEM.defaultBlockState());
        }
        return base;
    }

    private void teleport(ServerPlayer p, ServerLevel level, BlockPos pos) {
        p.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, p.getYRot(), p.getXRot());
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200));
    }
}
