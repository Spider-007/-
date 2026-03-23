Hormuz Minesweeper (Android, Jetpack Compose)

说明
- 这是一个“水上”风格的扫雷移动应用骨架，参考网页版本的玩法设计（单击揭示、右键标记）。
- 在移动端中：轻触=揭示、长按=标记（旗帜/浮标）。
- 使用 Kotlin + Jetpack Compose 实现：核心逻辑、棋盘渲染、交互与基础主题。

主要功能
- 三个难度：简单/中等/困难。
- 首次点击后再布雷，且避开起始格及其邻居。
- 轻触揭示、长按标记；自动扩散揭示空白区域。
- 计雷数与简易计时器（每秒 tick）。
- 水面配色与波纹线条，营造“水上扫雷”风格。

项目结构
- `app/src/main/java/com/example/hormuzminesweeper/game/` 核心逻辑（BoardConfig、Cell、GameEngine）。
- `app/src/main/java/com/example/hormuzminesweeper/ui/` UI 组件（主题、棋盘渲染）。
- `app/src/main/java/com/example/hormuzminesweeper/MainActivity.kt` 应用入口与状态控制。

构建与运行
1) 使用 Android Studio (Giraffe/Koala 及以上) 打开 `android-hormuz-minesweeper/`。
2) 同步 Gradle，选择一台模拟器或真机（Android 7.0+/API 24+）。
3) 运行 `app` 模块。

操作说明（移动端）
- 轻触：揭示格子。
- 长按：标记/取消标记格子（浮标）。
- 顶部：切换难度与“新游戏”。

后续可拓展
- 更丰富的水面/海浪动画与音效。
- 六边形或不规则“水域”网格变化。
- 排行榜、无尽模式、每日挑战。
- 触觉反馈与可访问性优化（色盲友好配色）。

