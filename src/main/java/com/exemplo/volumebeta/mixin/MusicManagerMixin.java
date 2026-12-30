package com.exemplo.volumebeta.mixin;

import com.exemplo.volumebeta.VolumeBetaPlayer;
import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public abstract class MusicManagerMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void volumebeta$pauseDuringManualPlay(CallbackInfo ci) {
        if (VolumeBetaPlayer.isManualTrackPlaying()) {
            ci.cancel();
        }
    }
}