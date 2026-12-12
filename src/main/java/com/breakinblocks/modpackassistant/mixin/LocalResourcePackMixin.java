package com.breakinblocks.modpackassistant.mixin;

import com.breakinblocks.modpackassistant.config.PackConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Pack.class)
abstract class LocalResourcePackMixin {
    @Shadow @Final @Mutable private boolean required;
    @Shadow @Final @Mutable private boolean fixedPosition;
    @Shadow @Final @Mutable private PackCompatibility compatibility;

    @Inject(method = "create", at = @At("RETURN"))
    private static void modpackassistant$applyLocalPolicy(String id, Component title, boolean required,
            Pack.ResourcesSupplier resources, Pack.Info info, PackType type, Pack.Position position, boolean fixed,
            PackSource source, CallbackInfoReturnable<Pack> cir) {
        if (type != PackType.CLIENT_RESOURCES || source != PackSource.DEFAULT || !id.startsWith("file/")) return;
        var policy = PackConfig.resources();
        var created = (LocalResourcePackMixin) (Object) cir.getReturnValue();
        boolean pinned = policy.top().contains(id);
        if (pinned || policy.required().contains(id)) created.required = true;
        if (pinned) created.fixedPosition = true;
        if (policy.compatible().contains(id)) created.compatibility = PackCompatibility.COMPATIBLE;
    }
}
