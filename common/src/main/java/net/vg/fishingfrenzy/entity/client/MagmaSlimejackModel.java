package net.vg.fishingfrenzy.entity.client;

import net.minecraft.client.model.EntityModel;
//? if >=26.1 {
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//? } else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.vg.fishingfrenzy.entity.mob.CustomBreedableSchoolingFishEntity;
*///? }
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
//? if >=26.1 {
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.util.Mth;

/** Slimejack body with a magma-cube shell; the core and cracks glow (textures/entity/magma_slimejack_glow.png). */
//? if >=26.1 {
public class MagmaSlimejackModel extends EntityModel<LivingEntityRenderState> {
//? } else {
/*public class MagmaSlimejackModel extends EntityModel<CustomBreedableSchoolingFishEntity> {
*///? }
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            //? if >=26.1 {
            Identifier.fromNamespaceAndPath("fishingfrenzy", "magma_slimejack"), "main");
            //? } else if >=1.21 {
            /*ResourceLocation.fromNamespaceAndPath("fishingfrenzy", "magma_slimejack"), "main");
            *///? } else {
            /*new ResourceLocation("fishingfrenzy", "magma_slimejack"), "main");
            *///? }

    private final ModelPart fish;
    private final ModelPart tail;

    public MagmaSlimejackModel(ModelPart root) {
        // The shell texture is partly see-through, showing the glowing core.
        //? if >=26.1 {
        super(root.getChild("body"), RenderTypes::entityTranslucent);
        //? } else {
        /*super(RenderType::entityTranslucent);
        *///? }
        this.fish = root.getChild("body");
        this.tail = this.fish.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, -3.0F, -4.0F, 5.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(26, 0).addBox(-1.5F, -2.0F, -3.0F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.0F))
                        .texOffs(50, 0).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 13).addBox(-4.5F, 2.0F, -2.0F, 2.0F, 0.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(10, 13).addBox(2.5F, 2.0F, -2.0F, 2.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 22.0F, 0.0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(42, 0).addBox(0.0F, -2.5F, 0.0F, 0.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 4.0F));

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    //? if >=26.1 {
    private void applySwimmingAnimation(LivingEntityRenderState state) {
        float swimWave = Mth.sin(state.ageInTicks * 0.6F);
        float swimScale = state.isInWater ? 1.0F : 1.4F;
    //? } else {
    /*private void applySwimmingAnimation(CustomBreedableSchoolingFishEntity entity, float ageInTicks) {
        float swimWave = Mth.sin(ageInTicks * 0.6F);
        float swimScale = entity.isInWater() ? 1.0F : 1.4F;
    *///? }
        this.fish.yRot += -0.05F * swimWave * swimScale;
        this.tail.yRot += -0.30F * swimWave * swimScale;
    }

    @Override
    //? if >=26.1 {
    public void setupAnim(LivingEntityRenderState state) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.applySwimmingAnimation(state);
    //? } else if >=1.21 {
    /*public void setupAnim(CustomBreedableSchoolingFishEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.fish.getAllParts().forEach(ModelPart::resetPose);
        this.applySwimmingAnimation(entity, ageInTicks);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
        this.fish.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
    *///? } else {
    /*public void setupAnim(CustomBreedableSchoolingFishEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.fish.getAllParts().forEach(ModelPart::resetPose);
        this.applySwimmingAnimation(entity, ageInTicks);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.fish.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    *///? }
    }
}
