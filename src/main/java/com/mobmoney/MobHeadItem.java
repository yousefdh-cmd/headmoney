package com.mobmoney;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

public class MobHeadItem extends BlockItem {
    public MobHeadItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation id = stack.get(MobMoney.MOB.get());
        if (id == null) return super.getName(stack);
        return Component.translatable("item.mobmoney.mob_head.of", BuiltInRegistries.ENTITY_TYPE.get(id).getDescription());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ResourceLocation id = stack.get(MobMoney.MOB.get());
        if (id != null) {
            lines.add(Component.translatable("mobmoney.income", MobValues.money(MobValues.income(id)))
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}
