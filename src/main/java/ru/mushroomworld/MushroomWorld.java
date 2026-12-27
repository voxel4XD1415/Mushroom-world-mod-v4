package ru.mushroomworld;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class MushroomWorld implements ModInitializer {
    public static final String ID = "mushroomworld";
    public static final ResourceKey<Level> SKY = ResourceKey.create(Registries.DIMENSION, id("sky"));
    public static final Item SPORE = new SporeItem(new Item.Properties().stacksTo(1));

    public static final Block BOUNCY = new BouncyMushroomBlock(BlockBehaviour.Properties
            .copy(Blocks.RED_MUSHROOM_BLOCK).lightLevel(state -> 8).sound(SoundType.SLIME_BLOCK));
    public static final Item BOUNCY_ITEM = new BlockItem(BOUNCY, new Item.Properties());

    public static final Block FOUNTAIN = new SporeFountainBlock(BlockBehaviour.Properties
            .copy(Blocks.DIRT).lightLevel(state -> 10).randomTicks());
    public static final Item FOUNTAIN_ITEM = new BlockItem(FOUNTAIN, new Item.Properties());

    public static ResourceLocation id(String path) {
        return new ResourceLocation(ID, path);
    }

    @Override
    public void onInitialize() {
        feature("giant_mushroom", new GiantMushroomFeature());
        feature("sky_lake", new SkyLakeFeature());
        feature("mycelium", new MyceliumFeature());
        feature("bouncy_pad", new BouncyPadFeature());
        feature("lantern", new LanternFeature());
        feature("bridge", new BridgeFeature());
        Registry.register(BuiltInRegistries.BLOCK, id("bouncy_mushroom"), BOUNCY);
        Registry.register(BuiltInRegistries.ITEM, id("bouncy_mushroom"), BOUNCY_ITEM);
        feature("spore_fountain", new SporeFountainFeature());
        feature("water_volcano", new WaterVolcanoFeature());
        Registry.register(BuiltInRegistries.BLOCK, id("spore_fountain"), FOUNTAIN);
        Registry.register(BuiltInRegistries.ITEM, id("spore_fountain"), FOUNTAIN_ITEM);
        ServerTickEvents.END_SERVER_TICK.register(server -> SporeFountainBlock.tickLaunched());
        Registry.register(BuiltInRegistries.ITEM, id("spore"), SPORE);
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(e -> {
            e.accept(SPORE);
            e.accept(BOUNCY_ITEM);
            e.accept(FOUNTAIN_ITEM);
        });

        ServerTickEvents.END_WORLD_TICK.register(FastGrowth::tick);

        // Упал с острова: прилетаешь обратно сверху
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (p.level().dimension() == SKY && p.getY() < 5 && !p.isSpectator()) {
                    p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 900));
                    p.teleportTo(p.serverLevel(), p.getX(), 250, p.getZ(), p.getYRot(), p.getXRot());
                    p.resetFallDistance();
                }
            }
        });
    }

    private static void feature(String name, Feature<NoneFeatureConfiguration> feature) {
        Registry.register(BuiltInRegistries.FEATURE, id(name), feature);
    }
}
