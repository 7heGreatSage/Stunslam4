package com.shieldmace.mixin;

import com.shieldmace.combo.ComboManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void shieldmace$onStartAttack(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = (Minecraft) (Object) this;
        if (ComboManager.getInstance().tryStartCombo(mc)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "runTick", at = @At("HEAD"))
    private void shieldmace$onRunTick(boolean renderLevel, CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        ComboManager.getInstance().onFrame(mc);
    }
}
