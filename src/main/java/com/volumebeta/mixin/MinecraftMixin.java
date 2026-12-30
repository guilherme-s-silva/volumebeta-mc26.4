package com.volumebeta.mixin;

import com.volumebeta.VolumeBetaClient;
import com.volumebeta.VolumeBetaTracks;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "getSituationalMusic", at = @At("RETURN"), cancellable = true)
    private void volumebeta$replaceSurvivalMusic(CallbackInfoReturnable<Music> cir) {
        if (!VolumeBetaClient.enabled || VolumeBetaClient.paused) {
            return;
        }

        Minecraft self = (Minecraft) (Object) this;
        if (self.player == null || self.level == null || self.gameMode == null) {
            return;
        }

        if (self.gameMode.getPlayerMode() == GameType.SURVIVAL) {
            // Reaproveita a faixa atual se já estiver selecionada; sorteia outra ao iniciar/trocar
            if (VolumeBetaClient.currentTrack == null) {
                VolumeBetaClient.currentTrack = VolumeBetaTracks.pickRandom(self.level.getRandom(), null);
            }
            // Intervalo entre músicas (em ticks: 600 = 30s, 3600 = 3 min)
            Music volumeBetaMusic = VolumeBetaClient.currentTrack.toMusic(600, 3600, false);
            cir.setReturnValue(volumeBetaMusic);
        }
    }
}