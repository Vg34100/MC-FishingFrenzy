package net.vg.fishingfrenzy.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.playtest.Playtest;

/** Checks for the husbandry advancements, extra loot and the village fishing hut (test only). */
public final class PicksHooks {
    private PicksHooks() {}

    private static ServerPlayer player(Minecraft mc) {
        return mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
    }

    /** expect ...#adv PATH yes|no : whether fishingfrenzy:PATH is done. */
    public static boolean adv(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        ServerPlayer p = player(mc);
        var server = mc.getSingleplayerServer();
        //#if >=1.21
        var advancement = server.getAdvancements().get(FishJournal.id(a[0]));
        //#else
        //var advancement = server.getAdvancements().getAdvancement(FishJournal.id(a[0]));
        //#endif
        boolean done = advancement != null && p.getAdvancements().getOrStartProgress(advancement).isDone();
        Playtest.note("ADVANCEMENT " + a[0] + " exists=" + (advancement != null) + " done=" + done);
        return done == a[1].equals("yes");
    }

    /** expect ...#count X1 Y1 Z1 X2 Y2 Z2 BLOCK MIN : at least MIN blocks of BLOCK (registry path, any namespace) in the box. */
    public static boolean count(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        ServerPlayer p = player(mc);
        int n = 0;
        for (BlockPos pos : BlockPos.betweenClosed(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]),
                Integer.parseInt(a[3]), Integer.parseInt(a[4]), Integer.parseInt(a[5]))) {
            String id = p.level().getBlockState(pos).getBlock().getDescriptionId();
            if (id.endsWith("." + a[6])) n++;
        }
        Playtest.note("COUNT " + a[6] + " = " + n);
        return n >= Integer.parseInt(a[7]);
    }

    /** expect ...#stat PATH MIN : fishingfrenzy custom stat at least MIN. */
    public static boolean stat(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        int v = player(mc).getStats().getValue(FishJournal.mountedStat());
        Playtest.note("STAT " + a[0] + " = " + v);
        return v >= Integer.parseInt(a[1]);
    }

    /** expect ...#pool VILLAGE : the village's house pool holds the fishing hut. */
    public static boolean pool(Minecraft mc, String args) {
        var server = mc.getSingleplayerServer();
        var pools = server.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.TEMPLATE_POOL);
        String v = args.trim();
        //#if >=26.1
        var id = net.minecraft.resources.Identifier.parse("minecraft:village/" + v + "/houses");
        //#elif >=1.21
        //var id = net.minecraft.resources.ResourceLocation.parse("minecraft:village/" + v + "/houses");
        //#else
        //var id = new net.minecraft.resources.ResourceLocation("minecraft:village/" + v + "/houses");
        //#endif
        var holder = pools.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.TEMPLATE_POOL, id));
        int huts = 0, total = 0;
        if (holder.isPresent()) {
            for (var e : ((net.vg.fishingfrenzy.mixin.StructureTemplatePoolAccessor) holder.get().value()).fishingfrenzy$templates()) {
                total++;
                if (e.toString().contains("fishingfrenzy:village/" + v + "/fishing_hut")) huts++;
            }
        }
        Playtest.note("POOL " + v + " huts=" + huts + " of " + total);
        return huts > 0;
    }
}
