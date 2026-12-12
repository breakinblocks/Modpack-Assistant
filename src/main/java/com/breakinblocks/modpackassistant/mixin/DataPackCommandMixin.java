package com.breakinblocks.modpackassistant.mixin;

import com.breakinblocks.modpackassistant.packs.PackPolicySource;
import com.breakinblocks.modpackassistant.util.Messages;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.DataPackCommand;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DataPackCommand.class)
abstract class DataPackCommandMixin {
    @Inject(method = "disablePack", at = @At("HEAD"), cancellable = true)
    private static void modpackassistant$checkRequired(CommandSourceStack source, Pack pack, CallbackInfoReturnable<Integer> cir) {
        if (PackPolicySource.isGlobal(pack) && pack.isRequired()) {
            source.sendFailure(Messages.PACK_REQUIRED.get(pack.getId()));
            cir.setReturnValue(0);
        }
    }
}
