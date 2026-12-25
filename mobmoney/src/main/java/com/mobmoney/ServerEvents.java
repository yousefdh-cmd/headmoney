package com.mobmoney;

import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ServerEvents {
    private ServerEvents() {}

    private static ItemStack head(LivingEntity mob) {
        ItemStack stack = new ItemStack(MobMoney.HEAD_ITEM.get());
        stack.set(MobMoney.MOB.get(), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()));
        return stack;
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity mob = event.getEntity();
        if (!(mob instanceof Mob) || mob instanceof EnderDragon || mob.level().isClientSide) return;
        if (mob.getRandom().nextFloat() < MobValues.dropChance(mob)) {
            event.getDrops().add(new ItemEntity(mob.level(), mob.getX(), mob.getY(), mob.getZ(), head(mob)));
        }
    }

    // التنين لا يسقط أغراضا مثل باقي الموبات، لذلك نعطي رأسه لأقرب لاعب
    @SubscribeEvent
    public static void onDragonGone(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof EnderDragon dragon) || !(event.getLevel() instanceof ServerLevel level)) return;
        if (dragon.getRemovalReason() != Entity.RemovalReason.KILLED) return;
        if (dragon.getRandom().nextFloat() >= MobValues.dropChance(dragon)) return;
        Player player = level.getNearestPlayer(dragon, 300);
        if (player != null) {
            ItemStack stack = head(dragon);
            if (!player.getInventory().add(stack)) player.drop(stack, false);
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 0) return;
        Bank bank = Bank.get(server);
        Map<UUID, Long> incomes = bank.incomes();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            long income = incomes.getOrDefault(player.getUUID(), 0L);
            if (income > 0) bank.add(player.getUUID(), income);
            PacketDistributor.sendToPlayer(player, new Network.Balance(bank.balance(player.getUUID()), income));
        }
    }

    @SubscribeEvent
    public static void onReload(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) Prices.reset();
    }
}
