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

/** Generated from sturgeon.bbmodel by fishgen.py; edit the Blockbench model and regenerate. */
public class SturgeonModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("fishingfrenzy", "sturgeon"), "main");

    private final ModelPart fish;
    private final ModelPart tail;

    public SturgeonModel(ModelPart root) {
        super(root.getChild("body"));
        this.fish = root.getChild("body");
        this.tail = this.fish.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, -2.0F, -6.0F, 3.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
                        .texOffs(40, 0).addBox(-1.0F, -1.5F, -10.0F, 2.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(6, 16).addBox(-1.0F, 0.5F, -13.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 16).addBox(0.0F, -4.0F, 1.0F, 0.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(16, 16).addBox(-3.5F, 2.0F, -5.0F, 2.0F, 0.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(26, 16).addBox(1.5F, 2.0F, -5.0F, 2.0F, 0.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 22.0F, 0.0F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-1.0F, -1.5F, 0.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(30, 0).addBox(0.0F, -5.5F, 3.0F, 0.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 6.0F));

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
