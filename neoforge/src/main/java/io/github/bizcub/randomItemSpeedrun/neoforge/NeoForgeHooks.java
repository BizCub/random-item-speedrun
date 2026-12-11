package io.github.bizcub.randomItemSpeedrun.neoforge;

import io.github.bizcub.randomItemSpeedrun.platform.PlatformHooks;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

public class NeoForgeHooks implements PlatformHooks {
    public static final NeoForgeHooks INSTANCE = new NeoForgeHooks();

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }
}
