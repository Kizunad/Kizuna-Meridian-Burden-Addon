# Kizuna 经脉负重

Minecraft 26.2 Fabric 附属：读取 BS3D Weights 的有效负重，让 Meridian Human 的行走与疾跑按负重多耗体力。
倍率为 `1 + 有效负重 kg / 参考负重 kg`，参考负重默认 70 kg，所以背着 70 kg 有效负重走路就是双倍做功。

配置、命令、接入方式与验证记录统一维护在 [Wiki](docs/wiki/Home.md)。

原创部分采用 [PolyForm Noncommercial 1.0.0](LICENSE)，第三方依赖见 [许可说明](THIRD_PARTY_NOTICES.md)。

## 构建与测试

不需要维护者用的 kz 脚本。装好 JDK 25，把 [Kizuna-Meridian-Mod-Framework](https://github.com/Kizunad/Kizuna-Meridian-Mod-Framework) 和本仓克隆到同一个目录，在本仓目录运行：

```sh
python3 ../Kizuna-Meridian-Mod-Framework/scripts/siblings.py
./gradlew test
```

`siblings.py` 克隆缺的兄弟仓，并编好编译时要读的别的仓 JAR。GameTest、客户端验收和提 PR 的约定见[参与开发](https://github.com/Kizunad/Kizuna-Meridian-Mod-Framework/blob/main/CONTRIBUTING.md)。
