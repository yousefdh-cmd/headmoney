package com.mobmoney;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * نماذج الرؤوس مأخوذة من مود Heads (Mrbysco، ترخيص MIT)، محفوظة هنا كبيانات في models.json.
 * انظر THIRD_PARTY_NOTICES.txt.
 */
public final class HeadModels {
    private HeadModels() {}

    private static final Map<String, String> LAYER = new HashMap<>();
    private static JsonObject data;
    private static final Map<String, ModelPart> BAKED = new HashMap<>();

    private static void layer(String layer, String... mobs) {
        for (String m : mobs) LAYER.put("minecraft:" + m, layer);
    }

    static {
        layer("ALLAY", "allay"); layer("AXOLOTL", "axolotl"); layer("BAT", "bat"); layer("BEE", "bee");
        layer("BLAZE", "blaze"); layer("CAT", "cat"); layer("OCELOT", "ocelot"); layer("SPIDER", "spider", "cave_spider");
        layer("CHICKEN", "chicken"); layer("COD", "cod"); layer("COW", "cow"); layer("DOLPHIN", "dolphin");
        layer("DONKEY", "donkey"); layer("DROWNED", "drowned"); layer("ENDERMAN", "enderman");
        layer("ENDERMITE", "endermite"); layer("EVOKER", "evoker", "illusioner", "pillager", "vindicator");
        layer("FOX", "fox"); layer("GLOW_SQUID", "glow_squid"); layer("SQUID", "squid"); layer("GOAT", "goat");
        layer("HOGLIN", "hoglin", "zoglin"); layer("HORSE", "horse", "skeleton_horse", "zombie_horse");
        layer("MULE", "mule"); layer("HUSK", "husk"); layer("IRON_GOLEM", "iron_golem");
        layer("MAGMA_CUBE", "magma_cube"); layer("COW", "mooshroom"); layer("PIG", "pig");
        layer("PIGLIN", "piglin", "piglin_brute", "zombified_piglin"); layer("SALMON", "salmon");
        layer("SHEEP", "sheep"); layer("SILVERFISH", "silverfish"); layer("SLIME", "slime");
        layer("SNOW_GOLEM", "snow_golem"); layer("STRAY", "stray"); layer("TURTLE", "turtle");
        layer("VILLAGER", "villager", "wandering_trader", "zombie_villager"); layer("WITCH", "witch");
        layer("WOLF", "wolf"); layer("ZOMBIE", "zombie"); layer("MOBHEAD", "skeleton", "wither_skeleton", "creeper");
    }

    public static ModelPart forMob(ResourceLocation mob) {
        String layer = LAYER.get(mob.toString());
        ModelPart part = layer == null ? null : get(layer);
        return part != null ? part : VanillaHeads.forMob(mob);
    }

    /** طبقة إضافية فوق الرأس (صوف الخروف). */
    public static ModelPart extraFor(ResourceLocation mob) {
        return mob.toString().equals("minecraft:sheep") ? get("SHEEP_FUR") : null;
    }

    private static synchronized ModelPart get(String layer) {
        ModelPart cached = BAKED.get(layer);
        if (cached != null) return cached;
        try {
            if (data == null) {
                try (var in = new InputStreamReader(HeadModels.class.getResourceAsStream("/assets/mobmoney/heads/models.json"))) {
                    data = JsonParser.parseReader(in).getAsJsonObject();
                }
            }
            JsonObject def = data.getAsJsonObject(layer);
            if (def == null) return null;
            MeshDefinition mesh = new MeshDefinition();
            addParts(mesh.getRoot(), def.getAsJsonArray("parts"));
            ModelPart part = LayerDefinition.create(mesh, def.get("w").getAsInt(), def.get("h").getAsInt()).bakeRoot();
            BAKED.put(layer, part);
            return part;
        } catch (Exception e) {
            return null;
        }
    }

    private static void addParts(PartDefinition parent, JsonArray parts) {
        for (JsonElement el : parts) {
            JsonObject p = el.getAsJsonObject();
            CubeListBuilder cubes = CubeListBuilder.create();
            for (JsonElement ce : p.getAsJsonArray("cubes")) {
                JsonArray c = ce.getAsJsonArray();
                cubes.texOffs(c.get(0).getAsInt(), c.get(1).getAsInt()).mirror(c.get(2).getAsInt() == 1)
                        .addBox(c.get(3).getAsFloat(), c.get(4).getAsFloat(), c.get(5).getAsFloat(),
                                c.get(6).getAsFloat(), c.get(7).getAsFloat(), c.get(8).getAsFloat(),
                                new CubeDeformation(c.get(9).getAsFloat()));
            }
            JsonArray o = p.getAsJsonArray("pose");
            PartDefinition child = parent.addOrReplaceChild(p.get("name").getAsString(), cubes,
                    PartPose.offsetAndRotation(o.get(0).getAsFloat(), o.get(1).getAsFloat(), o.get(2).getAsFloat(),
                            o.get(3).getAsFloat(), o.get(4).getAsFloat(), o.get(5).getAsFloat()));
            addParts(child, p.getAsJsonArray("children"));
        }
    }
}
