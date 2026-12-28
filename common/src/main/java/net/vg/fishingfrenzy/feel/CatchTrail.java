package net.vg.fishingfrenzy.feel;

import dev.architectury.event.events.common.TickEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A rare or legendary catch leaves a trail of sparkles as it flies out of the water to the
 * angler: glow for rare fish, end-rod sparks for legendary ones.
 */
public final class CatchTrail {
    /** Ticks to wait for the caught item to appear (the mod's rods throw multi-catches late). */
    private static final int FIND_TICKS = 20;
    private static final int TRAIL_TICKS = 30;

    private static final class Trail {
        final ServerLevel level;
        final Vec3 from;
        final Item item;
        final int rarity;
        ItemEntity entity;
        int age;

        Trail(ServerLevel level, Vec3 from, Item item, int rarity) {
            this.level = level;
            this.from = from;
            this.item = item;
            this.rarity = rarity;
        }
    }

    private static final List<Trail> TRAILS = new ArrayList<>();

    private CatchTrail() {}

    public static void init() {
        TickEvent.SERVER_POST.register(server -> tick());
    }

    public static void follow(FishingHook hook, Collection<ItemStack> caught) {
        if (hook == null || !(hook.level() instanceof ServerLevel level)) return;
        for (ItemStack stack : caught) {
            int rarity = BiteFeel.rarity(List.of(stack));
            if (rarity >= 1) TRAILS.add(new Trail(level, hook.position(), stack.getItem(), rarity));
        }
    }

    private static void tick() {
        TRAILS.removeIf(trail -> {
            trail.age++;
            if (trail.entity == null) {
                if (trail.age > FIND_TICKS) return true;
                AABB box = new AABB(trail.from, trail.from).inflate(2.5D);
                for (ItemEntity e : trail.level.getEntitiesOfClass(ItemEntity.class, box, e -> e.getItem().is(trail.item) && e.tickCount < 10)) {
                    trail.entity = e;
                    break;
                }
                return false;
            }
            if (trail.entity.isRemoved() || trail.age > FIND_TICKS + TRAIL_TICKS) return true;
            ParticleOptions spark = trail.rarity == 3 ? ParticleTypes.END_ROD : ParticleTypes.GLOW;
            trail.level.sendParticles(spark, trail.entity.getX(), trail.entity.getY() + 0.2D, trail.entity.getZ(),
                    trail.rarity == 3 ? 3 : 1, 0.08D, 0.08D, 0.08D, 0.0D);
            return false;
        });
    }
}
