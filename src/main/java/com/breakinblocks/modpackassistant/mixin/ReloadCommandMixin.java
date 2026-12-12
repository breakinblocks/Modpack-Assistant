package com.breakinblocks.modpackassistant.mixin;

import com.breakinblocks.modpackassistant.packs.PackPolicySource;
import net.minecraft.server.commands.ReloadCommand;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(ReloadCommand.class)
abstract class ReloadCommandMixin {
    @Inject(method = "discoverNewPacks", at = @At("RETURN"), cancellable = true)
    private static void modpackassistant$keepOptionalPacksDisabled(PackRepository repository, WorldData world,
            Collection<String> selected, CallbackInfoReturnable<Collection<String>> cir) {
        cir.setReturnValue(cir.getReturnValue().stream().filter(id -> selected.contains(id)
                || !PackPolicySource.isOptionalOnly(repository.getPack(id))).toList());
    }
}
