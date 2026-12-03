package ie.semyon.brewhouse;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

// spilled drink underfoot: the vanilla friction attribute makes any block slide like ice
public final class Slippery extends MobEffect {
	// friction is 1 - (1 - block) * modifier, so 0.05 turns normal ground (0.6) into ice (0.98)
	private static final double FRICTION_CHANGE = -0.95;

	public static final Holder<MobEffect> EFFECT = Registry.registerForHolder(
		BuiltInRegistries.MOB_EFFECT,
		Brewhouse.id("slippery"),
		new Slippery().addAttributeModifier(Attributes.FRICTION_MODIFIER, Brewhouse.id("effect.slippery"), FRICTION_CHANGE, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

	private Slippery() {
		super(MobEffectCategory.NEUTRAL, 0x9FD3F0);
	}

	static void init() {
	}
}
