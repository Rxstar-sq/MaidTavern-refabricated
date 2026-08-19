package com.winexp.maidtavern.client.mixin;

import com.winexp.maidtavern.item.MouseScrollingItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fabric 版说明：原 NeoForge 版使用 InputEvent.MouseScrollingEvent，
 * Fabric 无对应事件，直接混入 MouseHandler.onScroll 实现同等拦截。
 */
@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void maidtavern$onMouseScroll(long windowPointer, double xOffset, double yOffset, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) return;
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof MouseScrollingItem mouseScrollingItem) {
            if (mouseScrollingItem.onMouseScroll(player, stack, xOffset, yOffset)) {
                ci.cancel();
            }
        }
    }
}
