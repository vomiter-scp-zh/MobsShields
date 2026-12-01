package com.vomiter.mobsshields.common.item;

import com.vomiter.mobsshields.common.counterattack.CounterattackContext;
import com.vomiter.mobsshields.registry.ShieldComponents;
import com.vomiter.mobsshields.common.counterattack.ShieldCounterattack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;

import java.util.Objects;

public abstract class AbstractMobShieldItem extends ShieldItem {
    private final ShieldCounterattack counterattack;

    protected AbstractMobShieldItem(Properties properties, ShieldCounterattack counterattack) {
        super(properties);
        this.counterattack = Objects.requireNonNull(counterattack);
    }

    public final void counterattack(CounterattackContext context) {
        counterattack.execute(context);
    }

    protected abstract Item repairMaterial();

    @Override
    public final boolean isValidRepairItem(ItemStack shield, ItemStack material) {
        return material.is(repairMaterial());
    }

    @Override
    public final boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (slotChanged || !ItemStack.isSameItem(oldStack, newStack)) return true;
        ItemStack oldCopy = oldStack.copy();
        ItemStack newCopy = newStack.copy();
        oldCopy.remove(ShieldComponents.COUNTERATTACK.get());
        newCopy.remove(ShieldComponents.COUNTERATTACK.get());
        oldCopy.setDamageValue(0);
        newCopy.setDamageValue(0);
        return !ItemStack.isSameItemSameComponents(oldCopy, newCopy);
    }
}
