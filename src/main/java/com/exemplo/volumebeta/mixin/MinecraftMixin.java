package com.exemplo.volumebeta.mixin;

import com.exemplo.volumebeta.VolumeBetaConfig;
import com.exemplo.volumebeta.VolumeBetaSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public LocalPlayer player;

    @Inject(method = "getSituationalMusic", at = @At("RETURN"), cancellable = true)
    private void volumebeta$allowInSurvival(CallbackInfoReturnable<Music> cir) {
        if (!VolumeBetaConfig.isAutoPlayEnabled() || this.player == null) {
            return;
        }

        Music current = cir.getReturnValue();
        if (current == Musics.MENU
                || current == Musics.CREDITS
                || current == Musics.END_BOSS
                || current == Musics.UNDER_WATER) {
            return;
        }

        if (this.player.level().dimension() == Level.OVERWORLD) {
            cir.setReturnValue(VolumeBetaSounds.SURVIVAL_BETA_MUSIC);
        }
    }
}