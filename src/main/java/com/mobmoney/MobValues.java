package com.mobmoney;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;

/** نسب سقوط الرؤوس وأرباحها. المبالغ بالسنت (100 = 1.00). عدّل الأرقام هنا. */
public final class MobValues {
    private MobValues() {}

    public static float dropChance(LivingEntity mob) {
        switch (BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString()) {
            case "minecraft:ender_dragon": return 0.25F;
            case "minecraft:wither": return 0.10F;
            case "minecraft:warden": return 0.05F;
            case "minecraft:elder_guardian": return 0.05F;
            default:
                if (mob.getMaxHealth() >= 40) return 0.02F;
                return mob.getType().getCategory() == MobCategory.MONSTER ? 0.0075F : 0.005F;
        }
    }

    /** لكل موب ربح خاص به (بالسنت في الثانية). */
    public static long income(ResourceLocation id) {
        switch (id.toString()) {
            case "minecraft:chicken": return 100;
            case "minecraft:cod": return 110;
            case "minecraft:salmon": return 120;
            case "minecraft:tropical_fish": return 130;
            case "minecraft:pufferfish": return 160;
            case "minecraft:tadpole": return 170;
            case "minecraft:pig": return 180;
            case "minecraft:sheep": return 190;
            case "minecraft:cow": return 200;
            case "minecraft:rabbit": return 220;
            case "minecraft:bat": return 230;
            case "minecraft:squid": return 240;
            case "minecraft:glow_squid": return 280;
            case "minecraft:frog": return 290;
            case "minecraft:villager": return 300;
            case "minecraft:horse": return 310;
            case "minecraft:donkey": return 320;
            case "minecraft:mule": return 340;
            case "minecraft:llama": return 350;
            case "minecraft:trader_llama": return 360;
            case "minecraft:cat": return 370;
            case "minecraft:wolf": return 380;
            case "minecraft:ocelot": return 390;
            case "minecraft:fox": return 400;
            case "minecraft:parrot": return 410;
            case "minecraft:turtle": return 420;
            case "minecraft:bee": return 430;
            case "minecraft:goat": return 440;
            case "minecraft:dolphin": return 450;
            case "minecraft:camel": return 460;
            case "minecraft:strider": return 470;
            case "minecraft:polar_bear": return 480;
            case "minecraft:panda": return 490;
            case "minecraft:zombie": return 500;
            case "minecraft:zombie_villager": return 550;
            case "minecraft:skeleton": return 600;
            case "minecraft:spider": return 650;
            case "minecraft:husk": return 700;
            case "minecraft:drowned": return 750;
            case "minecraft:creeper": return 800;
            case "minecraft:stray": return 850;
            case "minecraft:bogged": return 900;
            case "minecraft:cave_spider": return 950;
            case "minecraft:slime": return 1000;
            case "minecraft:silverfish": return 1050;
            case "minecraft:endermite": return 1100;
            case "minecraft:zombified_piglin": return 1150;
            case "minecraft:piglin": return 1200;
            case "minecraft:pillager": return 1300;
            case "minecraft:magma_cube": return 1400;
            case "minecraft:enderman": return 1500;
            case "minecraft:witch": return 1600;
            case "minecraft:phantom": return 1700;
            case "minecraft:guardian": return 1800;
            case "minecraft:vex": return 1900;
            case "minecraft:blaze": return 2000;
            case "minecraft:hoglin": return 2200;
            case "minecraft:zoglin": return 2400;
            case "minecraft:vindicator": return 2600;
            case "minecraft:ghast": return 2800;
            case "minecraft:breeze": return 3000;
            case "minecraft:wither_skeleton": return 3500;
            case "minecraft:shulker": return 4000;
            case "minecraft:mooshroom": return 2500;
            case "minecraft:axolotl": return 1250;
            case "minecraft:sniffer": return 4500;
            case "minecraft:armadillo": return 520;
            case "minecraft:allay": return 2100;
            case "minecraft:wandering_trader": return 2300;
            case "minecraft:skeleton_horse": return 2700;
            case "minecraft:zombie_horse": return 2900;
            case "minecraft:snow_golem": return 250;
            case "minecraft:iron_golem": return 6000;
            case "minecraft:evoker": return 7500;
            case "minecraft:piglin_brute": return 8500;
            case "minecraft:ravager": return 12000;
            case "minecraft:giant": return 15000;
            case "minecraft:illusioner": return 9000;
            case "minecraft:elder_guardian": return 50000;
            case "minecraft:wither": return 250000;
            case "minecraft:warden": return 400000;
            case "minecraft:ender_dragon": return 1000000;
            // موبات المودات الأخرى: مبلغ خاص حسب اسم الموب
            default: return 100 + Math.floorMod(id.toString().hashCode(), 4900);
        }
    }

    public static String money(long cents) {
        return String.format(java.util.Locale.ROOT, "%,d.%02d", cents / 100, cents % 100);
    }
}
