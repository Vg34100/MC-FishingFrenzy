package net.vg.fishingfrenzy.util;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

//? if >=1.21 {
public record StatusEffectEntry(Holder<MobEffect> effect, int duration, int amplifier, float chance) {
//? } else {
/*public record StatusEffectEntry(MobEffect effect, int duration, int amplifier, float chance) {
*///? }
}

