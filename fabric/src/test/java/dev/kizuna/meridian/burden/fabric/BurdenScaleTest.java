package dev.kizuna.meridian.burden.fabric;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** 出身倍数连乘的边界：服主写出极端数值时，结算仍得到有限的设置和倍率，不在 tick 里抛异常。 */
public final class BurdenScaleTest {
    private static final double UNAVAILABLE_MULTIPLIER = 4.2;
    private static final BurdenSettings SEVENTY_KG =
            new BurdenSettings(70, UNAVAILABLE_MULTIPLIER, UNAVAILABLE_MULTIPLIER);
    private static final double HUGE = 1e200;
    private static final double TINY = 1e-200;
    private static final double PRECISION = 1e-12;

    @Test
    public void ordinaryScalesStillMultiply() {
        assertEquals(1.25 * 2, BurdenSettings.combinedScale(List.of(1.25, 2.0)), PRECISION);
        assertEquals(1, BurdenSettings.combinedScale(List.of()), 0);
    }

    @Test
    public void overflowingProductStaysUsable() {
        // 两条 1e200 连乘溢出成无穷，参考负重跟着无穷，构造设置就会抛异常。
        double scale = BurdenSettings.combinedScale(List.of(HUGE, HUGE));
        var settings = SEVENTY_KG.withReferenceScale(scale);
        assertTrue(Double.isFinite(settings.referenceKilograms()));
        assertTrue(Double.isFinite(BurdenReading.of(Long.MAX_VALUE, Long.MAX_VALUE, settings).multiplier()));
    }

    @Test
    public void underflowingProductStaysUsable() {
        // 两条 1e-200 连乘下溢成 0，参考负重是除数；极小但非零时倍率又会变成无穷。
        double scale = BurdenSettings.combinedScale(List.of(TINY, TINY));
        var settings = SEVENTY_KG.withReferenceScale(scale);
        assertTrue(settings.referenceKilograms() > 0);
        assertTrue(Double.isFinite(BurdenReading.of(Long.MAX_VALUE, Long.MAX_VALUE, settings).multiplier()));
        double single = BurdenSettings.combinedScale(List.of(TINY));
        assertTrue(Double.isFinite(BurdenReading.of(Long.MAX_VALUE, Long.MAX_VALUE,
                SEVENTY_KG.withReferenceScale(single)).multiplier()));
    }
}
