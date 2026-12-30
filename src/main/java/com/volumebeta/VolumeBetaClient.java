package com.volumebeta;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VolumeBetaClient implements ClientModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger(VolumeBetaTracks.MOD_ID);

    public static boolean enabled = true;
    public static boolean paused = false;
    public static VolumeBetaTracks.Track currentTrack = null;
    private static int currentIndex = -1;

    private static KeyMapping nextTrackKey;
    private static KeyMapping pauseTrackKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(VolumeBetaTracks.MOD_ID, "controls")
        );

        nextTrackKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.volumebeta.next",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_F7,
                category
        ));

        pauseTrackKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.volumebeta.pause",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_F8,
                category
        ));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                VolumeBetaCommands.register(dispatcher)
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (nextTrackKey.consumeClick()) {
                playNextTrack(client);
            }
            while (pauseTrackKey.consumeClick()) {
                togglePause(client);
            }
        });

        LOGGER.info("Volume Beta in Survival carregado com {} faixas.", VolumeBetaTracks.ALL_TRACKS.size());
    }

    public static void playTrack(Minecraft client, VolumeBetaTracks.Track track) {
        if (track == null) return;
        paused = false;
        currentTrack = track;
        currentIndex = VolumeBetaTracks.ALL_TRACKS.indexOf(track);

        Music music = track.toMusic(600, 2400, true);
        client.getMusicManager().stopPlaying();
        client.getMusicManager().startPlaying(music);
        notifyPlayer(client, "♪ Tocando: " + track.displayName());
    }

    public static void playNextTrack(Minecraft client) {
        currentIndex = (currentIndex + 1) % VolumeBetaTracks.ALL_TRACKS.size();
        playTrack(client, VolumeBetaTracks.ALL_TRACKS.get(currentIndex));
    }

    public static void playRandomTrack(Minecraft client) {
        VolumeBetaTracks.Track next = VolumeBetaTracks.pickRandom(
                client.level != null ? client.level.getRandom() : net.minecraft.util.RandomSource.create(),
                currentTrack
        );
        playTrack(client, next);
    }

    public static void stopMusic(Minecraft client) {
        paused = true;
        client.getMusicManager().stopPlaying();
        notifyPlayer(client, "■ Volume Beta pausado");
    }

    public static void togglePause(Minecraft client) {
        if (!paused) {
            stopMusic(client);
        } else {
            paused = false;
            if (currentTrack != null) {
                playTrack(client, currentTrack);
            } else {
                playRandomTrack(client);
            }
        }
    }

    public static void toggleEnabled(Minecraft client) {
        enabled = !enabled;
        if (!enabled) {
            client.getMusicManager().stopPlaying();
            notifyPlayer(client, "Volume Beta no Survival: DESATIVADO");
        } else {
            paused = false;
            notifyPlayer(client, "Volume Beta no Survival: ATIVADO");
        }
    }

    public static void notifyPlayer(Minecraft client, String message) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(message), true);
        }
    }
}