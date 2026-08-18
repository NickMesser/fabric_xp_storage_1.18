package com.notker.xp_storage.blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.notker.xp_storage.XpFunctions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class StorageBlockEntityRenderer implements BlockEntityRenderer<StorageBlockEntity, ObeliskRenderState> {

    private final ItemModelResolver itemModelResolver;

    public StorageBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public ObeliskRenderState createRenderState() {
        return new ObeliskRenderState();
    }

    @Override
    public void extractRenderState(StorageBlockEntity entity, ObeliskRenderState state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderState.extractBase(entity, state, crumbling);

        state.text = null;
        HitResult hit = Minecraft.getInstance().hitResult;
        if (hit != null && hit.getType() == HitResult.Type.BLOCK && hit instanceof BlockHitResult blockHit
                && blockHit.getBlockPos().equals(entity.getBlockPos())) {
            state.text = XpFunctions.xp_to_text(entity.getContainerExperience());
        }
        state.distanceSq = cameraPos.distanceToSqr(Vec3.atCenterOf(entity.getBlockPos()));

        boolean charged = entity.getBlockState().hasProperty(StorageBlock.CHARGED)
                && entity.getBlockState().getValue(StorageBlock.CHARGED);
        state.showItem = (charged || entity.vacuum) && entity.getLevel() != null;
        if (state.showItem) {
            long time = entity.getLevel().getGameTime();
            state.spinDegrees = (time + partialTick) * 3f;
            state.bobOffset = (float) (Math.sin((time + partialTick) / 20.0) / 10.0);
            ItemStack displayItem = new ItemStack(entity.vacuum ? Items.HOPPER : Items.ENCHANTED_BOOK);
            itemModelResolver.updateForTopItem(state.item, displayItem, ItemDisplayContext.GROUND, entity.getLevel(), null, 0);
        }
    }

    @Override
    public void submit(ObeliskRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.text != null) {
            // vanilla nametag pipeline: handles billboarding, centering and the see through pass
            collector.submitNameTag(poseStack, new Vec3(0.5, 1.2, 0.5), 0, state.text, true, state.lightCoords, state.distanceSq, camera);
        }

        if (state.showItem) {
            poseStack.pushPose();
            poseStack.translate(0.5f, 0.4f + state.bobOffset, 0.5f);
            poseStack.mulPose(Axis.YP.rotationDegrees(state.spinDegrees));
            state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }
}
