# 🐙 章鱼刷抖音（DouyinAutoScroll）
安卓悬浮窗自动刷抖音工具。支持自定义上滑间隔、随机抖动防检测、实时计数。
## 功能
- 悬浮球可拖动，点击展开控制面板
- 上滑间隔 1~60 秒可调
- 随机抖动（±25%）模拟真人，降低被判定风险
- 实时显示已刷条数
- VIVO 自启动/后台保活快捷入口
## 三种编译成 APK 的方式（任选其一）
### 方式 A：手机端一键编译（最省事，无需电脑）
1. 手机安装 **AIDE** 或 **Sketchware Pro**（应用商店/官网可下）
2. 本工程是标准 Gradle 工程，更推荐用 **Termux + Android SDK** 或直接走方式 B
3. 更简单：用在线构建 **GitHub Actions**（见方式 C）
### 方式 B：电脑 Android Studio（最稳，推荐）
1. 电脑装 Android Studio（免费）
2. `File → Open` 选择本 `DouyinAutoScroll` 文件夹
3. 等待 Gradle 同步完成
4. 菜单 `Build → Build Bundle(s)/APK(s) → Build APK(s)`
5. 生成路径：`app/build/outputs/apk/debug/app-debug.apk`
6. 把这个 apk 传到手机安装即可（手机需允许「安装未知来源应用」）
### 方式 C：GitHub Actions 云端编译（有网就能出包）
1. 把本工程推到 GitHub 仓库
2. 新建 `.github/workflows/build.yml`（工程已附带）
3. 推送后自动编译，在 Actions 页面下载 `app-debug.apk`
## VIVO 手机安装与设置要点
1. 安装时若提示风险，选择「继续安装」
2. 设置 → 应用管理 → 章鱼刷抖音 → 权限 → 开启「悬浮窗」
3. 设置 → 无障碍 → 已下载的服务 → 开启「章鱼刷抖音」
4. i管家 → 应用管理 → 自启动管理 → 允许本应用自启动
5. 电池 → 后台高耗电 → 允许本应用后台运行
6. 打开抖音 → 点悬浮球 → 设间隔 → 开始
## 免责声明
本工具仅供个人学习与技术研究使用，请遵守抖音用户协议，勿用于刷量、营销等违规用途。