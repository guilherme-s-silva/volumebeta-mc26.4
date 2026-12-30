package com.exemplo.volumebeta;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Arrays;
import java.util.stream.Collectors;

public class VolumeBetaClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(VolumeBetaSounds.MOD_ID, "main"));

    private static KeyMapping nextTrackKey;
    private static KeyMapping stopTrackKey;

    @Override
    public void onInitializeClient() {
        VolumeBetaConfig.load();

        nextTrackKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.volumebeta.next", InputConstants.KEY_F7, CATEGORY),
                KeyMappingContext.IN_GAME
        );

        stopTrackKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.volumebeta.stop", InputConstants.KEY_F8, CATEGORY),
                KeyMappingContext.IN_GAME
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (nextTrackKey.consumeClick()) {
                VolumeBetaPlayer.playNext(client);
            }
            while (stopTrackKey.consumeClick()) {
                VolumeBetaPlayer.stopAll(client);
            }
        });

        registerCommands();
    }

    private void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
            // Subcomandos literais evitam StringArgument e crashes de SuggestProvider na 26.4
            var playNode = ClientCommands.literal("play");
            for (VolumeBetaSounds.Track track : VolumeBetaSounds.Track.values()) {
                playNode.then(ClientCommands.literal(track.commandId())
                        .executes(ctx -> {
                            VolumeBetaPlayer.playTrack(ctx.getSource().getClient(), track);
                            return 1;
                        })
                );
            }

            dispatcher.register(ClientCommands.literal("volumebeta")
                    .then(playNode)
                    .then(ClientCommands.literal("next")
                            .executes(ctx -> {
                                VolumeBetaPlayer.playNext(ctx.getSource().getClient());
                                return 1;
                            })
                    )
                    .then(ClientCommands.literal("stop")
                            .executes(ctx -> {
                                VolumeBetaPlayer.stopAll(ctx.getSource().getClient());
                                return 1;
                            })
                    )
                    .then(ClientCommands.literal("toggle")
                            .executes(ctx -> {
                                boolean novoEstado = !VolumeBetaConfig.isAutoPlayEnabled();
                                VolumeBetaConfig.setAutoPlayEnabled(novoEstado);
                                Minecraft client = ctx.getSource().getClient();
                                if (!novoEstado) {
                                    client.getMusicManager().stopPlaying();
                                }
                                String status = novoEstado ? "ATIVADA" : "DESATIVADA";
                                ctx.getSource().sendFeedback(
                                        Component.literal("Rotação automática do Volume Beta: " + status)
                                );
                                return 1;
                            })
                    )
                    .then(ClientCommands.literal("list")
                            .executes(ctx -> {
                                String lista = Arrays.stream(VolumeBetaSounds.Track.values())
                                        .map(VolumeBetaSounds.Track::commandId)
                                        .collect(Collectors.joining(", "));
                                ctx.getSource().sendFeedback(Component.literal("Faixas disponíveis: " + lista));
                                return 1;
                            })
                    )
            );
        });
    }
}