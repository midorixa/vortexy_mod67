package cn.noryea.vortexmod.gui;

import cn.noryea.vortexmod.config.VortexModConfig;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

/**
 * Slider for an item size from 10 % to 400 % in 5 % steps. 100 % sits exactly in the middle
 * (left half: 10-100 %, right half: 100-400 %).
 */
final class ScaleSlider extends SliderWidget {
    private final Text label;
    private final Consumer<Float> onChange;

    ScaleSlider(int x, int y, int width, int height, Text label, float scale, Consumer<Float> onChange) {
        super(x, y, width, height, Text.empty(), scaleToValue(scale));
        this.label = label;
        this.onChange = onChange;
        this.updateMessage();
    }

    void setScale(float scale) {
        this.value = scaleToValue(scale);
        this.updateMessage();
    }

    @Override
    protected void updateMessage() {
        String percent = Ui.percent(valueToScale(this.value));
        if (this.label == null) {
            this.setMessage(Text.literal(percent));
        } else {
            this.setMessage(Text.empty().append(this.label).append(Text.literal(": " + percent)));
        }
    }

    @Override
    protected void applyValue() {
        float scale = valueToScale(this.value);
        this.value = scaleToValue(scale); // handle jumps to the 5 % step
        this.onChange.accept(scale);
    }

    private static double scaleToValue(float scale) {
        float s = VortexModConfig.clamp(scale);
        if (s <= 1.0F) {
            return (s - VortexModConfig.MIN_SCALE) / (1.0F - VortexModConfig.MIN_SCALE) * 0.5;
        }
        return 0.5 + (s - 1.0F) / (VortexModConfig.MAX_SCALE - 1.0F) * 0.5;
    }

    private static float valueToScale(double value) {
        double s;
        if (value <= 0.5) {
            s = VortexModConfig.MIN_SCALE + value / 0.5 * (1.0 - VortexModConfig.MIN_SCALE);
        } else {
            s = 1.0 + (value - 0.5) / 0.5 * (VortexModConfig.MAX_SCALE - 1.0);
        }
        return VortexModConfig.snap((float) s);
    }
}
