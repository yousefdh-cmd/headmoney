package com.mobmoney;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

/** يرسم رأس الموب الحقيقي (من نموذج اللعبة ونسيجها) فوق القاعدة الذهبية، مع الرقم الطافي. */
public class MobHeadRenderer implements BlockEntityRenderer<MobHeadBlockEntity> {
    private static final float BASE = 3F / 16F;
    private static final Map<ResourceLocation, Entity> ENTITIES = new HashMap<>();
    private static final Map<ResourceLocation, float[]> BOUNDS = new HashMap<>();
    private static Level entitiesLevel;

    public MobHeadRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(MobHeadBlockEntity head, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = head.getLevel();
        if (level == null || head.mob() == null) return;
        renderMob(head.mob(), level, pose, buffers, light, overlay);
        renderFloatingText(head, level, partialTick, pose, buffers);
    }

    private static void renderFloatingText(MobHeadBlockEntity head, Level level, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        Minecraft mc = Minecraft.getInstance();
        BlockPos p = head.getBlockPos();
        if (mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) > 24 * 24) return;
        float t = ((level.getGameTime() % 20) + partialTick) / 20F;
        int alpha = (int) (255 * (1 - t * t));
        if (alpha < 12) return;
        String text = "+" + MobValues.money(MobValues.income(head.mob())) + "$";
        Font font = mc.font;
        pose.pushPose();
        pose.translate(0.5, 0.95 + t * 0.6, 0.5);
        pose.mulPose(mc.gameRenderer.getMainCamera().rotation());
        pose.scale(-0.025F, -0.025F, 0.025F);
        font.drawInBatch(text, -font.width(text) / 2F, 0, (alpha << 24) | 0x55FF55, true, pose.last().pose(),
                buffers, Font.DisplayMode.SEE_THROUGH, 0, 0xF000F0);
        pose.popPose();
    }

    /** يرسم الرأس عند أصل المكعب (0..1). يستعمله البلوك والأيتم معا. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void renderMob(ResourceLocation id, Level level, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (level != entitiesLevel) {
            ENTITIES.clear();
            entitiesLevel = level;
        }
        Entity entity = ENTITIES.computeIfAbsent(id, i -> BuiltInRegistries.ENTITY_TYPE.get(i).create(level));
        if (entity == null) return;
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderer renderer = dispatcher.getRenderer(entity);

        // 1) نموذج Heads، 2) رأس النموذج الأصلي في اللعبة، 3) الموب كاملا مصغرا
        ModelPart part = null;
        try {
            part = HeadModels.forMob(id);
        } catch (RuntimeException ignored) {
        }
        if (part == null && renderer instanceof LivingEntityRenderer living) {
            part = findHead(living.getModel());
        }
        if (part != null) {
            ModelPart model = part;
            float[] b = BOUNDS.computeIfAbsent(id, i -> bounds(model));
            if (b != null) {
                float rx = part.xRot, ry = part.yRot, rz = part.zRot;
                part.xRot = 0; part.yRot = 0; part.zRot = 0;
                float s = 0.55F / Math.max(b[3] - b[0], Math.max(b[4] - b[1], b[5] - b[2]));
                pose.pushPose();
                pose.translate(0.5 - (b[0] + b[3]) / 2 * s, BASE + b[4] * s, 0.5 + (b[2] + b[5]) / 2 * s);
                pose.scale(s, -s, -s);
                VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(renderer.getTextureLocation(entity)));
                part.render(pose, vc, light, overlay, VanillaHeads.tint(id));
                ModelPart extra = HeadModels.extraFor(id);
                if (extra != null) {
                    VertexConsumer fur = buffers.getBuffer(RenderType.entityCutoutNoCull(
                            ResourceLocation.withDefaultNamespace("textures/entity/sheep/sheep_fur.png")));
                    extra.render(pose, fur, light, overlay, -1);
                }
                pose.popPose();
                part.xRot = rx; part.yRot = ry; part.zRot = rz;
                return;
            }
        }
        // موبات بلا رأس منفصل (سلايم، تنين...): نرسم الموب كاملا مصغرا
        float scale = 0.6F / Math.max(0.6F, Math.max(entity.getBbWidth(), entity.getBbHeight()));
        pose.pushPose();
        pose.translate(0.5, BASE, 0.5);
        pose.scale(scale, scale, scale);
        dispatcher.setRenderShadow(false);
        dispatcher.render(entity, 0, 0, 0, 0, 0, pose, buffers, light);
        dispatcher.setRenderShadow(true);
        pose.popPose();
    }

    private static ModelPart findHead(EntityModel<?> model) {
        if (model instanceof HeadedModel headed) return headed.getHead();
        for (Class<?> c = model.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField("head");
                f.setAccessible(true);
                if (f.get(model) instanceof ModelPart p) return p;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
        return null;
    }

    /** حدود مكعبات الرأس: minX, minY, minZ, maxX, maxY, maxZ (بوحدة البلوك، بفضاء النموذج). */
    private static float[] bounds(ModelPart part) {
        float rx = part.xRot, ry = part.yRot, rz = part.zRot;
        part.xRot = 0; part.yRot = 0; part.zRot = 0;
        float[] r = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        part.visit(new PoseStack(), (pose, path, index, cube) -> {
            for (int i = 0; i < 8; i++) {
                float x = ((i & 1) == 0 ? cube.minX : cube.maxX) / 16F;
                float y = ((i & 2) == 0 ? cube.minY : cube.maxY) / 16F;
                float z = ((i & 4) == 0 ? cube.minZ : cube.maxZ) / 16F;
                Vector3f v = pose.pose().transformPosition(new Vector3f(x, y, z));
                r[0] = Math.min(r[0], v.x); r[1] = Math.min(r[1], v.y); r[2] = Math.min(r[2], v.z);
                r[3] = Math.max(r[3], v.x); r[4] = Math.max(r[4], v.y); r[5] = Math.max(r[5], v.z);
            }
        });
        part.xRot = rx; part.yRot = ry; part.zRot = rz;
        return r[3] > r[0] && r[4] > r[1] ? r : null;
    }
}
