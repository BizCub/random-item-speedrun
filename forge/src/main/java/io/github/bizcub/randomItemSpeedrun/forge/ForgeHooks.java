package io.github.bizcub.randomItemSpeedrun.forge;

import io.github.bizcub.randomItemSpeedrun.platform.PlatformHooks;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.PacketDistributor;

public class ForgeHooks implements PlatformHooks {

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.isLoaded(modId);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        Forge.CHANNEL.send(payload, PacketDistributor.PLAYER.with(player));
    }
}
