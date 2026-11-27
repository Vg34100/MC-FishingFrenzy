package net.vg.fishingfrenzy.playtest;

import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.vg.playtest.Playtest;

/** Scenario hooks for the suite playtest harness (test only, never in the release jar). */
public final class FishingFrenzyHooks {
    private FishingFrenzyHooks() {}

    private static LootTable table(ServerLevel level, String id) {
        //#if >=26.1
        return level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.LOOT_TABLE, net.minecraft.resources.Identifier.parse(id)));
        //#elif >=1.21
        //return level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(
        //        net.minecraft.core.registries.Registries.LOOT_TABLE, net.minecraft.resources.ResourceLocation.parse(id)));
        //#else
        //return level.getServer().getLootData().getLootTable(new net.minecraft.resources.ResourceLocation(id));
        //#endif
    }

    private static long dayTime(ServerLevel level) {
        //#if >=26.1
        return level.getOverworldClockTime();
        //#else
        //return level.getDayTime();
        //#endif
    }

    /**
     * server net.vg.fishingfrenzy.playtest.FishingFrenzyHooks#roll LABEL TABLE X Y Z ROLLS
     * Rolls a loot table at a position and logs every item that came out.
     */
    public static void roll(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        Vec3 pos = new Vec3(Double.parseDouble(a[2]), Double.parseDouble(a[3]), Double.parseDouble(a[4]));
        int rolls = Integer.parseInt(a[5]);
        LootTable table = table(level, a[1]);
        Map<String, Integer> counts = new TreeMap<>();
        for (int i = 0; i < rolls; i++) {
            LootParams params = new LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, pos)
                    .withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD))
                    .create(LootContextParamSets.FISHING);
            for (ItemStack stack : table.getRandomItems(params)) {
                counts.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), stack.getCount(), Integer::sum);
            }
        }
        StringBuilder out = new StringBuilder("ROLL ").append(a[0]).append(':');
        counts.forEach((k, v) -> out.append(' ').append(k.replace("fishingfrenzy:", "ff:").replace("minecraft:", "mc:")).append('=').append(v));
        Playtest.note(out.toString());
    }

    /** server ...#state X Y Z : logs weather, time and biome at a position. */
    public static void state(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        BlockPos pos = BlockPos.containing(Double.parseDouble(a[0]), Double.parseDouble(a[1]), Double.parseDouble(a[2]));
        Playtest.note("STATE raining=" + level.isRaining() + " thunder=" + level.isThundering()
                + " time=" + dayTime(level) + " biome=" + level.getBiome(pos).unwrapKey().map(Object::toString).orElse("?"));
    }
}
