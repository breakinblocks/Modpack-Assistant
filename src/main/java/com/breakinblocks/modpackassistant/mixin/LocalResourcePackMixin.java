package com.breakinblocks.modpackassistant.mixin;

import com.breakinblocks.modpackassistant.config.PackConfig;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Pack.class)
abstract class LocalResourcePackMixin {
    @ModifyArgs(method = "readMetaAndCreate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/packs/repository/Pack;<init>(Lnet/minecraft/server/packs/PackLocationInfo;Lnet/minecraft/server/packs/repository/Pack$ResourcesSupplier;Lnet/minecraft/server/packs/repository/Pack$Metadata;Lnet/minecraft/server/packs/PackSelectionConfig;)V"))
    private static void modpackassistant$applyLocalPolicy(Args args, PackLocationInfo location,
            Pack.ResourcesSupplier resources, PackType type, PackSelectionConfig selection) {
        if (type != PackType.CLIENT_RESOURCES || location.source() != PackSource.DEFAULT || !location.id().startsWith("file/")) return;
        var policy = PackConfig.resources();
        String id = location.id();
        boolean pinned = policy.top().contains(id);
        if (pinned || policy.required().contains(id)) {
            args.set(3, new PackSelectionConfig(true, selection.defaultPosition(), pinned || selection.fixedPosition()));
        }
        if (policy.compatible().contains(id)) {
            Pack.Metadata metadata = args.get(2);
            args.set(2, new Pack.Metadata(metadata.description(), PackCompatibility.COMPATIBLE,
                    metadata.requestedFeatures(), metadata.overlays(), metadata.isHidden()));
        }
    }
}
