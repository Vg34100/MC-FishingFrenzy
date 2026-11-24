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

/** Generated from eel.bbmodel by fishgen.py; edit the Blockbench model and regenerate. */
public class EelModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("fishingfrenzy", "eel"), "main");

    private final ModelPart fish;
    private final ModelPart tail;

    public EelModel(ModelPart root) {
        super(root.getChild("root"));
        this.fish = root.getChild("root");
        this.tail = this.fish.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create()
                        .texOffs(0, 10).addBox(-1.25F, -1.5F, -8.0F, 2.5F, 2.5F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.0F))
                        .texOffs(52, 0).addBox(0.0F, -2.0F, -3.0F, 0.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("left_pectoral", CubeListBuilder.create().texOffs(37, 10).addBox(0.0F, 0.0F, 0.0F, 1.5F, 0.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 0.5F, -5.0F, 0.0F, 0.0F, -0.4363F));
        root.addOrReplaceChild("right_pectoral", CubeListBuilder.create().texOffs(45, 10).addBox(-1.5F, 0.0F, 0.0F, 1.5F, 0.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 0.5F, -5.0F, 0.0F, 0.0F, 0.4363F));
        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 3.0F));
        tail.addOrReplaceChild("hindbody", CubeListBuilder.create().texOffs(19, 0).addBox(-0.75F, -1.0F, 0.0F, 1.5F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.2094F, 0.0F));
        tail.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(12, 10).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.4554F, 0.0F, 5.847F, 0.0F, 0.3491F, 0.0F));
        tail.addOrReplaceChild("rear_dorsal", CubeListBuilder.create().texOffs(37, 0).addBox(0.0F, -2.0F, 0.0F, 0.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.2094F, 0.0F));
        tail.addOrReplaceChild("tip_membrane", CubeListBuilder.create().texOffs(23, 10).addBox(0.0F, -1.5F, 0.0F, 0.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.4554F, 0.0F, 5.847F, 0.0F, 0.3491F, 0.0F));
        tail.addOrReplaceChild("tapered_caudal", CubeListBuilder.create().texOffs(32, 10).addBox(0.0F, -0.5F, 0.0F, 0.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.8235F, 0.0F, 9.6058F, 0.0F, 0.3491F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 16);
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
