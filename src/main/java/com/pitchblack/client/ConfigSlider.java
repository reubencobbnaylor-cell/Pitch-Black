package com.pitchblack.client;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

class ConfigSlider extends AbstractSliderButton {
    private final double min;
    private final double max;
    private final double step;
    private final DoubleConsumer setter;
    private final DoubleFunction<Component> label;

    ConfigSlider(int x, int y, int w, int h, double min, double max, double step, double current,
                 DoubleConsumer setter, DoubleFunction<Component> label) {
        super(x, y, w, h, Component.empty(), (current - min) / (max - min));
        this.min = min;
        this.max = max;
        this.step = step;
        this.setter = setter;
        this.label = label;
        this.updateMessage();
    }

    private double real() {
        double v = this.min + this.value * (this.max - this.min);
        v = Math.round(v / this.step) * this.step;
        return Math.max(this.min, Math.min(this.max, v));
    }

    @Override
    protected void updateMessage() {
        this.setMessage(this.label.apply(this.real()));
    }

    @Override
    protected void applyValue() {
        this.setter.accept(this.real());
    }
}
