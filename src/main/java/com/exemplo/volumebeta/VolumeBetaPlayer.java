package com.exemplo.volumebeta;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;

public final class VolumeBetaPlayer {
    private static SoundInstance currentManualInstance;
    private static int currentIndex = -1;

    private VolumeBetaPlayer() {}

    public static void playTrack(Minecraft client, VolumeBetaSounds.Track track) {
        stopAllSilent(client);

        SoundInstance instance = SimpleSoundInstance.forMusic(track.soundEvent());
        currentManualInstance = instance;
        currentIndex = track.ordinal();

        client.getSoundManager().play(instance);

        if (client.player != null) {
            client.player.sendOverlayMessage(Component.literal("♪ Tocando: " + track.displayName()));
        }
    }

    public static void playNext(Minecraft client) {
        VolumeBetaSounds.Track[] tracks = VolumeBetaSounds.Track.values();
        currentIndex = (currentIndex + 1) % tracks.length;
        playTrack(client, tracks[currentIndex]);
    }

    public static void stopAll(Minecraft client) {
        stopAllSilent(client);
        if (client.player != null) {
            client.player.sendOverlayMessage(Component.literal("♪ Música parada"));
        }
    }

    private static void stopAllSilent(Minecraft client) {
        if (currentManualInstance != null) {
            client.getSoundManager().stop(currentManualInstance);
            currentManualInstance = null;
        }
        client.getMusicManager().stopPlaying();
    }

    public static boolean isManualTrackPlaying() {
        if (currentManualInstance == null) {
            return false;
        }
        return Minecraft.getInstance().getSoundManager().isActive(currentManualInstance);
    }
}