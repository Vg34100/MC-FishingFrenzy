package net.vg.fishingfrenzy.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.vg.fishingfrenzy.entity.DeluxeFishingHook;
import net.vg.fishingfrenzy.entity.HookedCatch;
import net.vg.fishingfrenzy.feel.BiteFeel;
import net.vg.fishingfrenzy.item.fish.FishCatchFilter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla rods follow the fish settings too (switched-off fish, catch multiplier), and every hook
 * rolls its catch when the fish bites, so the bite can sound like what is on the line.
 */
@Mixin(FishingHook.class)
public abstract class FishingHookCatchMixin implements HookedCatch {
    @Shadow private int nibble;
    @Shadow @Final private int luck;

    @Unique private List<ItemStack> fishingfrenzy$onLine;
    @Unique private int fishingfrenzy$lastNibble;
    @Unique private boolean fishingfrenzy$landed;

    @Redirect(method = "retrieve", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
    private ObjectArrayList<ItemStack> fishingfrenzy$filterCatch(LootTable table, LootParams params) {
        List<ItemStack> ready = fishingfrenzy$takeCatch();
        if (ready != null) return new ObjectArrayList<>(ready);
        return new ObjectArrayList<>(fishingfrenzy$roll(table, params));
    }

    @Unique
    private List<ItemStack> fishingfrenzy$roll(LootTable table, LootParams params) {
        FishingHook self = (FishingHook) (Object) this;
        return FishCatchFilter.filter(table.getRandomItems(params), () -> table.getRandomItems(params), self.level().getRandom(),
                new FishCatchFilter.Spot((ServerLevel) self.level(), self.position(), params.getLuck()));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void fishingfrenzy$bite(CallbackInfo ci) {
        FishingHook self = (FishingHook) (Object) this;
        if (self.level().isClientSide() || self.isRemoved()) return;
        if (!fishingfrenzy$landed) fishingfrenzy$landed = BiteFeel.landed(self);
        if (nibble > 0 && fishingfrenzy$lastNibble <= 0) {
            Player player = self.getPlayerOwner();
            ItemStack rod = player == null ? ItemStack.EMPTY
                    : player.getMainHandItem().getItem() instanceof FishingRodItem ? player.getMainHandItem() : player.getOffhandItem();
            if (player != null && rod.getItem() instanceof FishingRodItem) {
                fishingfrenzy$onLine = self instanceof DeluxeFishingHook deluxe ? deluxe.rollCatch(rod) : fishingfrenzy$rollVanilla(player, rod);
                BiteFeel.bite(self, fishingfrenzy$onLine);
            }
        } else if (nibble > 0) {
            BiteFeel.onLine(self, nibble, fishingfrenzy$onLine);
        } else if (fishingfrenzy$lastNibble > 0) {
            fishingfrenzy$onLine = null;   // it got away
        }
        fishingfrenzy$lastNibble = nibble;
    }

    /** The same roll vanilla's retrieve makes. */
    @Unique
    private List<ItemStack> fishingfrenzy$rollVanilla(Player player, ItemStack rod) {
        FishingHook self = (FishingHook) (Object) this;
        LootParams params = new LootParams.Builder((ServerLevel) self.level())
                .withParameter(LootContextParams.ORIGIN, self.position())
                .withParameter(LootContextParams.TOOL, rod)
                .withParameter(LootContextParams.THIS_ENTITY, self)
                .withLuck((float) luck + player.getLuck())
                .create(LootContextParamSets.FISHING);
        //? if >=1.21 {
        LootTable table = Objects.requireNonNull(self.level().getServer()).reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);
        //? } else {
        /*LootTable table = Objects.requireNonNull(self.level().getServer()).getLootData().getLootTable(BuiltInLootTables.FISHING);
        *///? }
        return fishingfrenzy$roll(table, params);
    }

    @Override
    public List<ItemStack> fishingfrenzy$onLine() {
        return fishingfrenzy$onLine;
    }

    @Override
    public List<ItemStack> fishingfrenzy$takeCatch() {
        List<ItemStack> catchNow = fishingfrenzy$onLine;
        fishingfrenzy$onLine = null;
        return catchNow;
    }
}
