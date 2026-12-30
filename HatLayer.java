package com.mirage;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class HatLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public HatLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) { super(parent); }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float yRot, float xRot) {
        var player = Minecraft.getInstance().player;
        // Only your own character, and not while invisible.
        if (player == null || state.id != player.getId() || state.isInvisible || Hat.selected == Hat.NONE) return;

        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        for (Hat.Box box : Hat.selected.boxes) {
            pose.pushPose();
            // Model space has y pointing down; the top of the head is 8 pixels up.
            pose.translate(box.x() / 16, -(8 + box.y() + box.h()) / 16, box.z() / 16);
            pose.scale(box.w() / 16, box.h() / 16, box.d() / 16);
            collector.submitBlock(pose, box.state(), light,
                    OverlayTexture.NO_OVERLAY, state.outlineColor);
            pose.popPose();
        }
        pose.popPose();
    }
}
