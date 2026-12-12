package com.example.ziyannooranimodulesix;

import androidx.annotation.StringRes;

/**
 * Groups a raw light reading (in lux) into a plain-language level for the screen.
 *
 * <p>Keeping this logic out of MainActivity means it can be unit tested without
 * an emulator, and MainActivity only has to read the sensor and update the views.</p>
 *
 * <p>Thresholds are approximate, based on common illuminance ranges:
 * under 10 lx is dark, under 200 lx is a dim room, under 1,000 lx is normal
 * indoor lighting, under 10,000 lx is overcast daylight, and anything higher
 * is direct sunlight.</p>
 */
public enum LightLevel {
    DARK(R.string.level_dark),
    DIM(R.string.level_dim),
    INDOOR(R.string.level_indoor),
    BRIGHT(R.string.level_bright),
    SUNLIGHT(R.string.level_sunlight);

    static final float DIM_MIN_LUX = 10f;
    static final float INDOOR_MIN_LUX = 200f;
    static final float BRIGHT_MIN_LUX = 1_000f;
    static final float SUNLIGHT_MIN_LUX = 10_000f;

    @StringRes
    private final int labelRes;

    LightLevel(@StringRes int labelRes) {
        this.labelRes = labelRes;
    }

    /** @return the string resource that describes this level on screen. */
    @StringRes
    public int getLabelRes() {
        return labelRes;
    }

    /**
     * Maps a lux value to a light level.
     *
     * @param lux illuminance reported by the light sensor (event.values[0])
     * @return the matching level; negative or NaN input is treated as DARK
     */
    public static LightLevel fromLux(float lux) {
        if (Float.isNaN(lux) || lux < DIM_MIN_LUX) {
            return DARK;
        } else if (lux < INDOOR_MIN_LUX) {
            return DIM;
        } else if (lux < BRIGHT_MIN_LUX) {
            return INDOOR;
        } else if (lux < SUNLIGHT_MIN_LUX) {
            return BRIGHT;
        }
        return SUNLIGHT;
    }
}
