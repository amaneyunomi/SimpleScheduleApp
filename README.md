# SimpleSchedule

一款基于 Kotlin 和 Jetpack Compose 开发的 Android 课程表应用，支持多课表与时间表管理、多种导入方式、课前提醒和桌面小部件。

> **独立维护声明**：本仓库是经原开发者同意，由我本人独立维护的全新分支，与原上游项目无关。相关功能调整、问题反馈与版本更新均仅针对本分支  
> **不要去上游项目提交与本项目有关的任何 Issuses / Pull request**

## 主要功能

- **界面与外观**
  - 提供 MD3E（Material 3 Expressive）与 Miuix 两套界面风格，可在设置中随时切换。
  - 支持 Material You 动态取色（Android 12+）、自定义主色调与课程颜色池。
  - 支持深色/浅色自动切换（默认跟随系统），也可手动固定为浅色或深色。
  - 支持悬浮底栏样式、背景模糊、预测式返回效果和页面切换动画设置。
- **课表管理**
  - 支持多课表、多作息时间表管理，以及自定义总周数和网格样式。
  - 支持单双周、多段不连续周次解析与非本周课程显示。
  - 支持长按拖拽调整课程位置，以及按日期调课和节假日调休换课。
- **导入与备份**
  - 按学校搜索导入教务课表与考试信息（内置 WebView 适配正方、强智，支持青果 `.xls` 导入）。
  - 支持 CSV 文件导入以及分享口令导入/导出。
  - 支持本地备份恢复与 WebDAV / SMB 云端备份恢复。
- **上课提醒与通知**
  - 支持定时课前提醒、提前时间调整与可选语音播报。
  - 支持标准通知、实时活动通知与小米超级岛通知（需 HyperOS 3.0 及以上），内置权限自检与后台保活说明。
- **桌面小部件**
  - 提供日视图、周视图、1x2 今日单卡、1x4 今日横条共 4 种尺寸，支持在应用内快捷添加。
  - 支持半透明/毛玻璃背景、背景全透明、自定义课程卡片半透明配色与自定义空视图图片（日视图、周视图）。
  - 1x2 与 1x4 小部件在当日无课时不显示课程卡片。

## 技术栈

- 语言：Kotlin
- UI 与小部件：Jetpack Compose、Material 3、Miuix、Jetpack Glance
- 存储与偏好：Room、DataStore Preferences
- 异步与后台：Kotlin Coroutines / Flow、WorkManager
- 其他：Jsoup（HTML 解析）、JXL（`.xls` 解析）、SMB（`smbj`）

## 编译与运行

1. 准备 Android Studio 及对应的 Android SDK（`minSdk = 24`，`compileSdk = 37`）。
2. 克隆本仓库：
   ```bash
   git clone https://github.com/amaneyunomi/SimpleScheduleApp.git
   ```
3. 使用 Android Studio 打开项目并等待 Gradle 同步完成。
4. 选择设备或模拟器（Android 7.0 及以上），点击 Run 构建运行。

## 许可证

本项目基于 Apache License 2.0 开源，详见 [LICENSE](LICENSE)。
