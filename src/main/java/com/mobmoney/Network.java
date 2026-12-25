package com.mobmoney;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class Network {
    private Network() {}

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String name) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(MobMoney.ID, name));
    }

    public record Open() implements CustomPacketPayload {
        static final CustomPacketPayload.Type<Open> TYPE = Network.type("open");
        static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.unit(new Open());
        @Override public CustomPacketPayload.Type<Open> type() { return TYPE; }
    }

    public record Shop(List<ShopEntry> entries) implements CustomPacketPayload {
        static final CustomPacketPayload.Type<Shop> TYPE = Network.type("shop");
        static final StreamCodec<RegistryFriendlyByteBuf, Shop> CODEC = StreamCodec.of(
                (buf, shop) -> {
                    buf.writeVarInt(shop.entries().size());
                    for (ShopEntry e : shop.entries()) {
                        ItemStack.STREAM_CODEC.encode(buf, e.stack());
                        buf.writeVarLong(e.buy());
                        buf.writeVarLong(e.sell());
                    }
                },
                buf -> {
                    int size = buf.readVarInt();
                    List<ShopEntry> list = new ArrayList<>(size);
                    for (int i = 0; i < size; i++) {
                        list.add(new ShopEntry(ItemStack.STREAM_CODEC.decode(buf), buf.readVarLong(), buf.readVarLong()));
                    }
                    return new Shop(list);
                });
        @Override public CustomPacketPayload.Type<Shop> type() { return TYPE; }
    }

    public record Balance(long money, long income) implements CustomPacketPayload {
        static final CustomPacketPayload.Type<Balance> TYPE = Network.type("balance");
        static final StreamCodec<RegistryFriendlyByteBuf, Balance> CODEC = StreamCodec.of(
                (buf, b) -> { buf.writeVarLong(b.money()); buf.writeVarLong(b.income()); },
                buf -> new Balance(buf.readVarLong(), buf.readVarLong()));
        @Override public CustomPacketPayload.Type<Balance> type() { return TYPE; }
    }

    public record Buy(int index, boolean stack) implements CustomPacketPayload {
        static final CustomPacketPayload.Type<Buy> TYPE = Network.type("buy");
        static final StreamCodec<RegistryFriendlyByteBuf, Buy> CODEC = StreamCodec.of(
                (buf, b) -> { buf.writeVarInt(b.index()); buf.writeBoolean(b.stack()); },
                buf -> new Buy(buf.readVarInt(), buf.readBoolean()));
        @Override public CustomPacketPayload.Type<Buy> type() { return TYPE; }
    }

    public record Sell(int slot, boolean stack) implements CustomPacketPayload {
        static final CustomPacketPayload.Type<Sell> TYPE = Network.type("sell");
        static final StreamCodec<RegistryFriendlyByteBuf, Sell> CODEC = StreamCodec.of(
                (buf, s) -> { buf.writeVarInt(s.slot()); buf.writeBoolean(s.stack()); },
                buf -> new Sell(buf.readVarInt(), buf.readBoolean()));
        @Override public CustomPacketPayload.Type<Sell> type() { return TYPE; }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1");
        r.playToClient(Shop.TYPE, Shop.CODEC, (data, ctx) -> ClientData.receiveShop(data.entries()));
        r.playToClient(Balance.TYPE, Balance.CODEC, (data, ctx) -> ClientData.receiveBalance(data.money(), data.income()));
        r.playToServer(Open.TYPE, Open.CODEC, (data, ctx) -> {
            if (ctx.player() instanceof ServerPlayer p) {
                sendBalance(p);
                PacketDistributor.sendToPlayer(p, new Shop(Prices.get(p.server)));
            }
        });
        r.playToServer(Buy.TYPE, Buy.CODEC, (data, ctx) -> {
            if (ctx.player() instanceof ServerPlayer p) buy(p, data);
        });
        r.playToServer(Sell.TYPE, Sell.CODEC, (data, ctx) -> {
            if (ctx.player() instanceof ServerPlayer p) sell(p, data);
        });
    }

    private static void sendBalance(ServerPlayer p) {
        Bank bank = Bank.get(p.server);
        long income = bank.incomes().getOrDefault(p.getUUID(), 0L);
        PacketDistributor.sendToPlayer(p, new Balance(bank.balance(p.getUUID()), income));
    }

    private static void buy(ServerPlayer p, Buy data) {
        List<ShopEntry> entries = Prices.get(p.server);
        if (data.index() < 0 || data.index() >= entries.size()) return;
        ShopEntry e = entries.get(data.index());
        int count = data.stack() ? e.stack().getMaxStackSize() : 1;
        long cost = e.buy() * count;
        Bank bank = Bank.get(p.server);
        if (bank.balance(p.getUUID()) < cost) {
            p.displayClientMessage(Component.translatable("mobmoney.poor"), true);
            return;
        }
        bank.add(p.getUUID(), -cost);
        ItemStack stack = e.stack().copyWithCount(count);
        if (!p.getInventory().add(stack)) p.drop(stack, false);
        sendBalance(p);
    }

    private static void sell(ServerPlayer p, Sell data) {
        if (data.slot() < 0 || data.slot() >= p.getInventory().getContainerSize()) return;
        ItemStack stack = p.getInventory().getItem(data.slot());
        long value = ShopEntry.sellValue(Prices.get(p.server), stack);
        if (value <= 0) return;
        int count = data.stack() ? stack.getCount() : 1;
        stack.shrink(count);
        p.getInventory().setChanged();
        Bank.get(p.server).add(p.getUUID(), value * count);
        sendBalance(p);
    }
}
