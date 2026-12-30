package com.volumebeta;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.stream.Collectors;

public final class VolumeBetaCommands {

    private VolumeBetaCommands() {}

    private static LiteralArgumentBuilder<FabricClientCommandSource> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        LiteralArgumentBuilder<FabricClientCommandSource> playNode = literal("play");

        for (VolumeBetaTracks.Track track : VolumeBetaTracks.ALL_TRACKS) {
            playNode.then(literal(track.id())
                    .executes(ctx -> {
                        Minecraft client = Minecraft.getInstance();
                        VolumeBetaClient.playTrack(client, track);
                        return 1;
                    }));
        }

        dispatcher.register(literal("volumebeta")
                .executes(ctx -> {
                    String status = VolumeBetaClient.enabled ? "ativado" : "desativado";
                    String atual = VolumeBetaClient.currentTrack != null ? VolumeBetaClient.currentTrack.displayName() : "nenhuma";
                    ctx.getSource().sendFeedback(Component.literal(
                            "[VolumeBeta] Modo Survival: " + status + " | Faixa atual: " + atual + " | Use /volumebeta list"
                    ));
                    return 1;
                })
                .then(playNode)
                .then(literal("next")
                        .executes(ctx -> {
                            VolumeBetaClient.playNextTrack(Minecraft.getInstance());
                            return 1;
                        }))
                .then(literal("random")
                        .executes(ctx -> {
                            VolumeBetaClient.playRandomTrack(Minecraft.getInstance());
                            return 1;
                        }))
                .then(literal("stop")
                        .executes(ctx -> {
                            VolumeBetaClient.stopMusic(Minecraft.getInstance());
                            return 1;
                        }))
                .then(literal("toggle")
                        .executes(ctx -> {
                            VolumeBetaClient.toggleEnabled(Minecraft.getInstance());
                            return 1;
                        }))
                .then(literal("list")
                        .executes(ctx -> {
                            String names = VolumeBetaTracks.ALL_TRACKS.stream()
                                    .map(VolumeBetaTracks.Track::id)
                                    .collect(Collectors.joining(", "));
                            ctx.getSource().sendFeedback(Component.literal("Faixas disponíveis: " + names));
                            return 1;
                        }))
        );
    }
}