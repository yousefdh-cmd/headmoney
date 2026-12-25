package com.mobmoney;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** رصيد اللاعبين والرؤوس الموضوعة. يحفظ مع العالم. */
public class Bank extends SavedData {
    private record Head(UUID owner, ResourceLocation mob) {}

    private final Map<UUID, Long> money = new HashMap<>();
    private final Map<GlobalPos, Head> heads = new HashMap<>();

    public static Bank get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(Bank::new, Bank::load), "mobmoney");
    }

    public long balance(UUID player) {
        return money.getOrDefault(player, 0L);
    }

    public void add(UUID player, long cents) {
        money.merge(player, cents, Long::sum);
        setDirty();
    }

    public void addHead(GlobalPos pos, UUID owner, ResourceLocation mob) {
        heads.put(pos, new Head(owner, mob));
        setDirty();
    }

    public void removeHead(GlobalPos pos) {
        if (heads.remove(pos) != null) setDirty();
    }

    public Map<UUID, Long> incomes() {
        Map<UUID, Long> result = new HashMap<>();
        for (Head head : heads.values()) {
            result.merge(head.owner(), MobValues.income(head.mob()), Long::sum);
        }
        return result;
    }

    private static Bank load(CompoundTag tag, HolderLookup.Provider registries) {
        Bank bank = new Bank();
        for (Tag t : tag.getList("money", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            bank.money.put(c.getUUID("player"), c.getLong("cents"));
        }
        for (Tag t : tag.getList("heads", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            GlobalPos pos = GlobalPos.of(
                    ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(c.getString("dim"))),
                    BlockPos.of(c.getLong("pos")));
            bank.heads.put(pos, new Head(c.getUUID("owner"), ResourceLocation.parse(c.getString("mob"))));
        }
        return bank;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag moneyList = new ListTag();
        money.forEach((player, cents) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("player", player);
            c.putLong("cents", cents);
            moneyList.add(c);
        });
        ListTag headList = new ListTag();
        heads.forEach((pos, head) -> {
            CompoundTag c = new CompoundTag();
            c.putString("dim", pos.dimension().location().toString());
            c.putLong("pos", pos.pos().asLong());
            c.putUUID("owner", head.owner());
            c.putString("mob", head.mob().toString());
            headList.add(c);
        });
        tag.put("money", moneyList);
        tag.put("heads", headList);
        return tag;
    }
}
