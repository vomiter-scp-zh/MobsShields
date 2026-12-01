package com.vomiter.mobsshields.registry;

import com.vomiter.mobsshields.MobsShields;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ShieldEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, MobsShields.MOD_ID);
    public static final DeferredHolder<MobEffect, MobEffect> ZOMBIE_TRUCE =
            EFFECTS.register("zombie_truce", ZombieTruceEffect::new);

    private ShieldEffects() {}

    private static final class ZombieTruceEffect extends MobEffect {
        private ZombieTruceEffect() { super(MobEffectCategory.BENEFICIAL, 0x7C8650); }
    }
}
