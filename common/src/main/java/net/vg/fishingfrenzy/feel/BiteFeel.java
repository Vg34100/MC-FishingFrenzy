package net.vg.fishingfrenzy.feel;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.vg.fishingfrenzy.item.FishingMedium;
import net.vg.fishingfrenzy.journal.JournalFish;

/**
 * How a bite feels, from what is on the line (rolled the moment the fish bites):
 * <ul>
 * <li>rare fish: a heavy splash and a deeper plop on top of vanilla's bobber splash;</li>
 * <li>legendary fish: that, plus a low bass note, a chime and a burst of sparkles, and the
 * bobber keeps sparkling while it is on;</li>
 * <li>lava: a hiss and a puff of smoke instead of a splash;</li>
 * <li>any bite: soft ticks while the fish pulls, quicker and higher as the window closes.</li>
 * </ul>
 * Vanilla sounds only.
 */
public final class BiteFeel {
    private BiteFeel() {}

    /** 0 common .. 3 legendary for the best fish on the line, -1 when it's no fish. */
    public static int rarity(List<ItemStack> onLine) {
        int best = -1;
        if (onLine == null) return best;
        for (ItemStack stack : onLine) {
            JournalFish fish = JournalFish.forItem(stack.getItem());
            if (fish != null) best = Math.max(best, Math.max(0, Math.min(3, fish.quality())));
        }
        return best;
    }

    /**
     * The moment a Nether or End rod's bobber settles in its medium: a sizzle on lava, a low
     * portal hum over the void. True once it has landed (water rods: right away, vanilla splashes).
     */
    public static boolean landed(FishingHook hook) {
        net.minecraft.world.entity.player.Player owner = hook.getPlayerOwner();
        FishingMedium medium = FishingMedium.of(owner);
        if (medium == FishingMedium.WATER) return true;
        if (!(hook.level() instanceof ServerLevel level)) return true;
        net.minecraft.core.BlockPos pos = hook.blockPosition();
        if (medium.fluidFor(level, pos, level.getFluidState(pos), owner).isEmpty()) return false;
        double x = hook.getX(), y = hook.getY(), z = hook.getZ();
        if (medium == FishingMedium.LAVA) {
            level.playSound(null, x, y, z, net.vg.fishingfrenzy.registry.ModSounds.LAVA_SPLASH.get(), SoundSource.NEUTRAL, 0.8F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            level.sendParticles(ParticleTypes.LAVA, x, y + 0.1D, z, 4, 0.15D, 0.0D, 0.15D, 0.0D);
            level.sendParticles(ParticleTypes.SMOKE, x, y + 0.2D, z, 6, 0.15D, 0.05D, 0.15D, 0.01D);
        } else {
            level.playSound(null, x, y, z, net.vg.fishingfrenzy.registry.ModSounds.VOID_SPLASH.get(), SoundSource.NEUTRAL, 0.8F, 1.0F);
            level.sendParticles(ParticleTypes.PORTAL, x, y + 0.2D, z, 16, 0.2D, 0.1D, 0.2D, 0.3D);
        }
        return true;
    }

    public static void bite(FishingHook hook, List<ItemStack> onLine) {
        if (!(hook.level() instanceof ServerLevel level)) return;
        double x = hook.getX(), y = hook.getY(), z = hook.getZ();
        int rarity = rarity(onLine);
        if (FishingMedium.of(hook.getPlayerOwner()) == FishingMedium.LAVA) {
            level.playSound(null, x, y, z, SoundEvents.LAVA_EXTINGUISH, SoundSource.NEUTRAL, 0.6F, 1.3F + level.getRandom().nextFloat() * 0.3F);
            level.playSound(null, x, y, z, SoundEvents.LAVA_POP, SoundSource.NEUTRAL, 0.8F, 0.8F);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.2D, z, 6, 0.15D, 0.1D, 0.15D, 0.02D);
            level.sendParticles(ParticleTypes.LAVA, x, y + 0.1D, z, 3 + rarity * 2, 0.1D, 0.0D, 0.1D, 0.0D);
        } else if (rarity >= 1) {
            level.playSound(null, x, y, z, net.vg.fishingfrenzy.registry.ModSounds.HEAVY_SPLASH.get(), SoundSource.NEUTRAL, 0.5F + rarity * 0.15F, 1.1F);
            level.playSound(null, x, y, z, SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.NEUTRAL, 0.9F, 0.55F);
            level.sendParticles(ParticleTypes.SPLASH, x, y + 0.1D, z, 24 + rarity * 12, 0.35D, 0.05D, 0.35D, 0.25D);
            level.sendParticles(ParticleTypes.BUBBLE, x, y - 0.2D, z, 10, 0.3D, 0.1D, 0.3D, 0.1D);
        }
        if (rarity == 3) {
            level.playSound(null, x, y, z, net.vg.fishingfrenzy.registry.ModSounds.LEGENDARY_BITE.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
            level.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.2F, 0.8F);
            level.sendParticles(ParticleTypes.END_ROD, x, y + 0.3D, z, 16, 0.2D, 0.2D, 0.2D, 0.08D);
        }
    }

    /** Every tick a fish is on: tension ticks, and sparkles over a legendary. */
    public static void onLine(FishingHook hook, int ticksLeft, List<ItemStack> onLine) {
        if (!(hook.level() instanceof ServerLevel level)) return;
        double x = hook.getX(), y = hook.getY(), z = hook.getZ();
        int every = ticksLeft > 12 ? 5 : 3;
        if (ticksLeft % every == 0) {
            float pitch = 1.1F + 0.9F * (1.0F - Math.min(40, ticksLeft) / 40.0F);
            level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.NEUTRAL, 0.25F, pitch);
        }
        int rarity = rarity(onLine);
        if (rarity == 3 && ticksLeft % 2 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, x, y + 0.25D, z, 1, 0.15D, 0.1D, 0.15D, 0.01D);
        } else if (rarity >= 1 && ticksLeft % 4 == 0) {
            level.sendParticles(ParticleTypes.GLOW, x, y + 0.2D, z, 1, 0.15D, 0.05D, 0.15D, 0.0D);
        }
    }
}
