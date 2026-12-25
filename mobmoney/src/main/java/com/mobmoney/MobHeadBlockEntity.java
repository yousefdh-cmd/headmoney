package com.mobmoney;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MobHeadBlockEntity extends BlockEntity {
    private ResourceLocation mob;

    public MobHeadBlockEntity(BlockPos pos, BlockState state) {
        super(MobMoney.HEAD_ENTITY.get(), pos, state);
    }

    /** جزيئات ذهبية كل ثانية؛ الرؤوس النادرة أكثر وهجا. */
    public static void clientTick(Level level, BlockPos pos, BlockState state, MobHeadBlockEntity head) {
        if (head.mob == null || level.getGameTime() % 20 != 0) return;
        long income = MobValues.income(head.mob);
        int count = income >= 250000 ? 14 : income >= 50000 ? 8 : 3;
        for (int i = 0; i < count; i++) {
            level.addParticle(ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.2 + level.random.nextDouble() * 0.6, pos.getY() + 0.3 + level.random.nextDouble() * 0.6,
                    pos.getZ() + 0.2 + level.random.nextDouble() * 0.6, 0, 0.05, 0);
        }
    }

    public ResourceLocation mob() {
        return mob;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (mob != null) tag.putString("mob", mob.toString());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mob = tag.contains("mob") ? ResourceLocation.tryParse(tag.getString("mob")) : null;
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        mob = input.get(MobMoney.MOB.get());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if (mob != null) builder.set(MobMoney.MOB.get(), mob);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
