package com.mobmoney;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(MobMoney.ID)
public class MobMoney {
    public static final String ID = "mobmoney";

    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ID);
    static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> MOB =
            COMPONENTS.register("mob", () -> DataComponentType.<ResourceLocation>builder()
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<Block, MobHeadBlock> HEAD_BLOCK = BLOCKS.register("mob_head",
            () -> new MobHeadBlock(BlockBehaviour.Properties.of().strength(1.0F).noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final DeferredHolder<Item, BlockItem> HEAD_ITEM = ITEMS.register("mob_head",
            () -> new MobHeadItem(HEAD_BLOCK.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MobHeadBlockEntity>> HEAD_ENTITY =
            BLOCK_ENTITIES.register("mob_head",
                    () -> BlockEntityType.Builder.of(MobHeadBlockEntity::new, HEAD_BLOCK.get()).build(null));

    public MobMoney(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        COMPONENTS.register(modBus);
        modBus.addListener(Network::register);
        NeoForge.EVENT_BUS.register(ServerEvents.class);
    }
}
