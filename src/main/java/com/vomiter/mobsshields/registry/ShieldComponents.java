package com.vomiter.mobsshields.registry;

import com.vomiter.mobsshields.MobsShields;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ShieldComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MobsShields.MOD_ID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CustomData>> COUNTERATTACK =
            COMPONENTS.register("counterattack", () -> DataComponentType.<CustomData>builder()
                    .persistent(CustomData.CODEC).networkSynchronized(CustomData.STREAM_CODEC).build());

    private ShieldComponents() {}
}
