# Doppel UI 渐隐分支 — AI 交接说明

本项目是 [akano12/Doppel](https://github.com/akano12/Doppel) 的个人自用 Fork，当前工作分支为 `ui/text-fade`。本分支只修改 UI 文字溢出展示和文档，不修改隐私 Hook、权限、数据库、服务或业务逻辑。

## 目录结构

- `app/src/main/java/eu/faircode/xlua/`：主要源码
  - `FadeText.kt`：Compose 文字渐隐统一封装
  - `FadeTextView.java`：原生 TextView 文字渐隐辅助类
  - `FadeAlertDialogBuilder.java`：原生 Material 对话框接入
  - `Activity*.kt`、`Fragment*.kt`、`GroupsSheet.kt`、`BulkSheet.kt`：界面
  - `XCore.java`、`XProvider.java`、`XDatabase.java`、`Data.java`：核心 Hook、服务与数据库，本次未修改
- `app/src/main/assets/`：Hook 定义和 Lua 脚本，本次未修改
- `README.md`：已翻译为中文
- `UI-FADE-NOTES.md`：本次 UI 修改范围和验证记录
- `docs/`：原项目文档与图片
- `dist/`：本机构建产物（不提交到 Git）
- `AGENTS.md`：本交接说明
- `LOCAL-ENV.md`：本机环境说明（不提交到 Git，若存在请先读取）

## 当前修改内容

### Compose 页面

- 所有 Compose 页面通过 `import eu.faircode.xlua.FadeText as Text` 使用统一文字组件。
- 超长文字不再使用 `TextOverflow.Ellipsis`、`TextOverflow.MiddleEllipsis` 或硬裁切，而是在最后可见行尾部做透明渐隐。
- 仅在 `TextLayoutResult.hasVisualOverflow` 为真时渐隐。
- 多行只渐隐最后一条可见行；渐隐宽度最多 24dp，且不超过该行文字宽度的一半。
- 支持 RTL；渐隐只作用于文字字形，不影响背景、胶囊、边框或图标。
- 保留原有 `maxLines`、`minLines`、样式、语义、复制能力及 `onTextLayout` 回调。
- 日志页的展开/收起按钮仍依赖原始 `onTextLayout` 回调，不能覆盖或丢弃。

### 原生控件

- `FadeTextView.install(View root)` 会递归查找原生 TextView，跳过 `EditText`。
- 为避免破坏按钮 ripple 或背景，只处理 `background == null && foreground == null` 的 TextView。
- 通过独立绘制层和 `DST_OUT` 渐变遮罩实现尾部渐隐，并动态适配布局变化。
- `FadeAlertDialogBuilder` 继承 `MaterialAlertDialogBuilder`，在对话框创建后安装渐隐辅助类。
- Snackbar 在 `Ui.message` 中调用 `FadeTextView.install`。

### 手工省略号

- `BulkSheet.kt` 的批量操作应用名列表不再用 `truncated = "…"`，改为六行渐隐预览。
- `ActivityBackup.kt` 的恢复结果不再手工截取前五个名称加省略号，保留完整名称并由原生弹窗滚动。
- 正常状态文案中的省略号、服务端存储限长和 Lua 引擎内部省略号未修改。

## 关键约束

- 不要修改业务功能、Hook、权限、隐私规则、数据库、网络请求、缓存或构建配置。
- 不要把渐隐实现改成字符串截断，否则会影响复制、搜索、无障碍和数据完整性。
- 不要对 `EditText` / `OutlinedTextField` 安装文字渐隐。
- 不要覆盖带有自身背景或前景的原生 TextView，避免破坏点击反馈和界面样式。
- 新增 Compose 文字组件时，优先使用 `FadeText`，不要直接回退到 Material3 `Text`。
- 如果新增原生动态列表项，需要再次调用 `FadeTextView.install`；它不会自动监听后续新加入的 View。

## 构建环境与本机命令

本机为 Android ARM64 proot 环境。Android SDK 位于 `/root/android-sdk-doppel`，使用官方 ARM64 AAPT2：

```bash
export ANDROID_HOME=/root/android-sdk-doppel
export ANDROID_SDK_ROOT=/root/android-sdk-doppel
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-arm64

bash ./gradlew :app:assembleDebug \
  -Pandroid.aapt2FromMavenOverride=/root/android-sdk-doppel/official-aapt2/aapt2 \
  --max-workers=2 --no-configuration-cache --console=plain
```

Debug APK 输出：

```text
app/build/outputs/apk/debug/Doppel-v2.4-204-debug.apk
```

已生成 APK 的本地副本：`dist/Doppel-2.4-ui.apk`。

### 测试结果

`:app:testDebugUnitTest` 曾运行 1347 项：1345 通过、1 跳过、1 失败。

失败项：`CommandsBlockedScriptTest.programsOfTheAppRun`。原因是当前 proot 环境下不存在目录加 `..` 的路径解析行为与测试预期不同，属于环境限制，不是本次 UI 修改引入的问题。不要把该项失败误判为 UI 改动回归。

## GitHub 信息

- 原项目：`akano12/Doppel`
- 个人 Fork：`SemperCrescit/Doppel`
- 个人分支：`ui/text-fade`
- 个人分支提交曾通过 GitHub REST API 创建，SHA 可能与本地 Git 提交不同，但文件树内容一致；修改前先确认远端分支最新内容。
- 已发布 Release：`2.4-ui-fade`
- Release 资源：`Doppel-2.4-ui.apk`

### 上传方式

当前网络环境下 HTTPS Git 推送可能连接中断，优先使用 GitHub REST API 的 Git Data API：

1. 读取 `git/ref/heads/ui/text-fade` 和对应 commit/tree。
2. 为修改文件创建 blob。
3. 使用 `base_tree` 创建新 tree。
4. 创建 commit。
5. PATCH 更新 `git/refs/heads/ui/text-fade`。

GitHub Token 不要写入源码、提交信息或回复中。本机 Token 位置见 `LOCAL-ENV.md`。

## 继续修改时的检查清单

- 保持只改 UI 展示层。
- 重新编译 Debug APK，并检查 `unzip`/APK 完整性和 v2 签名。
- 检查 APK 中包含 `FadeTextKt`、`FadeTextView`、`FadeAlertDialogBuilder`。
- 真机验证短文字不渐隐、长标题/包名/日志、多行最后一行很短、浅色/深色、大字体、窄屏、RTL、日志展开/收起、弹窗、Snackbar 和批量操作。
- 修改后更新 `UI-FADE-NOTES.md`；如果改了分支结构或发布方式，也更新本文件。
