package com.shioh.sengoku.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.shioh.sengoku.Constants;
import com.shioh.sengoku.client.MistFogState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class MistWallRenderer {
    private static final int LAT_SEGMENTS = 16;
    private static final int LON_SEGMENTS = 32;
    private static final int SHELLS = 5;
    private static final float FEATHER_THICKNESS = 24.0F;

    // NeoForge port: Fabric's WorldRenderEvents.AFTER_TRANSLUCENT is replaced by RenderLevelStageEvent
    // (game bus) filtered to Stage.AFTER_TRANSLUCENT_BLOCKS in the @EventBusSubscriber handler below.
    // Kept as a no-op for the client-core call site; registration is not duplicated here.
    public static void register() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            render(event);
        }
    }

    private static void render(RenderLevelStageEvent context) {
        float strength = MistFogState.mistStrength;
        if (!(strength <= 0.001F)) {
            Camera camera = context.getCamera();
            Vec3 camPos = camera.getPosition();
            Minecraft minecraft = Minecraft.getInstance();
            ClientLevel world = minecraft.level;
            if (world == null) {
                return;
            }

            int renderDistanceChunks = minecraft.options.getEffectiveRenderDistance();
            float outerRadius = renderDistanceChunks * 16 - 8.0F;
            long dayTime = world.getDayTime() % 24000L;
            float angle = (float)(dayTime - 6000L) / 24000.0F * (float) (Math.PI * 2);
            float brightness = (Mth.cos(angle) + 1.0F) / 2.0F;
            float r = Mth.lerp(brightness, 0.25F, 0.85F);
            float g = Mth.lerp(brightness, 0.28F, 0.87F);
            float b = Mth.lerp(brightness, 0.35F, 0.87F);
            // Same matrix the Fabric WorldRenderContext#positionMatrix() exposed: world -> camera-relative.
            Matrix4f matrix = context.getModelViewMatrix();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            Tesselator tesselator = Tesselator.getInstance();

            for (int shell = 0; shell < 5; shell++) {
                float t = (shell + 1) / 5.0F;
                float shellRadius = outerRadius - 24.0F + 24.0F * t;
                float shellAlpha = strength * 0.35F * (t * t + 0.15F);

                for (int lat = 0; lat < 16; lat++) {
                    double theta1 = Math.PI * lat / 16.0;
                    double theta2 = Math.PI * (lat + 1) / 16.0;
                    BufferBuilder buffer = tesselator.begin(Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);

                    for (int lon = 0; lon <= 32; lon++) {
                        double phi = (Math.PI * 2) * lon / 32.0;
                        float x1 = (float)(Math.sin(theta1) * Math.cos(phi) * shellRadius);
                        float y1 = (float)(Math.cos(theta1) * shellRadius);
                        float z1 = (float)(Math.sin(theta1) * Math.sin(phi) * shellRadius);
                        float x2 = (float)(Math.sin(theta2) * Math.cos(phi) * shellRadius);
                        float y2 = (float)(Math.cos(theta2) * shellRadius);
                        float z2 = (float)(Math.sin(theta2) * Math.sin(phi) * shellRadius);
                        buffer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, shellAlpha);
                        buffer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, shellAlpha);
                    }

                    BufferUploader.drawWithShader(buffer.buildOrThrow());
                }
            }

            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }
}
