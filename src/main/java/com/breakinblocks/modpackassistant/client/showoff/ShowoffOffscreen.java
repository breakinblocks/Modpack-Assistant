package com.breakinblocks.modpackassistant.client.showoff;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.joml.Vector4f;
import org.joml.Vector4fc;

import java.util.function.Consumer;

final class ShowoffOffscreen {
    static final Vector4fc CLEAR_COLOR = new Vector4f(0.0F);
    static final double CLEAR_DEPTH = 0.0;

    private ShowoffOffscreen() {
    }

    static void render(GpuTextureView color, GpuTextureView depth, Consumer<SubmitNodeCollector> submit) {
        SubmitNodeStorage storage = new SubmitNodeStorage();
        GpuTextureView previousColor = RenderSystem.outputColorTextureOverride;
        GpuTextureView previousDepth = RenderSystem.outputDepthTextureOverride;
        RenderSystem.outputColorTextureOverride = color;
        RenderSystem.outputDepthTextureOverride = depth;
        try {
            submit.accept(storage);
            Minecraft.getInstance().gameRenderer.featureRenderDispatcher().renderAllFeatures(storage);
        } finally {
            RenderSystem.outputColorTextureOverride = previousColor;
            RenderSystem.outputDepthTextureOverride = previousDepth;
        }
    }
}
