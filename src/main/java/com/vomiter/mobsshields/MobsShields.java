package com.vomiter.mobsshields;

import com.vomiter.mobsshields.client.ClientEvents;
import com.vomiter.mobsshields.common.counterattack.CounterattackHandler;
import com.vomiter.mobsshields.registry.ShieldEffects;
import com.vomiter.mobsshields.common.counterattack.reinforcement.RottenFleshReinforcements;
import com.vomiter.mobsshields.common.ShieldConfig;
import com.vomiter.mobsshields.data.loot.AddShieldLootModifier;
import com.vomiter.mobsshields.registry.ShieldItems;
import com.vomiter.mobsshields.registry.ShieldComponents;
import com.vomiter.mobsshields.data.ModDataGenerators;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.item.CreativeModeTabs;

@Mod(MobsShields.MOD_ID)
public final class MobsShields {
    public static final String MOD_ID = "mobsshields";

    public MobsShields(IEventBus bus, ModContainer container) {
        ShieldItems.ITEMS.register(bus);
        ShieldComponents.COMPONENTS.register(bus);
        ShieldEffects.EFFECTS.register(bus);
        AddShieldLootModifier.SERIALIZERS.register(bus);
        bus.addListener(ModDataGenerators::gather);
        bus.addListener(this::creativeTab);
        container.registerConfig(ModConfig.Type.SERVER, ShieldConfig.SPEC);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientEvents.register(bus);
        }
        RottenFleshReinforcements.init();
        CounterattackHandler.init();
    }

    private void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ShieldItems.HOGLIN_SHIELD.get());
            event.accept(ShieldItems.GOLDEN_HOGLIN_SHIELD.get());
            event.accept(ShieldItems.SQUID_SHIELD.get());
            event.accept(ShieldItems.ROTTEN_FLESH_SHIELD.get());
            event.accept(ShieldItems.WITHER_RIB_SHIELD.get());
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
