package net.vg.fishingfrenzy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.Constants;
import net.vg.fishingfrenzy.block.TrophyPlaqueBlock;
import net.vg.fishingfrenzy.block.TrophyPlaqueBlockEntity;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.journal.JournalFish;
import net.vg.fishingfrenzy.registry.DynamicFishSystem;
import org.joml.Vector3f;
//? if >=26.1 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
//? } else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
*///? }

/**
 * Draws the fish on a trophy plaque from its own entity model, side on and sized to fit the
 * board, with its name, length and angler on the brass nameplate.
 */
//? if >=26.1 {
public class TrophyPlaqueRenderer implements BlockEntityRenderer<TrophyPlaqueBlockEntity, TrophyPlaqueRenderer.State> {
//? } else {
/*public class TrophyPlaqueRenderer implements BlockEntityRenderer<TrophyPlaqueBlockEntity> {
*///? }
    /** Room for the fish on the board, in blocks. */
    private static final float MAX_LENGTH = 12.5F / 16F, MAX_HEIGHT = 6.5F / 16F;
    private static final float BOARD_FRONT = 1.5F / 16F, PLATE_FRONT = 1.75F / 16F;
    private static final float FISH_Y = 9.25F / 16F, PLATE_Y = 4F / 16F, PLATE_WIDTH = 7.4F / 16F;
    private static final int TEXT_COLOR = 0xFF3A240E;

    /**
     * A fish fitted to the board, with its texture ("namespace:path"), tint (white = none), an
     * optional pattern layer drawn over it (the tropical fish's stripes) and a glow layer.
     */
    private record Mount(ModelPart model, Vector3f center, float scale, float halfWidth, String texture, int tint,
                         ModelPart pattern, String patternTexture, String glowTexture) {}

    private static final int WHITE = 0xFFFFFFFF;

    private final Map<String, Mount> mounts = new HashMap<>();
    private final Font font;

    public TrophyPlaqueRenderer(BlockEntityRendererProvider.Context context) {
        //? if >=26.1 {
        this.font = context.font();
        //? } else {
        /*this.font = context.getFont();
        *///? }
        // Vanilla fish from vanilla's own models and textures; the tropical fish as a clownfish.
        String fishTextures = "minecraft:textures/entity/fish/";
        mounts.put("cod", measure(context.bakeLayer(ModelLayers.COD), fishTextures + "cod.png", WHITE, null, null, null));
        mounts.put("salmon", measure(context.bakeLayer(ModelLayers.SALMON), fishTextures + "salmon.png", WHITE, null, null, null));
        // The pufferfish is a thick ball and the clownfish short and tall, so both sit a bit smaller to keep the nameplate clear.
        mounts.put("pufferfish", shrink(measure(context.bakeLayer(ModelLayers.PUFFERFISH_BIG), fishTextures + "pufferfish.png", WHITE, null, null, null), 0.7F));
        mounts.put("tropical_fish", shrink(measure(context.bakeLayer(ModelLayers.TROPICAL_FISH_SMALL), fishTextures + "tropical_a.png", 0xFFF9801D,
                context.bakeLayer(ModelLayers.TROPICAL_FISH_SMALL_PATTERN), fishTextures + "tropical_a_pattern_1.png", null), 0.85F));
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            String name = fish.getFishName();
            try {
                ModelPart model = context.bakeLayer(new ModelLayerLocation(id(name), "main"));
                String glow = DynamicFishSystem.GLOWING_FISH.contains(name) ? Constants.MOD_ID + ":textures/entity/" + name + "_glow.png" : null;
                mounts.put(name, measure(model, Constants.MOD_ID + ":textures/entity/" + name + ".png", WHITE, null, null, glow));
            } catch (RuntimeException e) {
                Constants.LOGGER.warn("Trophy plaque: no model for {}", name);
            }
        }
    }

    /** Fits a fish model onto the board: its bounds in model space, and how far to scale it. */
    private static Mount measure(ModelPart model, String texture, int tint, ModelPart pattern, String patternTexture, String glowTexture) {
        Vector3f min = new Vector3f(Float.MAX_VALUE), max = new Vector3f(-Float.MAX_VALUE);
        model.visit(new PoseStack(), (pose, path, index, cube) -> {
            for (int corner = 0; corner < 8; corner++) {
                Vector3f p = new Vector3f(
                        ((corner & 1) == 0 ? cube.minX : cube.maxX) / 16F,
                        ((corner & 2) == 0 ? cube.minY : cube.maxY) / 16F,
                        ((corner & 4) == 0 ? cube.minZ : cube.maxZ) / 16F);
                pose.pose().transformPosition(p);
                min.min(p);
                max.max(p);
            }
        });
        Vector3f size = new Vector3f(max).sub(min);
        float scale = Math.min(MAX_LENGTH / Math.max(size.z, 1e-3F), MAX_HEIGHT / Math.max(size.y, 1e-3F));
        return new Mount(model, new Vector3f(min).add(max).mul(0.5F), scale, size.x * scale / 2F, texture, tint, pattern, patternTexture, glowTexture);
    }

    private static Mount shrink(Mount m, float factor) {
        return new Mount(m.model(), m.center(), m.scale() * factor, m.halfWidth() * factor, m.texture(), m.tint(), m.pattern(), m.patternTexture(), m.glowTexture());
    }

    private static void rotate(PoseStack poseStack, org.joml.Quaternionf rotation) {
        //? if >=26.3 {
        /*poseStack.rotate(rotation);
        *///? } else {
        poseStack.mulPose(rotation);
        //? }
    }

    /** Moves the pose to the plaque's front, in a frame where +z faces out of the wall. */
    private static void faceOut(PoseStack poseStack, Direction facing) {
        poseStack.translate(0.5F, 0F, 0.5F);
        rotate(poseStack, Axis.YP.rotationDegrees(-facing.toYRot()));
        poseStack.translate(-0.5F, 0F, -0.5F);
    }

    /** Model space (head towards -z, y down) to side on along the board, head to the right. */
    private static void placeFish(PoseStack poseStack, Mount mount) {
        poseStack.translate(0.5F, FISH_Y, BOARD_FRONT + mount.halfWidth() + 0.3F / 16F);
        rotate(poseStack, Axis.ZP.rotationDegrees(180));
        rotate(poseStack, Axis.YP.rotationDegrees(90));
        poseStack.scale(mount.scale(), mount.scale(), mount.scale());
        poseStack.translate(-mount.center().x, -mount.center().y, -mount.center().z);
    }

    private static Component name(JournalFish fish) {
        return new ItemStack(fish.item()).getHoverName();
    }

    private static String details(int lengthMm, String angler) {
        String length = String.format(java.util.Locale.ROOT, "%.1f cm", lengthMm / 10.0);
        return angler.isEmpty() ? length : length + " · " + angler;
    }

    /** Text scale so a line fits the nameplate: the name larger than the details line. */
    private float textScale(FormattedCharSequence line, float dy) {
        return Math.min(dy > 0 ? 1F / 120F : 1F / 180F, PLATE_WIDTH / Math.max(1, font.width(line)));
    }

    //? if >=26.1 {
    public static final class State extends BlockEntityRenderState {
        Direction facing = Direction.SOUTH;
        String fish;
        Component name = Component.empty();
        String details = "";
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TrophyPlaqueBlockEntity plaque, State state, float partialTicks, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(plaque, state, partialTicks, camera, breakProgress);
        state.facing = plaque.getBlockState().getValue(TrophyPlaqueBlock.FACING);
        JournalFish fish = plaque.fish();
        state.fish = fish == null ? null : fish.name();
        if (fish != null) {
            state.name = name(fish);
            state.details = details(plaque.lengthMm(), plaque.angler());
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Mount mount = state.fish == null ? null : mounts.get(state.fish);
        if (mount == null) return;
        poseStack.pushPose();
        faceOut(poseStack, state.facing);

        poseStack.pushPose();
        placeFish(poseStack, mount);
        submitPart(collector, mount.model(), poseStack, RenderTypes.entityCutout(texture(mount.texture())), state.lightCoords, mount.tint());
        if (mount.pattern() != null) {
            submitPart(collector, mount.pattern(), poseStack, RenderTypes.entityCutout(texture(mount.patternTexture())), state.lightCoords, WHITE);
        }
        if (mount.glowTexture() != null) {
            submitPart(collector, mount.model(), poseStack, RenderTypes.eyes(texture(mount.glowTexture())), state.lightCoords, WHITE);
        }
        poseStack.popPose();

        text(poseStack, collector, state.name.getVisualOrderText(), 0.5F / 16F, state.lightCoords);
        text(poseStack, collector, Component.literal(state.details).getVisualOrderText(), -0.7F / 16F, state.lightCoords);
        poseStack.popPose();
    }

    private void text(PoseStack poseStack, SubmitNodeCollector collector, FormattedCharSequence line, float dy, int light) {
        float s = textScale(line, dy);
        poseStack.pushPose();
        poseStack.translate(0.5F, PLATE_Y + dy, PLATE_FRONT + 0.05F / 16F);
        poseStack.scale(s, -s, s);
        collector.submitText(poseStack, -font.width(line) / 2F, -font.lineHeight / 2F, line, false, Font.DisplayMode.POLYGON_OFFSET, light, TEXT_COLOR, 0, 0);
        poseStack.popPose();
    }

    private static void submitPart(SubmitNodeCollector collector, ModelPart part, PoseStack poseStack, RenderType type, int light, int tint) {
        //? if >=26.3 {
        /*collector.submitModelPart(part, poseStack, type, light, OverlayTexture.NO_OVERLAY, (net.minecraft.client.renderer.texture.UvMapping) null, tint);
        *///? } else {
        collector.submitModelPart(part, poseStack, type, light, OverlayTexture.NO_OVERLAY, (net.minecraft.client.renderer.texture.TextureAtlasSprite) null, tint, null);
        //? }
    }

    private static Identifier texture(String id) {
        return Identifier.parse(id);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, path);
    }
    //? } else {
    /*@Override
    public void render(TrophyPlaqueBlockEntity plaque, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        JournalFish fish = plaque.fish();
        Mount mount = fish == null ? null : mounts.get(fish.name());
        if (mount == null) return;
        poseStack.pushPose();
        faceOut(poseStack, plaque.getBlockState().getValue(TrophyPlaqueBlock.FACING));

        poseStack.pushPose();
        placeFish(poseStack, mount);
        renderPart(mount.model(), poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(texture(mount.texture()))), light, mount.tint());
        if (mount.pattern() != null) {
            renderPart(mount.pattern(), poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(texture(mount.patternTexture()))), light, WHITE);
        }
        if (mount.glowTexture() != null) {
            renderPart(mount.model(), poseStack, buffers.getBuffer(RenderType.eyes(texture(mount.glowTexture()))), light, WHITE);
        }
        poseStack.popPose();

        text(poseStack, buffers, name(fish).getVisualOrderText(), 0.5F / 16F, light);
        text(poseStack, buffers, Component.literal(details(plaque.lengthMm(), plaque.angler())).getVisualOrderText(), -0.7F / 16F, light);
        poseStack.popPose();
    }

    private void text(PoseStack poseStack, MultiBufferSource buffers, FormattedCharSequence line, float dy, int light) {
        float s = textScale(line, dy);
        poseStack.pushPose();
        poseStack.translate(0.5F, PLATE_Y + dy, PLATE_FRONT + 0.05F / 16F);
        poseStack.scale(s, -s, s);
        font.drawInBatch(line, -font.width(line) / 2F, -font.lineHeight / 2F, TEXT_COLOR, false, poseStack.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, light);
        poseStack.popPose();
    }

    private static void renderPart(ModelPart part, PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int tint) {
        //? if >=1.21 {
        part.render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY, tint);
        //? } else {
        /^part.render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY, ((tint >> 16) & 255) / 255F, ((tint >> 8) & 255) / 255F, (tint & 255) / 255F, 1F);
        ^///? }
    }

    private static ResourceLocation texture(String id) {
        //? if >=1.21 {
        return ResourceLocation.parse(id);
        //? } else {
        /^return new ResourceLocation(id);
        ^///? }
    }

    private static ResourceLocation id(String path) {
        //? if >=1.21 {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
        //? } else {
        /^return new ResourceLocation(Constants.MOD_ID, path);
        ^///? }
    }
    *///? }
}
