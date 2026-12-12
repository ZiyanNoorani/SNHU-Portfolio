package com.example.ziyannooranimodulesix;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Local unit tests for LightLevel. These run on the development machine
 * (right-click the file > Run 'LightLevelTest') and need no emulator.
 */
public class LightLevelTest {

    @Test
    public void zeroLux_isDark() {
        assertEquals(LightLevel.DARK, LightLevel.fromLux(0f));
    }

    @Test
    public void invalidInput_isDark() {
        assertEquals(LightLevel.DARK, LightLevel.fromLux(-5f));
        assertEquals(LightLevel.DARK, LightLevel.fromLux(Float.NaN));
    }

    @Test
    public void boundaries_moveToNextLevel() {
        assertEquals(LightLevel.DARK, LightLevel.fromLux(9.9f));
        assertEquals(LightLevel.DIM, LightLevel.fromLux(10f));
        assertEquals(LightLevel.DIM, LightLevel.fromLux(199.9f));
        assertEquals(LightLevel.INDOOR, LightLevel.fromLux(200f));
        assertEquals(LightLevel.INDOOR, LightLevel.fromLux(999.9f));
        assertEquals(LightLevel.BRIGHT, LightLevel.fromLux(1_000f));
        assertEquals(LightLevel.BRIGHT, LightLevel.fromLux(9_999f));
        assertEquals(LightLevel.SUNLIGHT, LightLevel.fromLux(10_000f));
    }

    @Test
    public void veryBrightReading_isSunlight() {
        assertEquals(LightLevel.SUNLIGHT, LightLevel.fromLux(40_000f));
    }
}
