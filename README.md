# 秦·CarPlay 27（QinAerial v1.1）— 10.1 寸 1280×720 横屏专享版

专为 **2021 款比亚迪秦 PLUS DM-i 55KM 旗舰型（10.1 寸 1280×720 横屏 / DiLink 3.0 / Android 10）** 打造的 iOS 27 CarPlay Liquid Glass 风格车机桌面。

## v1.1 核心特性与审计修复
- **专注 1280×720 横屏体验**：移除竖屏兼容，锁定 `sensorLandscape`，左侧 CarPlay 竖排液态玻璃 Dock + 三页切换（小组件 / CarPlay 仪表盘 / 全部应用）+ 角落持久 Mini-Player + 可拖拽进度条音乐卡。
- **完整保留原厂底部空调栏**：不调用任何第三方空调控制接口，严密避让 DiLink 3.0 原厂系统栏。
- **Aerial TV 同款手机扫码配置台**：点左侧蓝色二维码图标，手机连车机热点扫码即可上传/替换任意 App 自定义图标、改名、置顶/隐藏及上传昼夜壁纸。
- **实车隐患修复**：已补齐主页 `BackHandler` 返回键拦截、新装/卸载应用自动刷新广播，以及 `BootWakeReceiver` 守护开关判断与 1.5 秒延迟避让倒车影像。
- **极致瘦身 Release 包（约 3–6MB）**：GitHub Actions 自动编译签名 `app-release.apk`，装车时用甲壳虫 ADB 助手连 `127.0.0.1:5555` 安装即可。
