package io.github.bizcub.randomItemSpeedrun.forge;

import io.github.bizcub.randomItemSpeedrun.RandomItemSpeedrun;
import io.github.bizcub.randomItemSpeedrun.client.RandomItemSpeedrunClient;
import io.github.bizcub.randomItemSpeedrun.network.*;
import io.github.bizcub.randomItemSpeedrun.util.Constants;
import io.github.bizcub.randomItemSpeedrun.util.Utils;
import io.github.bizcub.randomItemSpeedrun.platform.PlatformHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;

import java.util.ArrayList;

@Mod(Constants.MOD_ID)
@EventBusSubscriber(modid = Constants.MOD_ID)
public class Forge {

    public static final Channel<CustomPacketPayload> CHANNEL =
            ChannelBuilder
                    .named(Utils.getIdentifier("main"))
                    .networkProtocolVersion(1)
                    .optional()
                    .payloadChannel()
                    .play()
                    .clientbound()
                    .add(AnimationPayloadS2C.TYPE, AnimationPayloadS2C.CODEC, (payload, ctx) -> {
                        ctx.enqueueWork(() -> Minecraft.getInstance().player.displayItemActivation(payload.itemStack()));
                        ctx.setPacketHandled(true);
                    })
                    .add(SpeedrunsPayloadS2C.TYPE, SpeedrunsPayloadS2C.CODEC, (payload, ctx) -> {
                        ctx.enqueueWork(() -> RandomItemSpeedrunClient.speedruns = new ArrayList<>(payload.speedruns()));
                        ctx.setPacketHandled(true);
                    })
                    .add(SoundPayloadS2C.TYPE, SoundPayloadS2C.CODEC, (payload, ctx) -> {
                        ctx.enqueueWork(() -> Minecraft.getInstance().player.playSound(payload.soundEvent(), 1.0F, 1.0F));
                        ctx.setPacketHandled(true);
                    })
                    .add(HUDPayloadS2C.TYPE, HUDPayloadS2C.CODEC, (payload, ctx) -> {
                        ctx.enqueueWork(() -> RandomItemSpeedrunClient.game.update(payload.isStart(), payload.itemStack(), payload.time()));
                        ctx.setPacketHandled(true);
                    })
                    .serverbound()
                    .add(ChangeGameStatusPayloadC2S.TYPE, ChangeGameStatusPayloadC2S.CODEC, (payload, ctx) -> {
                        ctx.enqueueWork(() -> {
                            ServerPlayer sender = ctx.getSender();
                            RandomItemSpeedrun.game.changeGameStatus(sender);
                            var players = sender.level().getServer().getPlayerList().getPlayers();
                            players.forEach(RandomItemSpeedrun::sendSpeedrunsS2C);
                            if (RandomItemSpeedrun.game.isStarted()) {
                                players.forEach(p -> {
                                    RandomItemSpeedrun.sendAnimationS2C(p);
                                    RandomItemSpeedrun.sendSoundS2C(p, SoundEvents.UI_TOAST_IN.value());
                                });
                            }
                        });
                        ctx.setPacketHandled(true);
                    })
                    .build();

    public Forge(FMLJavaModLoadingContext context) {
        PlatformHooks.init(new ForgeHooks());
        RandomItemSpeedrun.init();

        if (FMLEnvironment.dist.isClient()) {
            io.github.bizcub.randomItemSpeedrun.forge.client.Forge.init(context);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent.Post event) {
        RandomItemSpeedrun.serverTick(event.server());
        event.server().getPlayerList().getPlayers().forEach(RandomItemSpeedrun::sendHUDS2C);
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            RandomItemSpeedrun.sendSpeedrunsS2C(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        RandomItemSpeedrun.serverInit(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        RandomItemSpeedrun.serverClose(event.getServer());
    }
}
