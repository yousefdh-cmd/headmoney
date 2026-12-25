package com.mobmoney;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@Mod(value = MobMoney.ID, dist = Dist.CLIENT)
public class MobMoneyClient {
    private static final KeyMapping OPEN = new KeyMapping("key.mobmoney.shop",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.mobmoney");

    public MobMoneyClient(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(OPEN));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
                e.registerBlockEntityRenderer(MobMoney.HEAD_ENTITY.get(), MobHeadRenderer::new));

        modBus.addListener((RegisterClientExtensionsEvent e) -> e.registerItem(new IClientItemExtensions() {
            private MobHeadItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new MobHeadItemRenderer();
                return renderer;
            }
        }, MobMoney.HEAD_ITEM.get()));

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            while (OPEN.consumeClick()) {
                if (mc.player != null && mc.screen == null) PacketDistributor.sendToServer(new Network.Open());
            }
            if (ClientData.openRequested) {
                ClientData.openRequested = false;
                if (mc.screen == null) mc.setScreen(new ShopScreen());
            }
        });

        NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            e.getGuiGraphics().drawString(mc.font, Component.translatable("mobmoney.hud",
                    MobValues.money(ClientData.money), MobValues.money(ClientData.income)), 5, 5, 0xFFD700);
        });
    }
}
