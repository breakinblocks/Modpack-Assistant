package com.breakinblocks.modpackassistant.mixin;

import com.breakinblocks.modpackassistant.packs.PolicyRepository;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.WorldDataConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(MinecraftServer.class)
abstract class ServerPackSelectionMixin {
    @Shadow public abstract PackRepository getPackRepository();

    // This version opens reload inputs directly, before it commits the selected repository stack.
    @ModifyVariable(method = "reloadResources", at = @At("HEAD"), argsOnly = true)
    private Collection<String> modpackassistant$orderReload(Collection<String> ids) {
        return ((PolicyRepository) getPackRepository()).modpackassistant$reloadOrder(ids);
    }

    @Inject(method = "configurePackRepository", at = @At("HEAD"))
    private static void modpackassistant$configureRecovery(PackRepository repository, DataPackConfig config,
            boolean safeMode, FeatureFlagSet features, CallbackInfoReturnable<WorldDataConfiguration> cir) {
        ((PolicyRepository) repository).modpackassistant$setSafeMode(safeMode);
    }
}
