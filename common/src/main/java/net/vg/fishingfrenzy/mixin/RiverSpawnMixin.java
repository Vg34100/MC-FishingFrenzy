package net.vg.fishingfrenzy.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * Vanilla throws away 98% of fish spawn attempts in rivers before it picks a fish, which would make
 * river-only fish like the sturgeon almost never appear. The cut now applies after the pick, and only
 * to fish from other mods and vanilla, so vanilla's river salmon rate stays the same.
 */
@Mixin(NaturalSpawner.class)
public abstract class RiverSpawnMixin {
    @Redirect(method = "getRandomSpawnMobAt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/tags/TagKey;)Z"))
    private static boolean fishingfrenzy$skipEarlyRiverCut(Holder<?> biome, TagKey<?> tag) {
        return false;
    }

    @Inject(method = "getRandomSpawnMobAt", at = @At("RETURN"), cancellable = true)
    private static void fishingfrenzy$riverCutOthers(ServerLevel level, StructureManager structures, ChunkGenerator generator,
                                                     MobCategory category, RandomSource random, BlockPos pos,
                                                     CallbackInfoReturnable<Optional<MobSpawnSettings.SpawnerData>> cir) {
        if (category != MobCategory.WATER_AMBIENT) return;
        Optional<MobSpawnSettings.SpawnerData> picked = cir.getReturnValue();
        if (picked.isEmpty()) return;
        //? if >=26.1 {
        var type = picked.get().type();
        //? } else {
        /*var type = picked.get().type;
        *///? }
        if ("fishingfrenzy".equals(BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace())) return;
        if (level.getBiome(pos).is(BiomeTags.REDUCED_WATER_AMBIENT_SPAWNS) && random.nextFloat() < 0.98F) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
