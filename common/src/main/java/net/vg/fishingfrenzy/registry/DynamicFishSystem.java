package net.vg.fishingfrenzy.registry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;
import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
//? if >=26.1 {
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
//? } else {
/*import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
*///? }
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.vg.fishingfrenzy.Constants;
import net.vg.fishingfrenzy.entity.client.AlbacoreModel;
import net.vg.fishingfrenzy.entity.client.AnchovyModel;
import net.vg.fishingfrenzy.entity.client.BlueDiscusModel;
import net.vg.fishingfrenzy.entity.client.BonefishModel;
import net.vg.fishingfrenzy.entity.client.BreamModel;
import net.vg.fishingfrenzy.entity.client.BullheadModel;
import net.vg.fishingfrenzy.entity.client.CatfishModel;
import net.vg.fishingfrenzy.entity.client.WoodskipModel;
import net.vg.fishingfrenzy.entity.client.SturgeonModel;
import net.vg.fishingfrenzy.entity.client.RainbowTroutModel;
import net.vg.fishingfrenzy.entity.client.IcePipModel;
import net.vg.fishingfrenzy.entity.client.AnglerModel;
import net.vg.fishingfrenzy.entity.client.LargemouthBassModel;
import net.vg.fishingfrenzy.entity.client.SlimejackModel;
import net.vg.fishingfrenzy.entity.client.LavaEelModel;
import net.vg.fishingfrenzy.entity.client.MagmaSlimejackModel;
import net.vg.fishingfrenzy.entity.client.CarpModel;
import net.vg.fishingfrenzy.entity.client.CobblestoneFishModel;
import net.vg.fishingfrenzy.entity.client.DoradoModel;
import net.vg.fishingfrenzy.entity.client.EelModel;
import net.vg.fishingfrenzy.entity.client.TunaModel;
import net.vg.fishingfrenzy.entity.client.VoidSalmonModel;
import net.vg.fishingfrenzy.entity.client.WalleyeModel;
import net.vg.fishingfrenzy.entity.mob.CustomBreedableSchoolingFishEntity;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DynamicFishSystem {
    //? if >=26.1 {
    private static final Map<String, Class<? extends EntityModel<LivingEntityRenderState>>> FISH_MODELS = Map.ofEntries(
    //? } else {
    /*private static final Map<String, Class<? extends EntityModel<CustomBreedableSchoolingFishEntity>>> FISH_MODELS = Map.ofEntries(
    *///? }
            Map.entry("anchovy", AnchovyModel.class),
            Map.entry("albacore", AlbacoreModel.class),
            Map.entry("blue_discus", BlueDiscusModel.class),
            Map.entry("bream", BreamModel.class),
            Map.entry("bullhead", BullheadModel.class),
            Map.entry("catfish", CatfishModel.class),
            Map.entry("woodskip", WoodskipModel.class),
            Map.entry("bonefish", BonefishModel.class),
            Map.entry("carp", CarpModel.class),
            Map.entry("cobblestone_fish", CobblestoneFishModel.class),
            Map.entry("dorado", DoradoModel.class),
            Map.entry("eel", EelModel.class),
            Map.entry("tuna", TunaModel.class),
            Map.entry("void_salmon", VoidSalmonModel.class),
            Map.entry("walleye", WalleyeModel.class),
            Map.entry("sturgeon", SturgeonModel.class),
            Map.entry("rainbow_trout", RainbowTroutModel.class),
            Map.entry("ice_pip", IcePipModel.class),
            Map.entry("angler", AnglerModel.class),
            Map.entry("largemouth_bass", LargemouthBassModel.class),
            Map.entry("slimejack", SlimejackModel.class),
            Map.entry("lava_eel", LavaEelModel.class),
            Map.entry("magma_slimejack", MagmaSlimejackModel.class)
    );

    /** Fish with a textures/entity/<name>_glow.png drawn full-bright on top (like spider eyes). */
    private static final Set<String> GLOWING_FISH = Set.of("angler", "lava_eel", "magma_slimejack");

    public static void registerAllFish() {
        Constants.LOGGER.info("Registering dynamic fish");
        getFishRenderDefinitions().forEach(definition -> {
            EntityRendererRegistry.register(definition.fishRegistry.getFishEntityType(), definition::createRenderer);
            EntityModelLayerRegistry.register(definition.modelLayer, definition::createLayerDefinition);
        });
        Constants.LOGGER.info("Registered dynamic fish");
    }

    public static List<FishRenderDefinition> getFishRenderDefinitions() {
        List<FishRenderDefinition> definitions = new ArrayList<>();
        FishManager.FISH_REGISTRIES.forEach(fishRegistry -> {
            //? if >=26.1 {
            Class<? extends EntityModel<LivingEntityRenderState>> modelClass = FISH_MODELS.get(fishRegistry.getFishName());
            //? } else {
            /*Class<? extends EntityModel<CustomBreedableSchoolingFishEntity>> modelClass = FISH_MODELS.get(fishRegistry.getFishName());
            *///? }
            if (modelClass != null) {
                definitions.add(new FishRenderDefinition(fishRegistry, modelClass));
            }
        });
        return definitions;
    }

    public static final class FishRenderDefinition {
        private final FishRegistry fishRegistry;
        //? if >=26.1 {
        private final Class<? extends EntityModel<LivingEntityRenderState>> modelClass;
        //? } else {
        /*private final Class<? extends EntityModel<CustomBreedableSchoolingFishEntity>> modelClass;
        *///? }
        private final ModelLayerLocation modelLayer;

        //? if >=26.1 {
        private FishRenderDefinition(FishRegistry fishRegistry, Class<? extends EntityModel<LivingEntityRenderState>> modelClass) {
        //? } else {
        /*private FishRenderDefinition(FishRegistry fishRegistry, Class<? extends EntityModel<CustomBreedableSchoolingFishEntity>> modelClass) {
        *///? }
            this.fishRegistry = fishRegistry;
            this.modelClass = modelClass;
            this.modelLayer = new ModelLayerLocation(
                    //? if >=26.1 {
                    Identifier.fromNamespaceAndPath(Constants.MOD_ID, fishRegistry.getFishName()), "main"
                    //? } else if >=1.21 {
                    /*ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, fishRegistry.getFishName()), "main"
                    *///? } else {
                    /*new ResourceLocation(Constants.MOD_ID, fishRegistry.getFishName()), "main"
                    *///? }
            );
        }

        public EntityType<CustomBreedableSchoolingFishEntity> getEntityType() {
            return fishRegistry.getFishEntityType().get();
        }

        public ModelLayerLocation getModelLayer() {
            return modelLayer;
        }

        public LayerDefinition createLayerDefinition() {
            try {
                Method method = modelClass.getMethod("createBodyLayer");
                return (LayerDefinition) method.invoke(null);
            } catch (Exception e) {
                throw new RuntimeException("Failed to get model data for " + fishRegistry.getFishName(), e);
            }
        }

        //? if >=26.1 {
        public EntityRenderer<CustomBreedableSchoolingFishEntity, ?> createRenderer(EntityRendererProvider.Context context) {
        //? } else {
        /*public EntityRenderer<CustomBreedableSchoolingFishEntity> createRenderer(EntityRendererProvider.Context context) {
        *///? }
            return new FishRenderer(context, fishRegistry, modelClass, modelLayer);
        }
    }

    //? if >=26.1 {
    private static class FishRenderer extends MobRenderer<CustomBreedableSchoolingFishEntity, LivingEntityRenderState, EntityModel<LivingEntityRenderState>> {
        private final Identifier texture;
    //? } else {
    /*private static class FishRenderer extends MobRenderer<CustomBreedableSchoolingFishEntity, EntityModel<CustomBreedableSchoolingFishEntity>> {
        private final ResourceLocation texture;
    *///? }

        public FishRenderer(EntityRendererProvider.Context context, FishRegistry fishRegistry,
                            //? if >=26.1 {
                            Class<? extends EntityModel<LivingEntityRenderState>> modelClass, ModelLayerLocation modelLayer) {
                            //? } else {
                            /*Class<? extends EntityModel<CustomBreedableSchoolingFishEntity>> modelClass, ModelLayerLocation modelLayer) {
                            *///? }
            super(context, createModel(context, fishRegistry, modelClass, modelLayer), fishRegistry.getShadowRadius());
            //? if >=26.1 {
            this.texture = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/" + fishRegistry.getFishName() + ".png");
            //? } else if >=1.21 {
            /*this.texture = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/" + fishRegistry.getFishName() + ".png");
            *///? } else {
            /*this.texture = new ResourceLocation(Constants.MOD_ID, "textures/entity/" + fishRegistry.getFishName() + ".png");
            *///? }
            if (GLOWING_FISH.contains(fishRegistry.getFishName())) {
                //? if >=26.1 {
                RenderType glow = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/" + fishRegistry.getFishName() + "_glow.png"));
                this.addLayer(new EyesLayer<LivingEntityRenderState, EntityModel<LivingEntityRenderState>>(this) {
                //? } else if >=1.21 {
                /*RenderType glow = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/" + fishRegistry.getFishName() + "_glow.png"));
                this.addLayer(new EyesLayer<CustomBreedableSchoolingFishEntity, EntityModel<CustomBreedableSchoolingFishEntity>>(this) {
                *///? } else {
                /*RenderType glow = RenderType.eyes(new ResourceLocation(Constants.MOD_ID, "textures/entity/" + fishRegistry.getFishName() + "_glow.png"));
                this.addLayer(new EyesLayer<CustomBreedableSchoolingFishEntity, EntityModel<CustomBreedableSchoolingFishEntity>>(this) {
                *///? }
                    @Override
                    public RenderType renderType() {
                        return glow;
                    }
                });
            }
        }

        //? if >=26.1 {
        private static EntityModel<LivingEntityRenderState> createModel(EntityRendererProvider.Context context, FishRegistry fishRegistry,
                                                                         Class<? extends EntityModel<LivingEntityRenderState>> modelClass,
        //? } else {
        /*private static EntityModel<CustomBreedableSchoolingFishEntity> createModel(EntityRendererProvider.Context context, FishRegistry fishRegistry,
                                                                         Class<? extends EntityModel<CustomBreedableSchoolingFishEntity>> modelClass,
        *///? }
                                                                         ModelLayerLocation modelLayer) {
            try {
                //? if >=26.1 {
                Constructor<? extends EntityModel<LivingEntityRenderState>> constructor =
                //? } else {
                /*Constructor<? extends EntityModel<CustomBreedableSchoolingFishEntity>> constructor =
                *///? }
                        modelClass.getConstructor(ModelPart.class);
                return constructor.newInstance(context.bakeLayer(modelLayer));
            } catch (Exception e) {
                throw new RuntimeException("Failed to create model for " + fishRegistry.getFishName(), e);
            }
        }

        //? if >=26.1 {
        @Override
        public LivingEntityRenderState createRenderState() {
            return new LivingEntityRenderState();
        }
        //? } else {
/*
        *///? }

        @Override
        //? if >=26.1 {
        public void extractRenderState(CustomBreedableSchoolingFishEntity entity, LivingEntityRenderState state, float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            state.isInWater = entity.isInWater();
            state.isBaby = entity.isBaby();
        }

        @Override
        public Identifier getTextureLocation(LivingEntityRenderState state) {
        //? } else {
        /*public ResourceLocation getTextureLocation(CustomBreedableSchoolingFishEntity entity) {
        *///? }
            return texture;
        }

        @Override
        //? if >=26.1 {
        protected void setupRotations(LivingEntityRenderState state, PoseStack poseStack, float ageInTicks, float rotationYaw) {
            super.setupRotations(state, poseStack, ageInTicks, rotationYaw);
            if (state.isBaby) {
        //? } else if >=1.21 {
        /*protected void setupRotations(CustomBreedableSchoolingFishEntity entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick, float scale) {
            super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick, scale);
            if (entity.isBaby()) {
        *///? } else {
        /*protected void setupRotations(CustomBreedableSchoolingFishEntity entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
            super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick);
            if (entity.isBaby()) {
        *///? }
                poseStack.scale(0.5f, 0.5f, 0.5f);
            }
            float wiggle = 4.3F * Mth.sin(0.6F * ageInTicks);
            //? if >=26.3 {
            /*poseStack.rotate(Axis.YP.rotationDegrees(wiggle));
            if (!state.isInWater) {
                poseStack.rotate(Axis.ZP.rotationDegrees(90.0F));
            *///? } else if >=26.1 {
            poseStack.mulPose(Axis.YP.rotationDegrees(wiggle));
            if (!state.isInWater) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            //? } else {
            /*poseStack.mulPose(Axis.YP.rotationDegrees(wiggle));
            if (!entity.isInWater()) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            *///? }
            }
        }
    }
}
