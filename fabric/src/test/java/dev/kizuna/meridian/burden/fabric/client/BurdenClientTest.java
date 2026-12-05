package dev.kizuna.meridian.burden.fabric.client;

import static org.junit.Assert.assertEquals;

import dev.kizuna.bs3d.weights.client.WeightTiers;
import dev.kizuna.meridian.burden.fabric.BurdenView;
import java.util.List;
import org.junit.Test;

/** 登记给 Weights 的档位线：四档换成负重条的三种颜色，起算克数不变。 */
public final class BurdenClientTest {
    private static final double OVERLOAD = 4.2;

    @Test
    public void fourTiersBecomeThreeColoursWithAllFourLines() {
        // 70 kg 参考负重、×4.2 超载线：轻是正常，中和重都是偏重，超载是超重。
        var view = new BurdenView(true, 9_000, 18_000, 1 + 18.0 / 70, 70, OVERLOAD);
        assertEquals(List.of(new WeightTiers.Tier(0, WeightTiers.Level.NORMAL),
                        new WeightTiers.Tier(35_000, WeightTiers.Level.HEAVY),
                        new WeightTiers.Tier(70_000, WeightTiers.Level.HEAVY),
                        new WeightTiers.Tier(224_000, WeightTiers.Level.OVERLOADED)),
                BurdenClient.weightTiers(view));
    }

    @Test
    public void lowOverloadLineLeavesOnlyNormalAndOverloaded() {
        var view = new BurdenView(true, 0, 0, 1, 70, 1.2);
        assertEquals(List.of(new WeightTiers.Tier(0, WeightTiers.Level.NORMAL),
                        new WeightTiers.Tier(14_000, WeightTiers.Level.OVERLOADED)),
                BurdenClient.weightTiers(view));
    }
}
