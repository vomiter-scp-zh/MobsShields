package com.vomiter.mobsshields.common.counterattack;

import com.vomiter.mobsshields.MobsShields;
import com.vomiter.mobsshields.common.item.AbstractMobShieldItem;
import com.vomiter.mobsshields.registry.ShieldComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CounterattackHandler {
    public static final ResourceKey<DamageType> COUNTERATTACK = ResourceKey.create(
            Registries.DAMAGE_TYPE, MobsShields.id("hoglin_counterattack"));
    private static final Deque<PendingCounterattack> PENDING = new ArrayDeque<>();

    private CounterattackHandler() {}

    public static void init(){
        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST, Events::onShieldBlock);
        bus.addListener(Events::onServerTick);
        bus.addListener(Events::onServerStopped);
    }

    static class Events{
        public static void onShieldBlock(LivingShieldBlockEvent event) {
            LivingEntity holder = event.getEntity();
            if (holder.level().isClientSide() || !event.getBlocked() || event.getBlockedDamage() <= 0) return;
            DamageSource source = event.getDamageSource();
            // Counterattacks cannot start shield-to-shield recursion. Arrows/tridents do not count as melee.
            if (source.is(COUNTERATTACK) || !(source.getDirectEntity() instanceof LivingEntity attacker)
                    || source.getEntity() != attacker || attacker == holder) return;
            ItemStack shield = holder.getUseItem();
            if (!(shield.getItem() instanceof AbstractMobShieldItem)) return;
            // Remember the attacking stack before vanilla can break it or change equipment this tick.
            ItemStack weapon = attacker.getMainHandItem();
            PENDING.addLast(new PendingCounterattack(event, holder, attacker, shield, weapon, weapon.isEmpty(),
                    CounterattackContext.isWeapon(weapon)));
        }

        public static void onServerTick(ServerTickEvent.Post event) {
            // The original hit and all other event listeners finish before we deal retaliation damage.
            while (!PENDING.isEmpty()) execute(PENDING.removeFirst());
        }

        public static void onServerStopped(ServerStoppedEvent event) {
            PENDING.clear();
        }
    }


    private static void execute(PendingCounterattack pending) {
        LivingShieldBlockEvent event = pending.event();
        LivingEntity holder = pending.holder();
        LivingEntity attacker = pending.attacker();
        ItemStack shield = pending.shield();
        // The event clamps against remaining damage; the container retains the actual blocked amount.
        float blockedDamage = event.getDamageContainer().getBlockedDamage();
        if (event.isCanceled() || !event.getBlocked() || blockedDamage <= 0 || !holder.isAlive() || !attacker.isAlive()
                || holder.level() != attacker.level() || !(holder.level() instanceof ServerLevel level)
                || shield.isEmpty() || (holder.getMainHandItem() != shield && holder.getOffhandItem() != shield)) return;
        long now = level.getGameTime();
        String dimension = level.dimension().location().toString();
        CompoundTag state = new CompoundTag();
        state.putLong("tick", now);
        state.putString("dimension", dimension);
        // Standard equipment/container synchronization carries this to the holder and tracking players.
        shield.set(ShieldComponents.COUNTERATTACK.get(), CustomData.of(state));
        AbstractMobShieldItem item = (AbstractMobShieldItem) shield.getItem();
        item.counterattack(new CounterattackContext(level, holder, attacker, shield, blockedDamage,
                pending.attackWeapon(), pending.barehanded(), pending.weaponAttack()));
    }

    private record PendingCounterattack(LivingShieldBlockEvent event, LivingEntity holder,
                                        LivingEntity attacker, ItemStack shield,
                                        ItemStack attackWeapon, boolean barehanded, boolean weaponAttack) {}
}
