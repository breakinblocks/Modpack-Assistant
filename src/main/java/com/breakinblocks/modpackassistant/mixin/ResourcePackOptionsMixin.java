package com.breakinblocks.modpackassistant.mixin;

import com.breakinblocks.modpackassistant.config.PackConfig;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.Options;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Options.class)
abstract class ResourcePackOptionsMixin {
    @Shadow public List<String> resourcePacks;

    @Inject(method = "updateResourcePacks", at = @At("HEAD"))
    private void modpackassistant$rememberPreferences(PackRepository repository, CallbackInfo ci,
            @Share("savedPacks") LocalRef<List<String>> previous) {
        if (!PackConfig.resources().top().isEmpty()) previous.set(List.copyOf(resourcePacks));
    }

    // Vanilla skips fixed entries on save. Retain pins the player had selected before the policy.
    @Inject(method = "updateResourcePacks", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;save()V"))
    private void modpackassistant$keepPreferences(PackRepository repository, CallbackInfo ci,
            @Share("savedPacks") LocalRef<List<String>> previous) {
        List<String> pins = PackConfig.resources().top();
        if (pins.isEmpty()) return;
        int insert = resourcePacks.size();
        for (String saved : previous.get().reversed()) {
            String id = repository.isAvailable(saved) ? saved : "file/" + saved;
            int anchor = resourcePacks.indexOf(id);
            if (anchor >= 0) {
                insert = anchor;
            } else if (pins.contains(id)) {
                Pack pack = repository.getPack(id);
                if (pack != null && pack.isFixedPosition()) resourcePacks.add(insert, id);
            }
        }
    }
}
