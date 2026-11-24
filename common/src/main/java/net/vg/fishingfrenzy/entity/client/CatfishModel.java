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

/** Generated from catfish.bbmodel by fishgen.py; edit the Blockbench model and regenerate. */
public class CatfishModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("fishingfrenzy", "catfish"), "main");

    private final ModelPart fish;
    private final ModelPart tail;

    public CatfishModel(ModelPart root) {
        super(root.getChild("root"));
        this.fish = root.getChild("root");
        this.tail = this.fish.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create()
                        .texOffs(29, 0).addBox(-2.25F, -1.0F, -7.0F, 4.5F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-1.75F, -1.25F, -3.0F, 3.5F, 3.5F, 7.0F, new CubeDeformation(0.0F))
                        .texOffs(57, 0).addBox(0.0F, -3.25F, -2.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 12).addBox(0.0F, 2.25F, 1.0F, 0.0F, 1.5F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("left_pectoral", CubeListBuilder.create().texOffs(7, 12).addBox(0.0F, 0.0F, 0.0F, 2.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.75F, 1.0F, -2.0F, 0.0F, 0.0F, -0.4363F));
        root.addOrReplaceChild("right_pectoral", CubeListBuilder.create().texOffs(18, 12).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.75F, 1.0F, -2.0F, 0.0F, 0.0F, 0.4363F));
        root.addOrReplaceChild("left_barbel", CubeListBuilder.create().texOffs(29, 12).addBox(0.0F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.25F, 1.25F, -7.0F, 0.0F, 0.3491F, 0.0F));
        root.addOrReplaceChild("right_barbel", CubeListBuilder.create().texOffs(38, 12).addBox(-3.0F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.25F, 1.25F, -7.0F, 0.0F, -0.3491F, 0.0F));
        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(47, 0).addBox(-0.75F, -1.0F, -3.0F, 1.5F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(22, 0).addBox(0.0F, -2.5F, 0.0F, 0.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.5F, 7.0F));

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
