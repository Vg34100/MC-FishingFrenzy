package net.vg.fishingfrenzy.registry;

/**
 * Fishermen buy common Fishing Frenzy fish, sell bait from journeyman and a Deluxe rod at master.
 * <p>
 * From 26.1 villager trades are data: {@code data/fishingfrenzy/villager_trade/fisherman/<level>/*.json},
 * added to vanilla's {@code #minecraft:fisherman/level_N} trade tags. Older versions have no trade
 * data, so this reads those same JSON files and tag lists from the mod jar and registers them
 * through Architectury. The JSON stays the one place the trades are written down.
 */
public final class FishermanTrades {
    private FishermanTrades() {}

    public static void register() {
        //? if <26.1 {
        /*for (int level = 1; level <= 5; level++) {
            com.google.gson.JsonObject tag = read("/data/minecraft/tags/villager_trade/fisherman/level_" + level + ".json");
            for (com.google.gson.JsonElement value : tag.getAsJsonArray("values")) {
                String id = value.getAsString();
                if (!id.startsWith("fishingfrenzy:")) continue;
                com.google.gson.JsonObject trade = read("/data/fishingfrenzy/villager_trade/" + id.substring("fishingfrenzy:".length()) + ".json");
                dev.architectury.registry.level.entity.trade.TradeRegistry.registerVillagerTrade(
                        net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN, level, (entity, random) -> offer(trade));
            }
        }
        *///? }
    }

    //? if <26.1 {
    /*private static int count(com.google.gson.JsonObject stack) {
        return stack.has("count") ? stack.get("count").getAsInt() : 1;
    }

    private static int maxUses(com.google.gson.JsonObject trade) {
        return trade.get("max_uses").getAsInt();
    }

    private static int xp(com.google.gson.JsonObject trade) {
        return trade.has("xp") ? trade.get("xp").getAsInt() : 1;
    }

    private static float discount(com.google.gson.JsonObject trade) {
        return trade.has("reputation_discount") ? trade.get("reputation_discount").getAsFloat() : 0.05F;
    }

    private static com.google.gson.JsonObject read(String path) {
        try (var input = java.util.Objects.requireNonNull(FishermanTrades.class.getResourceAsStream(path), path);
             var reader = new java.io.InputStreamReader(input, java.nio.charset.StandardCharsets.UTF_8)) {
            return com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot read Fishing Frenzy's fisherman trades: " + path, e);
        }
    }
    *///? }

    //? if >=1.21 && <26.1 {
    /*private static net.minecraft.world.item.trading.MerchantOffer offer(com.google.gson.JsonObject trade) {
        com.google.gson.JsonObject wants = trade.getAsJsonObject("wants"), gives = trade.getAsJsonObject("gives");
        return new net.minecraft.world.item.trading.MerchantOffer(
                new net.minecraft.world.item.trading.ItemCost(item(wants), count(wants)),
                new net.minecraft.world.item.ItemStack(item(gives), count(gives)), maxUses(trade), xp(trade), discount(trade));
    }

    private static net.minecraft.world.item.Item item(com.google.gson.JsonObject stack) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(stack.get("id").getAsString()));
    }
    *///? } else if <1.21 {
    /*private static net.minecraft.world.item.trading.MerchantOffer offer(com.google.gson.JsonObject trade) {
        com.google.gson.JsonObject wants = trade.getAsJsonObject("wants"), gives = trade.getAsJsonObject("gives");
        return new net.minecraft.world.item.trading.MerchantOffer(
                new net.minecraft.world.item.ItemStack(item(wants), count(wants)),
                new net.minecraft.world.item.ItemStack(item(gives), count(gives)), maxUses(trade), xp(trade), discount(trade));
    }

    private static net.minecraft.world.item.Item item(com.google.gson.JsonObject stack) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(stack.get("id").getAsString()));
    }
    *///? }
}
