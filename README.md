# 原子工作台（Atom Workbench）
一个基于 Kotlin + Android 原生 View 的工作台原型，适合手机端 GitHub 云编译。

## 当前功能
- 原生首页与工作台风格卡片
- 可见启动器应用列表、应用搜索和点击启动
- GitHub Actions 云端构建 APK

## 系统能力边界
此应用不是 vivo OriginOS 系统组件。普通第三方 APK 无法复制系统专属原子组件、跨应用内部状态同步或强制任意应用进入小窗。当前版本不使用 Root、无障碍或悬浮窗权限。

## 云编译
上传到 GitHub 仓库，进入 Actions，运行 `Build Atom Workbench APK`。成功后打开运行记录底部的 Artifacts，下载 `AtomWorkbench-debug`，解压并安装 APK。
