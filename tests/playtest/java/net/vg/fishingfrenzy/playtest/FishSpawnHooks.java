package net.vg.fishingfrenzy.playtest;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;

import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.phys.AABB;
import net.vg.fishingfrenzy.entity.DeluxeFishingHook;
import net.vg.fishingfrenzy.item.fish.FishManager;
import net.vg.fishingfrenzy.item.fish.FishRegistry;
import net.vg.fishingfrenzy.registry.ModItems;
import net.vg.fishingfrenzy.world.ModEntitySpawns;
import net.vg.playtest.Playtest;

/** Natural spawn and real rod-catch checks (test only). */
public final class FishSpawnHooks {
    private FishSpawnHooks() {}

    private static Set<EntityType<?>> listed(ServerLevel level, BlockPos pos) {
        Set<EntityType<?>> out = new HashSet<>();
        //#if >=26.3
        level.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.NATURAL_MOB_SPAWNS, pos)
                .getMobsToSpawn(MobCategory.WATER_AMBIENT).unwrap().forEach(w -> out.add(w.value().type()));
        //#elif >=26.1
        //MobSpawnSettings settings = level.getBiome(pos).value().getMobSettings();
        //settings.getMobs(MobCategory.WATER_AMBIENT).unwrap().forEach(w -> out.add(w.value().type()));
        //#else
        //MobSpawnSettings settings = level.getBiome(pos).value().getMobSettings();
        //settings.getMobs(MobCategory.WATER_AMBIENT).unwrap().forEach(d -> out.add(d.type));
        //#endif
        return out;
    }

    private static boolean rules(EntityType<?> type, ServerLevel level, BlockPos pos) {
        //#if >=26.1
        return SpawnPlacements.checkSpawnRules(type, level, net.minecraft.world.entity.EntitySpawnReason.NATURAL, pos, level.getRandom());
        //#else
        //return SpawnPlacements.checkSpawnRules(type, level, net.minecraft.world.entity.MobSpawnType.NATURAL, pos, level.getRandom());
        //#endif
    }

    private static String why(FishRegistry fish, ServerLevel level, BlockPos pos) {
        //#if >=26.1
        return ModEntitySpawns.getSpawnRuleFailure(fish.getFishEntityTypeDirectly(), level, net.minecraft.world.entity.EntitySpawnReason.NATURAL, pos, level.getRandom(), fish);
        //#else
        //return ModEntitySpawns.getSpawnRuleFailure(fish.getFishEntityTypeDirectly(), level, net.minecraft.world.entity.MobSpawnType.NATURAL, pos, level.getRandom(), fish);
        //#endif
    }

    /**
     * server ...#gate LABEL X1 Y1 Z1 X2 Y2 Z2
     * For every fish: is it in the biome spawn list and does the real spawn predicate pass
     * on the water blocks in the box. Prints ok=N (positions passing) or the main reason.
     */
    public static void gate(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        int x1 = Integer.parseInt(a[1]), y1 = Integer.parseInt(a[2]), z1 = Integer.parseInt(a[3]);
        int x2 = Integer.parseInt(a[4]), y2 = Integer.parseInt(a[5]), z2 = Integer.parseInt(a[6]);
        StringBuilder ok = new StringBuilder("GATE ").append(a[0]).append(" ok:");
        StringBuilder no = new StringBuilder("GATE ").append(a[0]).append(" no:");
        for (FishRegistry fish : FishManager.FISH_REGISTRIES) {
            EntityType<?> type = fish.getFishEntityTypeDirectly();
            int water = 0, inList = 0, pass = 0;
            Map<String, Integer> reasons = new TreeMap<>();
            for (int x = x1; x <= x2; x += 3) for (int z = z1; z <= z2; z += 3) for (int y = y1; y <= y2; y++) {
                BlockPos pos = new BlockPos(x, y, z);
                if (!level.getFluidState(pos).is(fish.isLavaFish() ? FluidTags.LAVA : FluidTags.WATER)) continue;
                water++;
                if (!listed(level, pos).contains(type)) { reasons.merge("biome", 1, Integer::sum); continue; }
                inList++;
                if (rules(type, level, pos)) pass++;
                else reasons.merge(String.valueOf(why(fish, level, pos)), 1, Integer::sum);
            }
            if (pass > 0) ok.append(' ').append(fish.getFishName()).append('=').append(pass);
            else {
                String main = reasons.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(water == 0 ? "no_water" : "?");
                no.append(' ').append(fish.getFishName()).append('(').append(main).append(')');
            }
        }
        Playtest.note(ok.toString());
        Playtest.note(no.toString());
    }

    /** server ...#count LABEL X Y Z R : counts living mod fish (natural spawns) in range, then removes them. */
    public static void count(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        double x = Double.parseDouble(a[1]), y = Double.parseDouble(a[2]), z = Double.parseDouble(a[3]), r = Double.parseDouble(a[4]);
        Map<String, Integer> counts = new TreeMap<>();
        Set<EntityType<?>> ours = new HashSet<>();
        FishManager.FISH_REGISTRIES.forEach(f -> ours.add(f.getFishEntityTypeDirectly()));
        AABB box = new AABB(x - r, y - r, z - r, x + r, y + r, z + r);
        boolean all = a.length > 5 && a[5].equals("all");
        for (Entity e : level.getEntitiesOfClass(Entity.class, box, e -> all ? !(e instanceof net.minecraft.world.entity.player.Player) : ours.contains(e.getType()))) {
            counts.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(), 1, Integer::sum);
            e.discard();
        }
        Playtest.note("SPAWNED " + a[0] + ": " + counts);
    }

    /** server ...#column X Z : heightmaps and chunk ticking state at a column. */
    public static void column(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        int x = Integer.parseInt(a[0]), z = Integer.parseInt(a[1]);
        BlockPos p = new BlockPos(x, 0, z);
        Playtest.note("COLUMN " + x + "," + z + " motion=" + level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z)
                + " surface=" + level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z)
                + " chunkTicks=" + level.shouldTickBlocksAt(p) + " player=" + player.blockPosition()
                + " block62=" + level.getBlockState(new BlockPos(x, 62, z)) + " block64=" + level.getBlockState(new BlockPos(x, 64, z)));
    }

    /** server ...#mobsat X Y Z : what the chunk generator would offer the natural spawner here (26.3 only). */
    public static void mobsat(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        BlockPos p = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        //#if >=26.3
        StringBuilder sb = new StringBuilder("MOBSAT " + p.toShortString() + ":");
        level.getChunkSource().getGenerator().getMobsAt(level, level.structureManager(), MobCategory.WATER_AMBIENT, p).unwrap()
                .forEach(w -> sb.append(' ').append(BuiltInRegistries.ENTITY_TYPE.getKey(w.value().type()).getPath()).append('=').append(w.weight()));
        sb.append(" structures=").append(level.structureManager().getAllStructuresAt(p).keySet().stream().map(st -> String.valueOf(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getKey(st))).toList());
        Playtest.note(sb.toString());
        //#endif
    }

    /**
     * server ...#attempt LABEL X1 Y1 Z1 X2 Y2 Z2 N
     * Runs vanilla's own natural spawn routine (NaturalSpawner.spawnCategoryForPosition, the
     * call the game makes for each chunk) N times at random spots in the box, then counts and
     * removes the mod fish it produced. Skips only the chunk pick and the mob cap.
     */
    public static void attempt(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        int x1 = Integer.parseInt(a[1]), y1 = Integer.parseInt(a[2]), z1 = Integer.parseInt(a[3]);
        int x2 = Integer.parseInt(a[4]), y2 = Integer.parseInt(a[5]), z2 = Integer.parseInt(a[6]);
        int n = Integer.parseInt(a[7]);
        for (int i = 0; i < n; i++) {
            BlockPos pos = new BlockPos(x1 + level.getRandom().nextInt(x2 - x1 + 1), y1 + level.getRandom().nextInt(y2 - y1 + 1), z1 + level.getRandom().nextInt(z2 - z1 + 1));
            net.minecraft.world.level.NaturalSpawner.spawnCategoryForPosition(MobCategory.WATER_AMBIENT, level, pos);
        }
        Set<EntityType<?>> ours = new HashSet<>();
        FishManager.FISH_REGISTRIES.forEach(f -> ours.add(f.getFishEntityTypeDirectly()));
        Map<String, Integer> counts = new TreeMap<>();
        AABB box = new AABB(x1 - 8, y1 - 8, z1 - 8, x2 + 8, y2 + 8, z2 + 8);
        for (Entity e : level.getEntitiesOfClass(Entity.class, box, e -> !(e instanceof net.minecraft.world.entity.player.Player) && !(e instanceof ItemEntity))) {
            String k = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
            counts.merge(ours.contains(e.getType()) ? k : "mc:" + k, 1, Integer::sum);
            e.discard();
        }
        Playtest.note("NATURAL " + a[0] + ": " + counts);
    }

    /** server ...#probe FISH X Y Z : every check of the vanilla spawn routine for one fish (26.3 only). */
    public static void probe(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        BlockPos pos = new BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
        //#if >=26.3
        FishRegistry fish = FishManager.FISH_REGISTRY_MAP.get(a[0]);
        EntityType<?> type = fish.getFishEntityTypeDirectly();
        StringBuilder sb = new StringBuilder("PROBE " + a[0] + " " + pos.toShortString());
        sb.append(" playerDist=").append((int) Math.sqrt(player.distanceToSqr(pos.getX() + .5, pos.getY(), pos.getZ() + .5)));
        sb.append(" respawn=").append(level.getRespawnData().pos().toShortString());
        sb.append(" conductor=").append(level.getBlockState(pos).isRedstoneConductor(level, pos));
        sb.append(" canSpawnChunk=").append(level.canSpawnEntitiesInChunk(net.minecraft.world.level.ChunkPos.containing(pos)));
        sb.append(" listed=").append(listed(level, pos).contains(type));
        sb.append(" placementOk=").append(SpawnPlacements.isSpawnPositionOk(type, level, pos));
        sb.append(" rules=").append(rules(type, level, pos)).append('/').append(why(fish, level, pos));
        sb.append(" noCollision=").append(level.noCollision(type.getSpawnAABB(pos.getX() + .5, pos.getY(), pos.getZ() + .5)));
        Entity e = type.create(level, net.minecraft.world.entity.EntitySpawnReason.NATURAL);
        if (e instanceof net.minecraft.world.entity.Mob mob) {
            mob.snapTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 0, 0);
            sb.append(" mobRules=").append(mob.checkSpawnRules(level, net.minecraft.world.entity.EntitySpawnReason.NATURAL));
            sb.append(" obstruction=").append(mob.checkSpawnObstruction(level));
            sb.append(" farAway=").append(mob.removeWhenFarAway(player.distanceToSqr(mob)));
        }
        Playtest.note(sb.toString());
        //#endif
    }

    /** server ...#trace X1 Y1 Z1 X2 Y2 Z2 N : vanilla spawn walk with counters for where it stops (26.3 only). */
    public static void trace(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        int x1 = Integer.parseInt(a[0]), y1 = Integer.parseInt(a[1]), z1 = Integer.parseInt(a[2]);
        int x2 = Integer.parseInt(a[3]), y2 = Integer.parseInt(a[4]), z2 = Integer.parseInt(a[5]);
        int n = Integer.parseInt(a[6]);
        //#if >=26.3
        Map<String, Integer> c = new TreeMap<>();
        net.minecraft.util.RandomSource r = level.getRandom();
        for (int i = 0; i < n; i++) {
            BlockPos start = new BlockPos(x1 + r.nextInt(x2 - x1 + 1), y1 + r.nextInt(y2 - y1 + 1), z1 + r.nextInt(z2 - z1 + 1));
            int x = start.getX(), z = start.getZ();
            for (int step = 0; step < 4; step++) {
                x += r.nextInt(6) - r.nextInt(6);
                z += r.nextInt(6) - r.nextInt(6);
                BlockPos pos = new BlockPos(x, start.getY(), z);
                var list = level.getChunkSource().getGenerator().getMobsAt(level, level.structureManager(), MobCategory.WATER_AMBIENT, pos);
                var pick = list.getRandom(r);
                if (pick.isEmpty()) { c.merge("emptyList", 1, Integer::sum); continue; }
                EntityType<?> type = pick.get().type();
                String k = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
                if (!SpawnPlacements.isSpawnPositionOk(type, level, pos)) { c.merge(k + ":placement", 1, Integer::sum); continue; }
                if (!rules(type, level, pos)) {
                    FishRegistry f = FishManager.FISH_REGISTRY_MAP.get(k);
                    c.merge(k + ":rules:" + (f == null ? "vanilla" : why(f, level, pos)), 1, Integer::sum); continue; }
                if (!level.noCollision(type.getSpawnAABB(x + .5, start.getY(), z + .5))) { c.merge(k + ":collision", 1, Integer::sum); continue; }
                c.merge(k + ":OK", 1, Integer::sum);
            }
        }
        Playtest.note("TRACE " + args + " " + c);
        //#endif
    }

    /** server ...#trace2 X1 Y1 Z1 X2 Y2 Z2 N : exact copy of vanilla spawnCategoryForPosition with counters (26.3 only). */
    public static void trace2(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        int x1 = Integer.parseInt(a[0]), y1 = Integer.parseInt(a[1]), z1 = Integer.parseInt(a[2]);
        int x2 = Integer.parseInt(a[3]), y2 = Integer.parseInt(a[4]), z2 = Integer.parseInt(a[5]);
        int n = Integer.parseInt(a[6]);
        //#if >=26.3
        Map<String, Integer> c = new TreeMap<>();
        var gen = level.getChunkSource().getGenerator();
        for (int i = 0; i < n; i++) {
            BlockPos start = new BlockPos(x1 + level.getRandom().nextInt(x2 - x1 + 1), y1 + level.getRandom().nextInt(y2 - y1 + 1), z1 + level.getRandom().nextInt(z2 - z1 + 1));
            int yStart = start.getY();
            for (int g = 0; g < 3; g++) {
                int x = start.getX(), z = start.getZ();
                MobSpawnSettings.SpawnerData data = null;
                net.minecraft.world.entity.SpawnGroupData groupData = null;
                int max = net.minecraft.util.Mth.ceil(level.getRandom().nextFloat() * 4.0F);
                for (int ll = 0; ll < max; ll++) {
                    x += level.getRandom().nextInt(6) - level.getRandom().nextInt(6);
                    z += level.getRandom().nextInt(6) - level.getRandom().nextInt(6);
                    BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, yStart, z);
                    if (data == null) {
                        var next = gen.getMobsAt(level, level.structureManager(), MobCategory.WATER_AMBIENT, pos).getRandom(level.getRandom());
                        if (next.isEmpty()) { c.merge("empty", 1, Integer::sum); break; }
                        data = next.get();
                        max = data.count().sample(level.getRandom());
                        c.merge("pick:" + BuiltInRegistries.ENTITY_TYPE.getKey(data.type()).getPath() + ":max" + max, 1, Integer::sum);
                    }
                    String k = BuiltInRegistries.ENTITY_TYPE.getKey(data.type()).getPath();
                    if (!SpawnPlacements.isSpawnPositionOk(data.type(), level, pos) || !rules(data.type(), level, pos)
                            || !level.noCollision(data.type().getSpawnAABB(x + .5, yStart, z + .5))) { c.merge(k + ":posfail", 1, Integer::sum); continue; }
                    Entity e = data.type().create(level, net.minecraft.world.entity.EntitySpawnReason.NATURAL);
                    if (!(e instanceof net.minecraft.world.entity.Mob mob)) { c.merge(k + ":notmob", 1, Integer::sum); continue; }
                    mob.snapTo(x + .5, yStart, z + .5, level.getRandom().nextFloat() * 360.0F, 0.0F);
                    if (!mob.checkSpawnRules(level, net.minecraft.world.entity.EntitySpawnReason.NATURAL)) { c.merge(k + ":mobrules", 1, Integer::sum); continue; }
                    if (!mob.checkSpawnObstruction(level)) { c.merge(k + ":obstructed", 1, Integer::sum); continue; }
                    c.merge(k + ":SPAWN", 1, Integer::sum);
                }
            }
        }
        Playtest.note("TRACE2 " + args + " " + c);
        //#endif
    }

    private static void setNibble(FishingHook hook, int value) throws ReflectiveOperationException {
        Field f = FishingHook.class.getDeclaredField("nibble");
        f.setAccessible(true);
        f.setInt(hook, value); // playtest-allow: odds: catch-odds batch puts a fish on the line; casting and reeling for real is in the release real-play section
    }

    /**
     * server ...#reel LABEL vanilla|deluxe X Y Z N
     * Puts a real hook at the spot N times with a fish on the line and reels it in through
     * FishingHook.retrieve (the same call a right click makes). Run #collect after a few ticks.
     */
    public static void reel(ServerPlayer player, String args) throws ReflectiveOperationException {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        boolean nether = a[1].equals("nether");
        boolean deluxe = nether || a[1].equals("deluxe");
        double x = Double.parseDouble(a[2]), y = Double.parseDouble(a[3]), z = Double.parseDouble(a[4]);
        int n = Integer.parseInt(a[5]);
        ItemStack rod = nether ? new ItemStack(ModItems.NETHER_FISHING_ROD.get())
                : deluxe ? new ItemStack(ModItems.DELUXE_FISHING_ROD.get()) : new ItemStack(Items.FISHING_ROD);
        player.getInventory().clearContent();   // #collect counts what the angler picks up
        player.setItemInHand(InteractionHand.MAIN_HAND, rod);
        // A hook is cancelled once its angler is over 32 blocks away, so keep the angler standing
        // right by the spot (they may have been left in the air and fallen away between batches).
        player.teleportTo(x, y + 3, z + 4);
        player.setDeltaMovement(0, 0, 0);
        int lost = 0;
        for (int i = 0; i < n; i++) {
            FishingHook hook = deluxe ? new DeluxeFishingHook(player, level, 0, 0, ItemStack.EMPTY) : new FishingHook(player, level, 0, 0);
            hook.setPos(x, y, z);
            setNibble(hook, 20);
            if (hook.retrieve(rod) == 0) lost++; // playtest-allow: odds: hundreds of catches to check the loot tables; real casts and reels are in the release real-play section
        }
        Playtest.note("REELED " + a[0] + " " + n + (lost > 0 ? " (" + lost + " not reeled)" : ""));
    }

    /** server ...#collect LABEL X Y Z R : tallies and removes caught item entities near the spot. */
    public static void collect(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        ServerLevel level = (ServerLevel) player.level();
        double x = Double.parseDouble(a[1]), y = Double.parseDouble(a[2]), z = Double.parseDouble(a[3]), r = Double.parseDouble(a[4]);
        Map<String, Integer> counts = new TreeMap<>();
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, new AABB(x - r, y - r, z - r, x + r, y + r, z + r));
        for (ItemEntity e : items) {
            ItemStack s = e.getItem();
            counts.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString().replace("fishingfrenzy:", "ff:").replace("minecraft:", "mc:"), s.getCount(), Integer::sum);
            e.discard();
        }
        // Catches that already reached the angler's inventory (the rod in hand is not a catch).
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.isEmpty() || s == player.getMainHandItem()) continue;
            counts.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString().replace("fishingfrenzy:", "ff:").replace("minecraft:", "mc:"), s.getCount(), Integer::sum);
            player.getInventory().setItem(i, ItemStack.EMPTY);
        }
        // Every catch also drops an XP orb at the angler; clear them so hundreds don't pile up.
        level.getEntitiesOfClass(ExperienceOrb.class, player.getBoundingBox().inflate(r)).forEach(Entity::discard);
        StringBuilder out = new StringBuilder("CAUGHT ").append(a[0]).append(':');
        counts.forEach((k, v) -> out.append(' ').append(k).append('=').append(v));
        Playtest.note(out.toString());
    }
}
