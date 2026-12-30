package com.volumebeta.mixin;

import com.volumebeta.VolumeBetaClient;
import com.volumebeta.VolumeBetaTracks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public class MusicManagerMixin {

    @Shadow
    private @Nullable SoundInstance currentMusic;

    private boolean volumebeta$wasPlaying = false;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void volumebeta$handlePauseAndShuffle(CallbackInfo ci) {
        if (VolumeBetaClient.paused) {
            ci.cancel();
            return;
        }

        boolean isPlayingNow = (this.currentMusic != null);
        if (volumebeta$wasPlaying && !isPlayingNow && VolumeBetaClient.enabled) {
            Minecraft client = Minecraft.getInstance();
            if (client.level != null) {
                VolumeBetaClient.currentTrack = VolumeBetaTracks.pickRandom(
                        client.level.getRandom(),
                        VolumeBetaClient.currentTrack
                );
            }
        }
        volumebeta$wasPlaying = isPlayingNow;
    }
}