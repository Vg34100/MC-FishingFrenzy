package net.vg.fishingfrenzy.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Generated from bonefish.bbmodel by fishgen.py; edit the Blockbench model and regenerate. */
public class BonefishModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("fishingfrenzy", "bonefish"), "main");

    private final ModelPart fish;
    private final ModelPart tail;

    public BonefishModel(ModelPart root) {
        super(root.getChild("root"));
        this.fish = root.getChild("root");
        this.tail = this.fish.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create()
                        .texOffs(39, 0).addBox(-1.0F, -1.5F, -6.0F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(7, 0).addBox(-0.5F, -1.75F, -3.0F, 1.0F, 0.5F, 6.5F, new CubeDeformation(0.0F))
                        .texOffs(23, 0).addBox(-0.5F, 1.25F, -3.0F, 1.0F, 0.5F, 6.5F, new CubeDeformation(0.0F))
                        .texOffs(0, 15).addBox(-1.25F, -1.5F, -2.1F, 2.5F, 0.5F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(8, 15).addBox(-1.25F, 1.0F, -2.1F, 2.5F, 0.5F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(36, 9).addBox(0.75F, -1.0F, -2.1F, 0.5F, 2.0F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(40, 9).addBox(-1.25F, -1.0F, -2.1F, 0.5F, 2.0F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(32, 15).addBox(-1.25F, -1.5F, -0.1F, 2.5F, 0.5F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(40, 15).addBox(-1.25F, 1.0F, -0.1F, 2.5F, 0.5F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(44, 9).addBox(0.75F, -1.0F, -0.1F, 0.5F, 2.0F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(48, 9).addBox(-1.25F, -1.0F, -0.1F, 0.5F, 2.0F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(16, 15).addBox(-1.25F, -1.5F, 1.9F, 2.5F, 0.5F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(24, 15).addBox(-1.25F, 1.0F, 1.9F, 2.5F, 0.5F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(52, 9).addBox(0.75F, -1.0F, 1.9F, 0.5F, 2.0F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(56, 9).addBox(-1.25F, -1.0F, 1.9F, 0.5F, 2.0F, 0.7F, new CubeDeformation(0.0F))
                        .texOffs(0, 9).addBox(0.0F, -4.0F, -2.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(7, 9).addBox(0.0F, 2.0F, 0.0F, 0.0F, 1.5F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("left_pectoral", CubeListBuilder.create().texOffs(14, 9).addBox(0.0F, 0.0F, 0.0F, 2.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.25F, 0.5F, -2.0F, 0.0F, 0.0F, -0.4363F));
        root.addOrReplaceChild("right_pectoral", CubeListBuilder.create().texOffs(25, 9).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.25F, 0.5F, -2.0F, 0.0F, 0.0F, 0.4363F));
        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-0.75F, -1.5F, -3.0F, 1.5F, 3.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(0.0F, -2.5F, 0.0F, 0.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 6.0F));

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    private void applySwimmingAnimation(LivingEntityRenderState state) {
        float swimWave = Mth.sin(state.ageInTicks * 0.6F);
        float swimScale = state.isInWater ? 1.0F : 1.4F;
        this.fish.yRot += -0.05F * swimWave * swimScale;
        this.tail.yRot += -0.30F * swimWave * swimScale;
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.applySwimmingAnimation(state);
    }
}
