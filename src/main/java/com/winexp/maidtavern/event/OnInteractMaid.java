package com.winexp.maidtavern.event;

import com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent;
import com.winexp.maidtavern.item.MaidInteractionItem;

public class OnInteractMaid {
    public static void register() {
        InteractMaidEvent.CALLBACK.register(event -> {
            if (event.getStack().getItem() instanceof MaidInteractionItem item) {
                if (item.useOnMaid(event.getWorld(), event.getPlayer(), event.getMaid(), event.getStack())) {
                    event.setCanceled(true);
                }
            }
        });
    }
}
