package com.mobmoney;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.model.ArmadilloModel;
import net.minecraft.client.model.BoggedModel;
import net.minecraft.client.model.BreezeModel;
import net.minecraft.client.model.CamelModel;
import net.minecraft.client.model.FrogModel;
import net.minecraft.client.model.GhastModel;
import net.minecraft.client.model.GuardianModel;
import net.minecraft.client.model.LlamaModel;
import net.minecraft.client.model.PandaModel;
import net.minecraft.client.model.ParrotModel;
import net.minecraft.client.model.PhantomModel;
import net.minecraft.client.model.PolarBearModel;
import net.minecraft.client.model.PufferfishBigModel;
import net.minecraft.client.model.RabbitModel;
import net.minecraft.client.model.RavagerModel;
import net.minecraft.client.model.ShulkerModel;
import net.minecraft.client.model.SnifferModel;
import net.minecraft.client.model.StriderModel;
import net.minecraft.client.model.TadpoleModel;
import net.minecraft.client.model.TropicalFishModelA;
import net.minecraft.client.model.VexModel;
import net.minecraft.client.model.WardenModel;
import net.minecraft.client.model.WitherBossModel;
import net.minecraft.client.model.dragon.DragonHeadModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * رؤوس الموبات التي ليس لها نموذج في Heads: نأخذ جزء الرأس من نموذج اللعبة الأصلي بمساره المعروف.
 * مسارات الأجزاء مأخوذة من مود All The Heads (Fuzs). انظر THIRD_PARTY_NOTICES.txt.
 */
public final class VanillaHeads {
    private VanillaHeads() {}

    private static final Map<String, Supplier<ModelPart>> SOURCES = new HashMap<>();
    private static final Map<String, ModelPart> CACHE = new HashMap<>();

    private static ModelPart path(LayerDefinition def, String... names) {
        ModelPart p = def.bakeRoot();
        for (String n : names) p = p.getChild(n);
        return p;
    }

    private static void add(Supplier<ModelPart> source, String... mobs) {
        for (String m : mobs) SOURCES.put("minecraft:" + m, source);
    }

    static {
        add(() -> path(WardenModel.createBodyLayer(), "bone", "body", "head"), "warden");
        add(() -> path(GhastModel.createBodyLayer(), "body"), "ghast");
        add(() -> path(GuardianModel.createBodyLayer(), "head"), "guardian", "elder_guardian");
        add(() -> path(RavagerModel.createBodyLayer(), "neck", "head"), "ravager");
        add(() -> path(PhantomModel.createBodyLayer(), "body", "head"), "phantom");
        add(() -> path(VexModel.createBodyLayer(), "root", "head"), "vex");
        add(() -> path(StriderModel.createBodyLayer(), "body"), "strider");
        add(() -> path(SnifferModel.createBodyLayer(), "root", "bone", "body", "head"), "sniffer");
        add(() -> path(CamelModel.createBodyLayer(), "body", "head"), "camel");
        add(() -> path(ArmadilloModel.createBodyLayer(), "body", "head"), "armadillo");
        add(() -> path(BoggedModel.createBodyLayer(), "head"), "bogged");
        add(() -> path(RabbitModel.createBodyLayer(), "head"), "rabbit");
        add(() -> path(PandaModel.createBodyLayer(), "head"), "panda");
        add(() -> path(PolarBearModel.createBodyLayer(), "head"), "polar_bear");
        add(() -> path(ShulkerModel.createBodyLayer(), "head"), "shulker");
        add(() -> path(TadpoleModel.createBodyLayer(), "body"), "tadpole");
        add(() -> path(ParrotModel.createBodyLayer(), "head"), "parrot");
        add(() -> {
            ModelPart head = path(BreezeModel.createBodyLayer(32, 32), "body", "head");
            hide(head, "eyes");
            return head;
        }, "breeze");
        add(() -> PufferfishBigModel.createBodyLayer().bakeRoot(), "pufferfish");
        add(() -> {
            ModelPart fish = TropicalFishModelA.createBodyLayer(CubeDeformation.NONE).bakeRoot();
            hide(fish, "tail", "top_fin");
            return fish;
        }, "tropical_fish");
        add(() -> path(FrogModel.createBodyLayer(), "root", "body", "head"), "frog");
        add(() -> path(LlamaModel.createBodyLayer(CubeDeformation.NONE), "head"), "llama", "trader_llama");
        add(() -> path(WitherBossModel.createBodyLayer(CubeDeformation.NONE), "center_head"), "wither");
        add(() -> DragonHeadModel.createHeadLayer().bakeRoot(), "ender_dragon");
    }

    private static void hide(ModelPart part, String... names) {
        for (String n : names) {
            try {
                part.getChild(n).visible = false;
            } catch (RuntimeException ignored) {
            }
        }
    }

    /** لون يطبق على النسيج الرمادي (السمكة الاستوائية). */
    public static int tint(ResourceLocation mob) {
        return mob.toString().equals("minecraft:tropical_fish") ? 0xFFFF8C2A : -1;
    }

    public static synchronized ModelPart forMob(ResourceLocation mob) {
        String key = mob.toString();
        if (CACHE.containsKey(key)) return CACHE.get(key);
        Supplier<ModelPart> source = SOURCES.get(key);
        ModelPart part = null;
        if (source != null) {
            try {
                part = source.get();
            } catch (RuntimeException | LinkageError e) {
                part = null;
            }
        }
        CACHE.put(key, part);
        return part;
    }
}
