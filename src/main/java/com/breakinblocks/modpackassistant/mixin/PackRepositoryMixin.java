package com.breakinblocks.modpackassistant.mixin;

import com.breakinblocks.modpackassistant.packs.PackPolicySource;
import com.breakinblocks.modpackassistant.packs.PolicyRepository;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(PackRepository.class)
public abstract class PackRepositoryMixin implements PolicyRepository {
    @Unique private PackPolicySource modpackassistant$policy;
    @Shadow private List<Pack> selected;
    @Shadow public abstract Pack getPack(String id);

    @Inject(method = "addPackFinder", at = @At("HEAD"), remap = false)
    private void modpackassistant$rememberSource(RepositorySource source, CallbackInfo ci) {
        if (source instanceof PackPolicySource policy) modpackassistant$policy = policy;
    }

    @Override
    public void modpackassistant$setSafeMode(boolean safeMode) {
        if (modpackassistant$policy != null) modpackassistant$policy.setSafeMode(safeMode);
    }

    @Inject(method = "discoverAvailable", at = @At("RETURN"))
    private void modpackassistant$checkIds(CallbackInfoReturnable<Map<String, Pack>> cir) {
        if (modpackassistant$policy != null) modpackassistant$policy.reportMissing(cir.getReturnValue());
    }

    @ModifyReturnValue(method = "rebuildSelected", at = @At("RETURN"))
    private List<Pack> modpackassistant$orderSelection(List<Pack> packs) {
        return modpackassistant$policy == null ? packs : modpackassistant$policy.order(packs);
    }

    @Inject(method = "addPack", at = @At("RETURN"))
    private void modpackassistant$orderAddedPack(String id, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && modpackassistant$policy != null) selected = modpackassistant$policy.order(selected);
    }

    @Inject(method = "removePack", at = @At("HEAD"), cancellable = true)
    private void modpackassistant$keepRequiredPack(String id, CallbackInfoReturnable<Boolean> cir) {
        if (modpackassistant$policy != null && modpackassistant$policy.requires(getPack(id))) cir.setReturnValue(false);
    }
}
