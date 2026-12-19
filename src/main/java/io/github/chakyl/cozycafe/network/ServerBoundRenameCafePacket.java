package io.github.chakyl.cozycafe.network;

import io.github.chakyl.cozycafe.blockentities.CafeManagerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;


public class ServerBoundRenameCafePacket implements EvilPacketsIHateThem.ServerHandled {
    private final BlockPos pos;
    private final String name;

    public ServerBoundRenameCafePacket(BlockPos pos, String name) {
        this.pos = pos;
        this.name = name;
    }

    public ServerBoundRenameCafePacket(FriendlyByteBuf buffer) {
        this.pos = buffer.readBlockPos();
        this.name = buffer.readUtf(128);
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.pos);
        buffer.writeUtf(this.name, 128);
    }

    @Override
    public void handle(ServerPlayer player) {
        if (player == null) return;
        ServerLevel level = player.serverLevel();
        if (!level.isLoaded(this.pos)) return;
        BlockEntity cafeManager = level.getBlockEntity(this.pos);
        if (cafeManager instanceof CafeManagerBlockEntity cafeManagerBlockEntity && io.github.chakyl.cozycafe.util.CafeAccess.checkManage(player, cafeManagerBlockEntity)) {
            String clean = this.name.trim().replaceAll("[\\p{Cntrl}§]", "");
            if (clean.isEmpty()) return;
            if (clean.codePointCount(0, clean.length()) > 32) {
                clean = clean.substring(0, clean.offsetByCodePoints(0, 32));
            }
            cafeManagerBlockEntity.setCafeName(clean);
        }
    }
}
