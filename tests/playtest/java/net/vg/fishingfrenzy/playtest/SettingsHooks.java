package net.vg.fishingfrenzy.playtest;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.config.ModConfigs;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.journal.FishJournal;
import net.vg.fishingfrenzy.world.ModEntitySpawns;
import net.vg.playtest.Playtest;

/** Changes Fishing Frenzy settings at runtime and checks journal milestones (test only). */
public final class SettingsHooks {
    private SettingsHooks() {}

    /** server ...#set KEY VALUE  (catch, lava, cap, fish:<name>) */
    public static void set(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        switch (a[0]) {
            case "catch" -> ModConfigs.CATCH_MULTIPLIER = Double.parseDouble(a[1]);
            case "lava" -> ModConfigs.OVERWORLD_LAVA_FISHING = Boolean.parseBoolean(a[1]);
            case "cap" -> ModConfigs.NETHER_FISH_CAP = Integer.parseInt(a[1]);
            default -> ModConfigs.setFishEnabled(a[0].substring("fish:".length()), Boolean.parseBoolean(a[1]));
        }
        Playtest.note("SET " + args.trim());
    }

    /** server ...#weights : spawn weight per fish as registered with the current multiplier. */
    public static void weights(ServerPlayer player, String args) {
        StringBuilder sb = new StringBuilder("WEIGHTS x" + ModConfigs.SPAWN_MULTIPLIER + ":");
        for (FishRegistry f : FishManager.FISH_REGISTRIES) sb.append(' ').append(f.getFishName()).append('=').append(ModEntitySpawns.spawnWeight(f));
        Playtest.note(sb.toString());
    }

    /** server ...#catchfirst N : records a catch of the first N fish kinds, then reports progress, milestones and the luck bonus. */
    public static void catchfirst(ServerPlayer player, String args) {
        int n = Integer.parseInt(args.trim());
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < n && i < FishManager.FISH_REGISTRIES.size(); i++) stacks.add(new ItemStack(FishManager.FISH_REGISTRIES.get(i).getFishRegistry().get()));
        FishJournal.record(player, stacks);
        int[] p = FishJournal.progress(player);
        var server = ((ServerLevel) player.level()).getServer();
        StringBuilder sb = new StringBuilder("JOURNAL " + p[0] + "/" + p[1] + " complete=" + FishJournal.complete(player) + " milestones:");
        for (String m : new String[]{"quarter", "half", "three_quarters", "complete"}) {
            //#if >=1.21
            var adv = server.getAdvancements().get(FishJournal.id("journal/" + m));
            //#else
            //var adv = server.getAdvancements().getAdvancement(FishJournal.id("journal/" + m));
            //#endif
            sb.append(' ').append(m).append('=').append(adv != null && player.getAdvancements().getOrStartProgress(adv).isDone());
        }
        Playtest.note(sb.toString());
    }

    /** server ...#craft ITEM [ITEM...] : what a crafting grid with these items makes (1.21+). */
    public static void craft(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        List<ItemStack> items = new ArrayList<>();
        for (String id : a) {
            for (Item i : BuiltInRegistries.ITEM) if (BuiltInRegistries.ITEM.getKey(i).toString().equals(id)) items.add(new ItemStack(i));
        }
        //#if >=26.1
        ServerLevel level = (ServerLevel) player.level();
        while (items.size() < 4) items.add(ItemStack.EMPTY);
        var input = net.minecraft.world.item.crafting.CraftingInput.of(2, 2, items);
        ItemStack result = level.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level)
                .map(h -> h.value().assemble(input)).orElse(ItemStack.EMPTY);
        Playtest.note("CRAFT " + args.trim() + " -> " + result.getCount() + " " + BuiltInRegistries.ITEM.getKey(result.getItem()));
        //#elif >=1.21
        //ServerLevel level = (ServerLevel) player.level();
        //while (items.size() < 4) items.add(ItemStack.EMPTY);
        //var input = net.minecraft.world.item.crafting.CraftingInput.of(2, 2, items);
        //ItemStack result = level.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level)
        //        .map(h -> h.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
        //Playtest.note("CRAFT " + args.trim() + " -> " + result.getCount() + " " + BuiltInRegistries.ITEM.getKey(result.getItem()));
        //#endif
    }

    /** server ...#filtermath : runs the catch filter 10000 times on a 50/50 fish-or-junk roll at several catch rates. */
    public static void filtermath(ServerPlayer player, String args) {
        var random = player.getRandom();
        ItemStack fish = new ItemStack(FishManager.FISH_REGISTRIES.get(0).getFishRegistry().get());
        ItemStack off = new ItemStack(FishManager.FISH_REGISTRIES.get(1).getFishRegistry().get());
        ItemStack junk = new ItemStack(net.minecraft.world.item.Items.STICK);
        ModConfigs.setFishEnabled(FishManager.FISH_REGISTRIES.get(1).getFishName(), false);
        StringBuilder sb = new StringBuilder("FILTER fish%/empty%/switched-off-caught:");
        for (double m : new double[]{0, 0.5, 1, 2, 3}) {
            ModConfigs.CATCH_MULTIPLIER = m;
            int fishN = 0, empty = 0, offN = 0;
            java.util.function.Supplier<List<ItemStack>> roll = () -> {
                float r = random.nextFloat();
                return new ArrayList<>(List.of(r < 0.4f ? fish.copy() : r < 0.5f ? off.copy() : junk.copy()));
            };
            for (int i = 0; i < 10000; i++) {
                List<ItemStack> out = net.vg.fishingfrenzy.item.fish.FishCatchFilter.filter(roll.get(), roll, random);
                if (out.isEmpty()) empty++;
                else if (out.get(0).is(fish.getItem())) fishN++;
                else if (out.get(0).is(off.getItem())) offN++;
            }
            sb.append(String.format(" x%.1f=%.1f/%.1f/%d", m, fishN / 100.0, empty / 100.0, offN));
        }
        ModConfigs.CATCH_MULTIPLIER = 1;
        ModConfigs.setFishEnabled(FishManager.FISH_REGISTRIES.get(1).getFishName(), true);
        Playtest.note(sb.toString());
    }
}
