package com.breakinblocks.modpackassistant.mixin;

import com.breakinblocks.modpackassistant.packs.PackPolicySource;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.commands.ReloadCommand;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

@Mixin(ReloadCommand.class)
abstract class ReloadCommandMixin {
    @ModifyReturnValue(method = "discoverNewPacks", at = @At("RETURN"))
    private static Collection<String> modpackassistant$keepOptionalPacksDisabled(Collection<String> discovered,
            PackRepository repository, WorldData world, Collection<String> selected) {
        return discovered.stream().filter(id -> selected.contains(id)
                || !PackPolicySource.isOptionalOnly(repository.getPack(id))).toList();
    }
}
