package com.vomiter.mobsshields.data;

import com.vomiter.mobsshields.MobsShields;
import com.vomiter.mobsshields.data.loot.AddShieldLootModifier;
import com.vomiter.mobsshields.registry.ShieldItems;
import net.minecraft.data.PackOutput;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

public final class ShieldChestLoot extends GlobalLootModifierProvider {
    public ShieldChestLoot(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, MobsShields.MOD_ID);
    }

    @Override
    protected void start() {
        chest(BuiltInLootTables.BASTION_HOGLIN_STABLE, ShieldItems.HOGLIN_SHIELD.get(), 0.20F);
        chest(BuiltInLootTables.BASTION_TREASURE, ShieldItems.GOLDEN_HOGLIN_SHIELD.get(), 0.5F);
        chest(BuiltInLootTables.BASTION_OTHER, ShieldItems.HOGLIN_SHIELD.get(), 0.10F);
        chest(BuiltInLootTables.SHIPWRECK_TREASURE, ShieldItems.SQUID_SHIELD.get(), 0.15F);
        chest(BuiltInLootTables.UNDERWATER_RUIN_BIG, ShieldItems.SQUID_SHIELD.get(), 0.10F);
    }

    private void chest(ResourceKey<LootTable> table, Item shield, float chance) {
        add(table.location().getPath(), new AddShieldLootModifier(new LootItemCondition[]{
                LootTableIdCondition.builder(table.location()).build(),
                LootItemRandomChanceCondition.randomChance(chance).build()
        }, shield));
    }
}
