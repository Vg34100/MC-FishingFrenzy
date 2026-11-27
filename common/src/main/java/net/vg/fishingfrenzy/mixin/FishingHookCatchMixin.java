package net.vg.fishingfrenzy.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.vg.fishingfrenzy.item.fish.FishCatchFilter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Vanilla rods follow the fish settings too (switched-off fish, catch multiplier). */
@Mixin(FishingHook.class)
public abstract class FishingHookCatchMixin {
    @Redirect(method = "retrieve", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
    private ObjectArrayList<ItemStack> fishingfrenzy$filterCatch(LootTable table, LootParams params) {
        FishingHook self = (FishingHook) (Object) this;
        return new ObjectArrayList<>(FishCatchFilter.filter(table.getRandomItems(params), () -> table.getRandomItems(params), self.level().getRandom(),
                new FishCatchFilter.Spot((net.minecraft.server.level.ServerLevel) self.level(), self.position(), params.getLuck())));
    }
}
