package com.mobmoney;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public record ShopEntry(ItemStack stack, long buy, long sell) {
    /** ثمن بيع قطعة واحدة. صفر يعني لا يمكن بيعها. */
    public static long sellValue(List<ShopEntry> entries, ItemStack stack) {
        if (stack.isEmpty()) return 0;
        ResourceLocation mob = stack.get(MobMoney.MOB.get());
        if (stack.is(MobMoney.HEAD_ITEM.get())) {
            return mob == null ? 0 : MobValues.income(mob) * 600;
        }
        // لا نبيع صندوقا فيه أغراض حتى لا تضيع
        ItemContainerContents box = stack.get(DataComponents.CONTAINER);
        if (box != null && box.nonEmptyItems().iterator().hasNext()) return 0;
        BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null && !bundle.isEmpty()) return 0;

        long value = 0;
        for (ShopEntry e : entries) {
            if (ItemStack.isSameItemSameComponents(e.stack(), stack)) {
                value = e.sell();
                break;
            }
            if (value == 0 && e.stack().is(stack.getItem())) value = e.sell();
        }
        if (value > 0 && stack.isDamageableItem()) {
            value = Math.max(1, value * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage());
        }
        return value;
    }
}
