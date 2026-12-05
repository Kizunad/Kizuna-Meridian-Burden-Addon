package dev.kizuna.meridian.burden.fabric.client;

import dev.kizuna.bs3d.weights.client.WeightTiers;
import dev.kizuna.meridian.burden.fabric.BurdenReadout;
import dev.kizuna.meridian.burden.fabric.BurdenTier;
import dev.kizuna.meridian.burden.fabric.BurdenView;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * 客户端入口：收服务端发来的负重读数，留最新的一份给界面读。
 * 检视摘要里的负重行由 Human-UI 显示；背包页负重条的档位线登记给 Weights，由它交给背包界面。
 */
public final class BurdenClient implements ClientModInitializer {
    private static volatile BurdenView latest;
    /** 上一次换算档位线用的读数和结果；读数没换就不重算。只在客户端主线程读写。 */
    private static BurdenView linesFor;
    private static List<WeightTiers.Tier> lines = List.of();

    @Override
    public void onInitializeClient() {
        // 只留最新的一份；退出世界就清掉，不把上一局的读数带到下一局。
        ClientPlayNetworking.registerGlobalReceiver(BurdenView.TYPE, (view, context) -> latest = view);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> latest = null);
        // 档位归本附属定：背包页每帧来取，读数没到时给空表，负重条不亮。
        WeightTiers.register(BurdenClient::weightTiers);
    }

    /** 服务端最近发来的读数；进服后第一份还没到时为空。 */
    public static Optional<BurdenView> reading() {
        return Optional.ofNullable(latest);
    }

    private static List<WeightTiers.Tier> weightTiers() {
        BurdenView view = latest;
        if (view == null) {
            return List.of();
        }
        if (!view.equals(linesFor)) {
            linesFor = view;
            lines = weightTiers(view);
        }
        return lines;
    }

    /** 把四档换成负重条的三种颜色：轻是正常，中和重都是偏重（两条线都画），超载是超重。 */
    static List<WeightTiers.Tier> weightTiers(BurdenView view) {
        var tiers = new ArrayList<WeightTiers.Tier>();
        for (var line : BurdenReadout.tierLines(view)) {
            tiers.add(new WeightTiers.Tier(line.fromGrams(), level(line.tier())));
        }
        return List.copyOf(tiers);
    }

    private static WeightTiers.Level level(BurdenTier tier) {
        return switch (tier) {
            case LIGHT -> WeightTiers.Level.NORMAL;
            case MEDIUM, HEAVY -> WeightTiers.Level.HEAVY;
            case OVERLOADED -> WeightTiers.Level.OVERLOADED;
        };
    }
}
