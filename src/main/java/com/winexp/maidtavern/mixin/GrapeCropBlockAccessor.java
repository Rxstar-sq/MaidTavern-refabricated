package com.winexp.maidtavern.mixin;

import com.github.ysbbbbbb.kaleidoscopetavern.block.plant.GrapeCropBlock;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Supplier;

@Mixin(GrapeCropBlock.class)
public interface GrapeCropBlockAccessor {
    @Accessor("shearResult")
    Supplier<ItemStack> getShearResult();
}
