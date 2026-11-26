package net.vg.fishingfrenzy.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
//? if >=26.1 {
import net.minecraft.world.InteractionResult;
//? } else {
/*import net.minecraft.world.InteractionResultHolder;
*///? }
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
//? if >=26.1 {
import net.minecraft.world.item.ItemStackTemplate;
//? } else {
//? }
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BundleContents;
//? if >=26.1 {
import net.minecraft.world.item.component.TooltipDisplay;
//? } else {
//? }
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.vg.fishingfrenzy.entity.DeluxeFishingHook;
import net.vg.fishingfrenzy.item.bait.BaitItem;
import net.vg.fishingfrenzy.item.bait.BaitProperties;
import org.apache.commons.lang3.math.Fraction;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
//? if >=26.1 {
import java.util.function.Consumer;
//? } else {
//? }
import java.util.stream.Collectors;

public class DeluxeFishingRodItem extends FishingRodItem {
    private static final int BAR_COLOR = 0xFF6666FF;
    private static final int TOOLTIP_MAX_WEIGHT = 64;

    private final FishingMedium medium;

    public DeluxeFishingRodItem(Properties properties) {
        this(properties, FishingMedium.WATER);
    }

    public DeluxeFishingRodItem(Properties properties, FishingMedium medium) {
        super(properties);
        this.medium = medium;
    }

    /** Water for the Deluxe rod, lava for the Nether rod, the void for the End rod. */
    public FishingMedium medium() {
        return medium;
    }

    @Override
    //? if >=26.1 {
    public InteractionResult use(Level pLevel, Player pPlayer, InteractionHand pHand) {
    //? } else {
    /*public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
    *///? }
        ItemStack rodStack = pPlayer.getItemInHand(pHand);
        ItemStack baitStack = findBaitInBundle(rodStack);

        if (pPlayer.fishing != null) {
            if (!pLevel.isClientSide()) {
                int i = pPlayer.fishing.retrieve(rodStack);
                //? if >=26.1 {
                rodStack.hurtAndBreak(i, pPlayer, pHand);
                //? } else {
                /*rodStack.hurtAndBreak(i, pPlayer, LivingEntity.getSlotForHand(pHand));
                *///? }
            }

            pLevel.playSound((Player)null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 1.0F, 0.4F / (pLevel.getRandom().nextFloat() * 0.4F + 0.8F));
            pPlayer.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
        } else {
            pLevel.playSound((Player)null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (pLevel.getRandom().nextFloat() * 0.4F + 0.8F));
            if (pLevel instanceof ServerLevel serverlevel) {
                int lureLevel = (int)(EnchantmentHelper.getFishingTimeReduction(serverlevel, rodStack, pPlayer) * 20.0F);
                int luckLevel = EnchantmentHelper.getFishingLuckBonus(serverlevel, rodStack, pPlayer);
                if (pPlayer instanceof net.minecraft.server.level.ServerPlayer angler && net.vg.fishingfrenzy.journal.FishJournal.complete(angler)) {
                    luckLevel++; // Master Angler reward
                }

                if (!baitStack.isEmpty()) {
                    BaitProperties baitProperties = (BaitProperties) baitStack.getItem();
                    luckLevel += baitProperties.getLuckBonus();
                    lureLevel += baitProperties.getLureBonus();
                }

                serverlevel.addFreshEntity(new DeluxeFishingHook(pPlayer, pLevel, luckLevel, lureLevel, baitStack));
            }

            pPlayer.awardStat(Stats.ITEM_USED.get(this));
            pPlayer.gameEvent(GameEvent.ITEM_INTERACT_START);
        }

        //? if >=26.1 {
        return InteractionResult.SUCCESS;
        //? } else {
        /*return InteractionResultHolder.sidedSuccess(rodStack, pLevel.isClientSide);
        *///? }

    }


    //    Bundle Component Properties
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) {
            return false;
        } else {
            BundleContents bundleContents = (BundleContents)stack.get(DataComponents.BUNDLE_CONTENTS);
            if (bundleContents == null) {
                return false;
            } else {
                ItemStack itemStack = slot.getItem();
                //? if >=26.3 {
                /*BundleContents.Mutable mutable = bundleContents.asMutable();
                *///? } else {
                BundleContents.Mutable mutable = new BundleContents.Mutable(bundleContents);
                //? }
                if (itemStack.isEmpty()) {
                    this.playRemoveOneSound(player);
                    ItemStack itemStack2 = mutable.removeOne();
                    if (itemStack2 != null) {
                        ItemStack itemStack3 = slot.safeInsert(itemStack2);
                        mutable.tryInsert(itemStack3);
                    }
                } else if (itemStack.getItem().canFitInsideContainerItems() && isBait(itemStack)) {
                    int i = mutable.tryTransfer(slot, player);
                    if (i > 0) {
                        this.playInsertSound(player);
                    }
                }

                stack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());
                return true;
            }
        }
    }

    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action == ClickAction.SECONDARY && slot.allowModification(player)) {
            BundleContents bundleContents = (BundleContents)stack.get(DataComponents.BUNDLE_CONTENTS);
            if (bundleContents == null) {
                return false;
            } else {
                //? if >=26.3 {
                /*BundleContents.Mutable mutable = bundleContents.asMutable();
                *///? } else {
                BundleContents.Mutable mutable = new BundleContents.Mutable(bundleContents);
                //? }
                if (other.isEmpty()) {
                    ItemStack itemStack = mutable.removeOne();
                    if (itemStack != null) {
                        this.playRemoveOneSound(player);
                        access.set(itemStack);
                    }
                } else if (isBait(other)) {
                    int i = mutable.tryInsert(other);
                    if (i > 0) {
                        this.playInsertSound(player);
                    }
                }

                stack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());
                return true;
            }
        } else {
            return false;
        }
    }

    // Bundle stuff
    private ItemStack findBaitInBundle(ItemStack rodStack) {
        BundleContents bundleContentsComponent = rodStack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        if (bundleContentsComponent.isEmpty()) {
            return ItemStack.EMPTY;
        }
        //? if >=26.1 {
        for (ItemStackTemplate template : bundleContentsComponent.items()) {
            if (template.item().value() instanceof BaitItem) {
                return template.create();
        //? } else {
        /*for (ItemStack itemStack : bundleContentsComponent.items()) {
            if (itemStack.getItem() instanceof BaitItem) {
                return itemStack.copy();
        *///? }
//                return template.toStack();
//                I am unsure if this is the correct one.
            }
        }
        return ItemStack.EMPTY;
    }

    public void decrementBaitInBundle(ItemStack rodStack) {
        decrementBaitInBundle(rodStack, findBaitInBundle(rodStack));
    }

    public void decrementBaitInBundle(ItemStack rodStack, ItemStack usedBait) {
        if (usedBait.isEmpty()) return;
        BundleContents bundleContentsComponent = rodStack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        //? if >=26.3 {
        /*List<ItemStack> stacks = bundleContentsComponent.itemCopies().collect(Collectors.toList());
        *///? } else if >=26.1 {
        List<ItemStack> stacks = bundleContentsComponent.itemCopyStream().collect(Collectors.toList());
        //? } else {
        /*List<ItemStack> stacks = java.util.stream.StreamSupport.stream(bundleContentsComponent.items().spliterator(), false).map(ItemStack::copy).collect(Collectors.toList());
        *///? }
        Random random = new Random();

        boolean modified = false;
        for (ItemStack itemStack : stacks) {
            if (itemStack.getItem() instanceof BaitProperties baitProperties
                    && ItemStack.isSameItemSameComponents(itemStack, usedBait)) {
                if (random.nextFloat() <= baitProperties.getUseChance()) {
                    itemStack.shrink(1);
                    modified = true;
                }
                break;
            }
        }

        if (modified) {
            stacks.removeIf(ItemStack::isEmpty);
            if (stacks.isEmpty()) {
                rodStack.set(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
            } else {
                //? if >=26.1 {
                List<ItemStackTemplate> templates = stacks.stream()
                        .map(ItemStackTemplate::fromNonEmptyStack)
                        .collect(Collectors.toList());
                rodStack.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(templates));
                //? } else {
                /*rodStack.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(stacks));
                *///? }
            }
        }
    }


    //? if >=26.1 {
    @Override
    public boolean isBarVisible(ItemStack stack) {
    //? } else {
    /*public boolean isBundleBarVisible(ItemStack stack) {
    *///? }
        BundleContents bundleContents = (BundleContents)stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        //? if >=26.1 {
        return bundleContents.weight().result().map(w -> w.compareTo(Fraction.ZERO) > 0).orElse(false);
        //? } else {
        /*return bundleContents.weight().compareTo(Fraction.ZERO) > 0;
        *///? }
    }

    //? if >=26.1 {
    @Override
    public int getBarWidth(ItemStack stack) {
    //? } else {
    /*public int getBundleBarWidth(ItemStack stack) {
    *///? }
        BundleContents bundleContents = (BundleContents)stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        //? if >=26.1 {
        return bundleContents.weight().result().map(w -> Math.min(1 + Mth.mulAndTruncate(w, 12), 13)).orElse(0);
        //? } else {
        /*return Math.min(1 + Mth.mulAndTruncate(bundleContents.weight(), 12), 13);
        *///? }
    }

    //? if >=26.1 {
    @Override
    public int getBarColor(ItemStack stack) {
    //? } else {
    /*public int getBundleBarColor() {
    *///? }
        return BAR_COLOR;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null || contents.isEmpty()) return Optional.empty();
        return Optional.of(new BundleTooltip(contents));
    }

    @Override
    //? if >=26.1 {
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> addLine, TooltipFlag tooltipFlag) {
    //? } else {
    /*public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag tooltipFlag) {
    *///? }
        BundleContents bundleContents = stack.get(DataComponents.BUNDLE_CONTENTS);
        //? if >=26.1 {
        addLine.accept(Component.translatable("item.fishingfrenzy.deluxe_fishing_rod.hint").withStyle(ChatFormatting.DARK_GRAY));
        //? } else {
        /*tooltip.add(Component.translatable("item.fishingfrenzy.deluxe_fishing_rod.hint").withStyle(ChatFormatting.DARK_GRAY));
        *///? }
        if (bundleContents != null) {
            //? if >=26.1 {
            int used = bundleContents.weight().result().map(w -> Mth.mulAndTruncate(w, 64)).orElse(0);
            addLine.accept(Component.literal("Bait: " + used + "/64").withStyle(ChatFormatting.GRAY));
            //? } else {
            /*int used = Mth.mulAndTruncate(bundleContents.weight(), 64);
            tooltip.add(Component.literal("Bait: " + used + "/64").withStyle(ChatFormatting.GRAY));
            *///? }
        }
    }

    public void onDestroyed(ItemEntity itemEntity) {
        BundleContents bundleContents = (BundleContents)itemEntity.getItem().get(DataComponents.BUNDLE_CONTENTS);
        if (bundleContents != null) {
            itemEntity.getItem().set(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
//            ItemUtils.onContainerDestroyed(itemEntity, bundleContents.itemsCopy());
            //? if >=26.3 {
            /*ItemUtils.onContainerDestroyed(itemEntity, bundleContents.itemCopies());
            *///? } else if >=26.1 {
            ItemUtils.onContainerDestroyed(itemEntity, bundleContents.itemCopyStream());
            //? } else {
            /*ItemUtils.onContainerDestroyed(itemEntity, bundleContents.itemsCopy());
            *///? }

        }
    }

    // Check if the given stack is a bait item
    private boolean isBait(ItemStack stack) {
        return stack.getItem() instanceof BaitItem; //* Change to BaitItem when created
    }

    //    Bundle Sounds
    private void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }
}
