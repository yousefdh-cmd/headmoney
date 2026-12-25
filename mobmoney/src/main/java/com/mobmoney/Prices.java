package com.mobmoney;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

/** ثمن كل شيء: أسعار أساسية للمواد الخام، والباقي يحسب من وصفات الصناعة. */
public final class Prices {
    private Prices() {}

    private static final Map<String, Long> BASE = new HashMap<>();
    private static MinecraftServer cachedFor;
    private static List<ShopEntry> cache;

    private static void base(double price, String... names) {
        for (String n : names) BASE.put("minecraft:" + n, Math.round(price * 100));
    }

    static {
        // مواد أساسية (لم أغير ما كان معقولا منها)
        base(1, "dirt", "cobblestone", "netherrack", "cobbled_deepslate", "snow");
        base(2, "stone", "deepslate", "sand", "red_sand", "gravel", "andesite", "diorite", "granite", "tuff", "end_stone", "basalt", "blackstone", "mud", "pointed_dripstone");
        base(4, "calcite", "dripstone_block", "small_amethyst_bud", "medium_amethyst_bud", "large_amethyst_bud");
        base(5, "grass_block", "snowball", "clay_ball", "flint", "wheat_seeds", "rotten_flesh", "kelp", "bamboo", "cactus", "sugar_cane", "red_mushroom", "brown_mushroom", "sweet_berries", "moss_block", "lily_pad", "glow_lichen", "podzol", "mycelium", "mangrove_roots");
        base(3, "dandelion", "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower", "lily_of_the_valley", "sunflower", "lilac", "rose_bush", "peony", "torchflower", "pitcher_plant", "pink_petals", "fern", "large_fern", "short_grass", "tall_grass", "dead_bush", "seagrass", "vine", "hanging_roots", "small_dripleaf", "crimson_roots", "warped_roots", "nether_sprouts", "weeping_vines", "twisting_vines", "melon_seeds", "pumpkin_seeds", "beetroot_seeds", "torchflower_seeds", "pitcher_pod");
        base(10, "oak_log", "spruce_log", "birch_log", "jungle_log", "acacia_log", "dark_oak_log", "mangrove_log", "cherry_log", "crimson_stem", "warped_stem", "wheat", "carrot", "potato", "beetroot", "apple", "melon_slice", "pumpkin", "ice", "white_wool", "soul_sand", "soul_soil", "crimson_nylium", "warped_nylium", "cocoa_beans", "big_dripleaf", "spore_blossom", "azalea", "flowering_azalea", "shroomlight", "crimson_fungus", "warped_fungus", "mushroom_stem", "red_mushroom_block", "brown_mushroom_block", "glow_berries", "magma_block", "warped_wart_block", "carved_pumpkin");
        base(15, "sea_pickle");
        base(20, "bone", "string", "feather", "egg", "spider_eye", "ink_sac", "redstone", "glowstone_dust", "nether_wart", "chorus_fruit", "sculk", "rabbit_hide", "tropical_fish", "pufferfish");
        base(25, "coal", "charcoal", "beef", "porkchop", "chicken", "mutton", "rabbit", "cod", "salmon", "sculk_vein");
        base(40, "raw_copper", "copper_ingot", "leather", "gunpowder", "slime_ball", "quartz", "lapis_lazuli", "honeycomb", "amethyst_shard", "prismarine_shard", "obsidian", "cobweb", "glow_ink_sac");
        base(60, "prismarine_crystals", "chorus_flower");
        base(100, "emerald", "rabbit_foot", "wind_charge", "crying_obsidian");
        base(150, "raw_iron", "iron_ingot", "magma_cream", "phantom_membrane", "ender_pearl", "scute", "armadillo_scute", "sculk_sensor");
        base(200, "blaze_rod");
        base(300, "raw_gold", "gold_ingot", "breeze_rod", "sponge", "wet_sponge", "turtle_egg", "trial_key");
        base(400, "experience_bottle");
        base(500, "disc_fragment_5", "iron_horse_armor");
        base(600, "goat_horn", "sculk_catalyst");
        base(800, "ghast_tear", "sniffer_egg", "ominous_bottle", "creeper_head", "zombie_head", "skeleton_skull", "piglin_head");
        base(1000, "golden_horse_armor");
        base(1500, "name_tag", "saddle", "bell", "dragon_breath", "ominous_trial_key", "sculk_shrieker");
        base(2000, "echo_shard", "wither_rose");
        base(2500, "nautilus_shell");
        base(5000, "diamond");
        base(6000, "diamond_horse_armor");
        base(8000, "ancient_debris", "netherite_scrap");
        base(20000, "shulker_shell", "wither_skeleton_skull");
        base(30000, "heart_of_the_sea", "trident", "dragon_head");
        base(40000, "totem_of_undying", "netherite_upgrade_smithing_template", "mace");
        base(300000, "nether_star", "enchanted_golden_apple");
        // الأشياء التي حددتها أنت: لا تغيير
        base(3000000, "heavy_core");
        base(300000000, "elytra");
        base(500000000, "dragon_egg");

        // الخامات: السعر حسب ندرة البلوك (وهو أغلى مما يسقطه حتى مع Fortune III). الديبسلايت أغلى قليلا
        base(150, "coal_ore", "gilded_blackstone");
        base(180, "deepslate_coal_ore");
        base(200, "nether_quartz_ore");
        base(300, "copper_ore");
        base(350, "deepslate_copper_ore");
        base(400, "nether_gold_ore");
        base(600, "iron_ore", "lapis_ore", "redstone_ore", "amethyst_cluster");
        base(700, "deepslate_iron_ore", "deepslate_lapis_ore", "deepslate_redstone_ore");
        base(1200, "gold_ore");
        base(1500, "deepslate_gold_ore");
        base(8000, "emerald_ore");          // نادر جدا: يتولد فقط في الجبال
        base(12000, "deepslate_emerald_ore");
        base(25000, "diamond_ore");
        base(30000, "deepslate_diamond_ore");

        // أشياء نادرة حسب مكان وجودها
        base(150, "torchflower", "pitcher_plant");           // لا تأتي إلا من السنيفر
        base(60, "torchflower_seeds");
        base(100, "pitcher_pod", "spore_blossom");
        base(8, "blue_orchid");
        base(20000, "music_disc_pigstep");
        base(15000, "music_disc_otherside", "music_disc_relic", "music_disc_creator", "music_disc_creator_music_box", "music_disc_precipice");
        base(20000, "mojang_banner_pattern");
        base(8000, "flow_banner_pattern", "guster_banner_pattern");
        base(5000, "piglin_banner_pattern");
        base(3000, "globe_banner_pattern");
        base(60000, "silence_armor_trim_smithing_template");
        base(30000, "vex_armor_trim_smithing_template");
        base(20000, "spire_armor_trim_smithing_template", "ward_armor_trim_smithing_template", "eye_armor_trim_smithing_template");
        base(15000, "snout_armor_trim_smithing_template");
        base(12000, "rib_armor_trim_smithing_template", "wayfinder_armor_trim_smithing_template", "raiser_armor_trim_smithing_template", "shaper_armor_trim_smithing_template", "host_armor_trim_smithing_template");
        base(10000, "tide_armor_trim_smithing_template");

        // السطل المملوء = ثمن السطل الفارغ (450) + قيمة محتواه، حتى لا يربح اللاعب من الماء المجاني
        base(460, "water_bucket");
        base(470, "milk_bucket");
        base(480, "powder_snow_bucket", "tadpole_bucket");
        base(475, "cod_bucket", "salmon_bucket", "pufferfish_bucket", "tropical_fish_bucket");
        base(500, "lava_bucket");
        base(1000, "axolotl_bucket");
    }

    /** أسعار بالقاعدة للأشياء الطبيعية التي لا تُصنع (بالسنت)، بدل السعر الاحتياطي الضخم. */
    private static Long natural(String p) {
        if (p.endsWith("_sapling") || p.endsWith("propagule")) return 500L;
        if (p.endsWith("_leaves")) return 200L;
        if (p.contains("coral")) return 1500L;
        if (p.startsWith("music_disc_")) return 300000L;
        if (p.endsWith("_pottery_sherd")) return 30000L;
        if (p.endsWith("_banner_pattern")) return 40000L;
        if (p.endsWith("_armor_trim_smithing_template")) return 800000L;
        return null;
    }

    /** أشياء لا يمكن الحصول عليها إلا بالأوامر أو الكرييتف: لا تباع في المتجر. */
    private static final Set<String> COMMAND_ONLY = Set.of(
            "bedrock", "command_block", "chain_command_block", "repeating_command_block", "command_block_minecart",
            "barrier", "structure_block", "structure_void", "jigsaw", "light", "debug_stick", "knowledge_book",
            "end_portal_frame", "spawner", "trial_spawner", "vault", "reinforced_deepslate", "budding_amethyst",
            "petrified_oak_slab", "farmland", "dirt_path", "player_head", "chorus_plant", "frogspawn",
            "suspicious_sand", "suspicious_gravel", "bundle");

    private static boolean commandOnly(String path) {
        return COMMAND_ONLY.contains(path) || path.endsWith("_spawn_egg") || path.startsWith("infested_");
    }

    private static final Map<String, Integer> DIAMONDS = Map.of("sword", 2, "pickaxe", 3, "axe", 3, "shovel", 1,
            "hoe", 2, "helmet", 5, "chestplate", 8, "leggings", 7, "boots", 4);

    public static synchronized List<ShopEntry> get(MinecraftServer server) {
        if (cache == null || cachedFor != server) {
            cache = build(server);
            cachedFor = server;
        }
        return cache;
    }

    public static synchronized void reset() {
        cache = null;
        cachedFor = null;
    }

    private static List<ShopEntry> build(MinecraftServer server) {
        Map<Item, Long> prices = new HashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            Long p = BASE.get(BuiltInRegistries.ITEM.getKey(item).toString());
            if (p != null) prices.put(item, p);
        }
        for (Item item : BuiltInRegistries.ITEM) {
            if (prices.containsKey(item)) continue;
            Long n = natural(BuiltInRegistries.ITEM.getKey(item).getPath());
            if (n != null) prices.put(item, n);
        }
        Map<Item, Long> fixed = new HashMap<>(prices);

        // سعر الشيء المصنوع = ثمن مكوناته، حتى لا يمكن الربح من الشراء ثم الصنع ثم البيع
        for (int round = 0; round < 8; round++) {
            aliases(prices);
            for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
                ItemStack out = holder.value().getResultItem(server.registryAccess());
                if (out.isEmpty() || fixed.containsKey(out.getItem())) continue;
                long total = 0;
                boolean known = true;
                boolean any = false;
                for (Ingredient ingredient : holder.value().getIngredients()) {
                    if (ingredient.isEmpty()) continue;
                    long best = Long.MAX_VALUE;
                    for (ItemStack option : ingredient.getItems()) {
                        Long p = prices.get(option.getItem());
                        if (p != null) best = Math.min(best, p);
                    }
                    if (best == Long.MAX_VALUE) {
                        known = false;
                        break;
                    }
                    any = true;
                    total += best;
                }
                if (known && any) {
                    prices.merge(out.getItem(), Math.max(1, total / out.getCount()), Math::min);
                }
            }
        }

        List<ShopEntry> list = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR || item == MobMoney.HEAD_ITEM.get()) continue;
            String path = BuiltInRegistries.ITEM.getKey(item).getPath();
            if (commandOnly(path)) continue;
            long price = prices.getOrDefault(item, fallback(item));
            if (path.startsWith("netherite_")) {
                Integer diamonds = DIAMONDS.get(path.substring("netherite_".length()));
                // الماس + سبيكة نذرايت (4 قطع خردة + 4 ذهب) + القالب
                if (diamonds != null) {
                    long ingot = 4 * BASE.get("minecraft:netherite_scrap") + 4 * BASE.get("minecraft:gold_ingot");
                    price = diamonds * BASE.get("minecraft:diamond") + ingot + BASE.get("minecraft:netherite_upgrade_smithing_template");
                }
            }
            list.add(entry(new ItemStack(item), price));
        }

        // الجرعات والسهام المسمومة
        Item[] potionItems = {Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION, Items.TIPPED_ARROW};
        long[] potionPrices = {15000, 25000, 250000, 6000};
        for (int i = 0; i < potionItems.length; i++) {
            int n = i;
            BuiltInRegistries.POTION.holders()
                    .filter(potion -> !potion.key().location().getPath().equals("luck"))
                    .forEach(potion -> {
                        String key = potion.key().location().getPath();
                        boolean plain = key.equals("water") || key.equals("mundane") || key.equals("thick") || key.equals("awkward");
                        list.add(entry(PotionContents.createItemStack(potionItems[n], potion), plain ? 3000 : potionPrices[n]));
                    });
        }
        // كتب التطوير: كل سحر بكل مستوياته، والسعر حسب ندرته
        server.registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().forEach(e -> {
            String name = e.key().location().getPath();
            for (int level = 1; level <= e.value().getMaxLevel(); level++) {
                long cents = name.equals("mending") ? 600000L : enchantPerLevel(name) * level;
                list.add(entry(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(e, level)), cents));
            }
        });
        return list;
    }

    /** الخشب المقشور والنحاس المتأكسد والسندان المتشقق يأخذون سعر أصلهم. */
    private static void aliases(Map<Item, Long> prices) {
        for (Item item : BuiltInRegistries.ITEM) {
            if (prices.containsKey(item)) continue;
            String path = BuiltInRegistries.ITEM.getKey(item).getPath();
            String alias = path.replace("stripped_", "").replace("exposed_", "").replace("weathered_", "").replace("oxidized_", "");
            if (path.equals("chipped_anvil") || path.equals("damaged_anvil")) alias = "anvil";
            if (alias.equals(path)) continue;
            Long p = prices.get(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(alias)));
            if (p != null) prices.put(item, p);
        }
    }

    /** سعر المستوى الواحد بالسنت: الشائع أرخص والنادر أغلى. */
    private static long enchantPerLevel(String name) {
        switch (name) {
            case "binding_curse":
            case "vanishing_curse":
                return 20000;
            case "protection": case "sharpness": case "efficiency": case "power": case "piercing":
                return 60000;
            case "fire_protection": case "feather_falling": case "projectile_protection": case "smite":
            case "bane_of_arthropods": case "knockback": case "unbreaking": case "loyalty": case "quick_charge": case "density":
                return 100000;
            case "thorns": case "soul_speed": case "swift_sneak": case "silk_touch": case "infinity": case "channeling":
                return 250000;
            default:
                return 200000;
        }
    }

    private static ShopEntry entry(ItemStack stack, long buy) {
        return new ShopEntry(stack, buy, Math.max(1, buy / 4));
    }

    private static long fallback(Item item) {
        Rarity rarity = new ItemStack(item).getRarity();
        if (rarity == Rarity.EPIC) return 3000000;
        if (rarity == Rarity.RARE) return 300000;
        if (rarity == Rarity.UNCOMMON) return 30000;
        return 2000;
    }
}
