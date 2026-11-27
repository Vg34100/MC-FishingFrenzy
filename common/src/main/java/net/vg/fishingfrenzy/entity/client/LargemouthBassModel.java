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
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.util.Mth;

/** Generated from bass.bbmodel by fishgen.py; edit the Blockbench model and regenerate. */
//? if >=26.1 {
public class LargemouthBassModel extends EntityModel<LivingEntityRenderState> {
//? } else {
/*public class LargemouthBassModel extends EntityModel<CustomBreedableSchoolingFishEntity> {
*///? }
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            //? if >=26.1 {
            Identifier.fromNamespaceAndPath("fishingfrenzy", "largemouth_bass"), "main");
            //? } else if >=1.21 {
            /*ResourceLocation.fromNamespaceAndPath("fishingfrenzy", "largemouth_bass"), "main");
            *///? } else {
            /*new ResourceLocation("fishingfrenzy", "largemouth_bass"), "main");
            *///? }

    private final ModelPart fish;
    private final ModelPart tail;

    public LargemouthBassModel(ModelPart root) {
        //? if >=26.1 {
        super(root.getChild("body"));
        //? } else {
        //? }
        this.fish = root.getChild("body");
        this.tail = this.fish.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, -4.0F, -4.0F, 3.0F, 6.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(30, 0).addBox(-1.5F, -4.0F, -8.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 14).addBox(-1.5F, 1.0F, -9.0F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(44, 0).addBox(0.0F, -7.0F, -3.0F, 0.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(28, 14).addBox(-3.5F, 1.0F, -3.0F, 2.0F, 0.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(38, 14).addBox(1.5F, 1.0F, -3.0F, 2.0F, 0.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(14, 14).addBox(0.0F, 2.0F, 1.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 22.0F, 0.0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(20, 14).addBox(-1.0F, -2.5F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(22, 0).addBox(0.0F, -4.0F, 2.0F, 0.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 4.0F));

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
