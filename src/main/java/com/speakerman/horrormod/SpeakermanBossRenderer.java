package com.speakerman.horrormod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SpeakermanBossRenderer extends EntityRenderer<SpeakermanBossEntity> {
    private final BlockRenderDispatcher blockRenderer;

    public SpeakermanBossRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blockRenderer = Minecraft.getInstance().getBlockRenderer();
        this.shadowRadius = 1.4F;
    }

    @Override
    public void render(SpeakermanBossEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);

        poseStack.pushPose();
        // Поворот модели по направлению взгляда босса
        poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));

        float time = entity.tickCount + partialTicks;

        // 1. КРАСНОЕ СФЕРИЧЕСКОЕ ТЕЛО (пересечение кубов красного бетона)
        renderBlockPart(poseStack, buffer, Blocks.RED_CONCRETE.defaultBlockState(), 0.0, 1.2, 0.0, 2.0f, 2.0f, 2.0f, 0, 0, packedLight);
        renderBlockPart(poseStack, buffer, Blocks.RED_TERRACOTTA.defaultBlockState(), 0.0, 1.2, 0.0, 1.9f, 1.9f, 1.9f, 45, 0, packedLight);
        renderBlockPart(poseStack, buffer, Blocks.RED_CONCRETE.defaultBlockState(), 0.0, 1.2, 0.0, 1.85f, 1.85f, 1.85f, 0, 45, packedLight);

        // 2. СВЕТЯЩЕЕСЯ КРАСНОЕ ЯДРО В ЦЕНТРЕ (пульсирует)
        float pulse = 0.75f + (float) Math.sin(time * 0.2f) * 0.1f;
        renderBlockPart(poseStack, buffer, Blocks.REDSTONE_BLOCK.defaultBlockState(), 0.0, 1.25, 0.85, pulse, pulse, 0.4f, 0, 0, 15728880);

        // 3. ГОЛОВА И КОЛОНКИ СВЕРХУ (проигрыватели и редстоун-лампы)
        // Центральный главный динамик
        renderBlockPart(poseStack, buffer, Blocks.JUKEBOX.defaultBlockState(), 0.0, 2.6, 0.1, 0.85f, 0.85f, 0.85f, 0, 0, packedLight);
        renderBlockPart(poseStack, buffer, Blocks.REDSTONE_BLOCK.defaultBlockState(), 0.0, 2.6, 0.35, 0.45f, 0.45f, 0.45f, 0, 0, 15728880);
        // Боковые колонки
        renderBlockPart(poseStack, buffer, Blocks.JUKEBOX.defaultBlockState(), -0.75, 2.5, 0.0, 0.55f, 1.1f, 0.6f, 0, -15, packedLight);
        renderBlockPart(poseStack, buffer, Blocks.JUKEBOX.defaultBlockState(), 0.75, 2.5, 0.0, 0.55f, 1.1f, 0.6f, 0, 15, packedLight);
        // Нижняя панель колонок
        renderBlockPart(poseStack, buffer, Blocks.NOTE_BLOCK.defaultBlockState(), 0.0, 2.05, 0.3, 1.1f, 0.4f, 0.5f, 0, 0, packedLight);

        // 4. ДВЕ РЕАКТИВНЫЕ ТУРБИНЫ ПО БОКАМ (вращаются)
        float turbineSpin = (time * 12.0f) % 360.0f;
        renderBlockPart(poseStack, buffer, Blocks.NETHERITE_BLOCK.defaultBlockState(), -1.35, 2.7, -0.2, 0.65f, 0.85f, 0.85f, turbineSpin, -20, packedLight);
        renderBlockPart(poseStack, buffer, Blocks.NETHERITE_BLOCK.defaultBlockState(), 1.35, 2.7, -0.2, 0.65f, 0.85f, 0.85f, turbineSpin, 20, packedLight);

        // 5. ДВЕ РУЧНЫЕ ПУШКИ С КРАСНЫМИ ПРИЦЕЛАМИ
        // Левая пушка
        renderBlockPart(poseStack, buffer, Blocks.BLACKSTONE.defaultBlockState(), -1.35, 1.1, 0.4, 0.5f, 0.5f, 1.4f, 15, 0, packedLight);
        renderBlockPart(poseStack, buffer, Blocks.REDSTONE_BLOCK.defaultBlockState(), -1.35, 0.95, 1.05, 0.25f, 0.25f, 0.25f, 15, 0, 15728880);
        // Правая пушка
        renderBlockPart(poseStack, buffer, Blocks.BLACKSTONE.defaultBlockState(), 1.35, 1.1, 0.4, 0.5f, 0.5f, 1.4f, 15, 0, packedLight);
        renderBlockPart(poseStack, buffer, Blocks.REDSTONE_BLOCK.defaultBlockState(), 1.35, 0.95, 1.05, 0.25f, 0.25f, 0.25f, 15, 0, 15728880);

        poseStack.popPose();
    }

    private void renderBlockPart(PoseStack poseStack, MultiBufferSource buffer, BlockState state,
                                 double x, double y, double z, float sx, float sy, float sz,
                                 float rotX, float rotY, int light) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        if (rotY != 0) poseStack.mulPose(Axis.YP.rotationDegrees(rotY));
        if (rotX != 0) poseStack.mulPose(Axis.XP.rotationDegrees(rotX));
        poseStack.scale(sx, sy, sz);
        poseStack.translate(-0.5, -0.5, -0.5);

        this.blockRenderer.renderSingleBlock(state, poseStack, buffer, light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(SpeakermanBossEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
