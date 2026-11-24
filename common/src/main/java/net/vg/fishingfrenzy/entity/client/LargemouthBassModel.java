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

/** Generated from bass.bbmodel by fishgen.py; edit the Blockbench model and regenerate. */
public class LargemouthBassModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("fishingfrenzy", "largemouth_bass"), "main");

    private final ModelPart fish;
    private final ModelPart tail;

    public LargemouthBassModel(ModelPart root) {
        super(root.getChild("body"));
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
