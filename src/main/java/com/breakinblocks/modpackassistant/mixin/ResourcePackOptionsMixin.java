package com.breakinblocks.modpackassistant.mixin;

import com.breakinblocks.modpackassistant.config.PackConfig;
import net.minecraft.client.Options;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Options.class)
abstract class ResourcePackOptionsMixin {
    @Shadow public List<String> resourcePacks;
    @Unique private List<String> modpackassistant$savedPacks = List.of();

    @Inject(method = "updateResourcePacks", at = @At("HEAD"))
    private void modpackassistant$rememberPreferences(PackRepository repository, CallbackInfo ci) {
        if (!PackConfig.resources().top().isEmpty()) modpackassistant$savedPacks = List.copyOf(resourcePacks);
    }

    // Vanilla skips fixed entries on save. Retain pins the player had selected before the policy.
    @Inject(method = "updateResourcePacks", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;save()V"))
    private void modpackassistant$keepPreferences(PackRepository repository, CallbackInfo ci) {
        List<String> pins = PackConfig.resources().top();
        if (pins.isEmpty()) return;
        int insert = resourcePacks.size();
        for (int i = modpackassistant$savedPacks.size() - 1; i >= 0; i--) {
            String saved = modpackassistant$savedPacks.get(i);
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
