package com.breakinblocks.modpackassistant.mixin;

import com.breakinblocks.modpackassistant.packs.PolicyRepository;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.WorldDataConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftServer.class)
abstract class ServerPackSelectionMixin {
    @Inject(method = "configurePackRepository", at = @At("HEAD"))
    private static void modpackassistant$configureRecovery(PackRepository repository, WorldDataConfiguration config,
            boolean initializing, boolean safeMode, CallbackInfoReturnable<WorldDataConfiguration> cir) {
        ((PolicyRepository) repository).modpackassistant$setSafeMode(safeMode);
    }
}
