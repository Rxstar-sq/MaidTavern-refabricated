package com.winexp.maidtavern.client.gui.brewing_list.widget;

import com.github.ysbbbbbb.kaleidoscopetavern.api.blockentity.IBarrel;
import com.winexp.maidtavern.client.gui.widget.ExtendedAbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Consumer;

public class BrewingListEntry extends ExtendedAbstractContainerWidget {
    public final int index;
    private final BrewSlider slider;
    private final Button button;

    public BrewingListEntry(int index, int x, int y, int width, int height, Consumer<BrewingListEntry> onButtonPress, Consumer<BrewingListEntry> onSliderApply, Component message) {
        super(x, y, width, height, message);
        this.index = index;
        slider = new BrewSlider(x + 20, y + 2, width - 40, 12, IBarrel.BREWING_STARTED, IBarrel.BREWING_FINISHED, IBarrel.BREWING_FINISHED, onSliderApply, this);
        button = Button.builder(Component.literal("+"), button1 -> onButtonPress.accept(BrewingListEntry.this))
                .bounds(x + width - 16, y, 16, 16)
                .build();
        addWidget(slider);
        addWidget(button);
    }

    public int getSliderValue() {
        return slider.getValueInt();
    }

    public void setSliderValue(int value) {
        slider.setValue(value);
    }

    public void setButtonText(Component text) {
        button.setMessage(text);
    }

    public void setButtonTooltip(Tooltip tooltip) {
        button.setTooltip(tooltip);
    }

    private static class BrewSlider extends AbstractSliderButton {
        private final int min;
        private final int max;
        private final Consumer<BrewingListEntry> onSliderApply;
        private final BrewingListEntry owner;

        public BrewSlider(int x, int y, int width, int height, int min, int max, int value,
                          Consumer<BrewingListEntry> onSliderApply, BrewingListEntry owner) {
            super(x, y, width, height, Component.empty(), toSliderValue(value, min, max));
            this.min = min;
            this.max = max;
            this.onSliderApply = onSliderApply;
            this.owner = owner;
            updateMessage();
        }

        private static double toSliderValue(int value, int min, int max) {
            return (double) (value - min) / (max - min);
        }

        public int getValueInt() {
            return min + (int) Math.round(this.value * (max - min));
        }

        public void setValue(int value) {
            this.value = Mth.clamp(toSliderValue(value, min, max), 0.0, 1.0);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            Component levelText = Component.translatable("message.kaleidoscope_tavern.barrel.brew_level." + getValueInt());
            setMessage(levelText);
        }

        @Override
        protected void applyValue() {
            onSliderApply.accept(owner);
        }
    }
}
