package com.mobmoney;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** يرسم رأس الموب داخل المخزون واليد والمتجر. */
public class MobHeadItemRenderer extends BlockEntityWithoutLevelRenderer {
    public MobHeadItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        mc.getBlockRenderer().renderSingleBlock(MobMoney.HEAD_BLOCK.get().defaultBlockState(), pose, buffers, light, overlay);
        ResourceLocation id = stack.get(MobMoney.MOB.get());
        if (id != null) MobHeadRenderer.renderMob(id, mc.level, pose, buffers, light, overlay);
    }
}
