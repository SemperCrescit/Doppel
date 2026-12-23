<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/images/hero-dark.svg">
    <img src="docs/images/hero-light.svg" width="100%" alt="Doppel：应用询问，你的替身回答。一个应用请求 IMEI 时得不到任何值，就像设备没有调制解调器；另一个应用请求 Android ID 时得到的是伪造值，而不是真实值">
  </picture>
</p>

<p align="center">
  <a href="https://github.com/akano12/Doppel/releases"><img src="https://img.shields.io/github/v/release/akano12/Doppel?label=release" alt="最新版本"></a>
  <img src="https://img.shields.io/badge/Android-9%2B-3DDC84" alt="支持 Android 9 及以上">
  <img src="https://img.shields.io/badge/Xposed-LSPosed%20%7C%20Vector-6E6E73" alt="适用于 LSPosed 或 Vector 的 Xposed 模块">
  <a href="#许可协议"><img src="https://img.shields.io/badge/license-GPLv3-blue" alt="GPL 第 3 版许可"></a>
  <a href="https://xdaforums.com/t/module-6-0-lsposed-doppel-fake-data-for-apps-maintained-continuation-of-xprivacylua.4806280/"><img src="https://img.shields.io/badge/XDA-Thread-EA7100?logo=xdadevelopers&logoColor=white" alt="XDA 论坛主题"></a>
</p>

<p align="center">
  <a href="#功能">功能</a> ·
  <a href="#截图">截图</a> ·
  <a href="#安装">安装</a> ·
  <a href="#限制">限制</a> ·
  <a href="FAQ.md">常见问题</a> ·
  <a href="#构建">构建</a>
</p>

**撤销权限往往会导致应用崩溃。Doppel 让应用保留权限，却只向它提供伪造数据**，
这样应用可以继续正常工作，同时不会获知任何关于你的真实信息。

Doppel 是一个人的“替身”：它看起来像你，回答起来也像你，但它不是你。
当应用请求你的位置、联系人或设备 ID 时，由你的替身代为回答。

> [!NOTE]
> Doppel 延续了 Marcel Bokhorst（M66B）的 [XPrivacyLua](https://github.com/M66B/XPrivacyLua)。原项目已停止维护，
> Doppel 在相同许可协议 [GPL 第 3 版](#许可协议)下提供了全新界面、对当前 Android 版本的适配以及更多限制项。

工作原理
--------

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/how-it-works-dark.svg">
  <img src="docs/images/how-it-works-light.svg" width="100%" alt="应用向 Android 请求 IMEI，Doppel 在应用内部拦截该调用，应用拿不到 IMEI，就像设备没有调制解调器一样，然后继续运行">
</picture>

你的真实数据永远不会到达应用。每一个限制过某个应用的 Hook 都会显示在“活动”中，包括最近一次限制的时间；对大多数 Hook 还会显示真实值和伪造值。

应用看到的内容
--------------

<picture>
  <img src="docs/images/demo-light.gif" width="190" align="left" alt="在 Doppel 中从应用页面将 CPU Info 加入框架作用域，批准请求，限制所有分组，并打开其伪造值">
</picture>
<img src="docs/images/spacer.svg" width="300" height="12" align="right" alt="">

| 应用请求的内容                  | 未使用 Doppel 时   | 使用 Doppel 时             |
|--------------------------------|--------------------|----------------------------|
| Android ID                     | 真实值             | 固定不变的伪造值           |
| IMEI                           | 真实值             | 无                         |
| 序列号                         | 真实值             | 未知                       |
| 位置                           | 你所在的位置       | 你选择的地点               |
| 联系人、日历、通话记录         | 全部               | 隐藏                       |
| 其他应用                       | 全部               | 隐藏                       |
| 电池                           | 84%，正在充电      | 80%，不提供充电详情        |
| 剪贴板                         | 你复制的内容       | 空                         |
| `getprop`、`pm`、`cat`         | 真实值             | 拒绝执行                   |

在演示中，CPU Info 通过 Doppel 中的应用页面加入框架作用域：批准框架请求后，“限制全部”会启用所有分组，应用随后得到伪造值。

<br clear="left">

功能
----

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/features-dark.svg">
  <img src="docs/images/features-light.svg" width="100%" alt="限制任意应用：用户应用和系统应用均可按分组或单个 Hook 限制，新安装的应用也会自动生效。伪造值：为每个开发者提供固定不变的 Android ID，或按你的选择每次开机生成新的 ID；除非你设置，否则不提供 IMEI；位置和时区也可自行选择。活动：显示每个应用被哪些 Hook 限制，以及真实值和伪造值。自定义 Hook：编辑、导入和导出 Hook 定义，或使用 Lua 编写自己的 Hook。下载：随 Doppel 提供的额外定义，例如更多统计分析 SDK 和域名防火墙。设置：备份与恢复、主题、强调色和应用图标；支持多用户，免费且开源。">
</picture>

截图
----

<table>
  <tr><td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="140" alt="应用列表，最近安装和最近被限制的应用排在前面"><br><sub>应用列表</sub></td><td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="140" alt="单个应用页面"><br><sub>按应用限制</sub></td><td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="140" alt="伪造值"><br><sub>伪造值</sub></td><td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="140" alt="活动记录"><br><sub>限制活动</sub></td><td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="140" alt="Hook"><br><sub>Hook</sub></td></tr>
  <tr><td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="140" alt="下载"><br><sub>下载</sub></td><td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/7.png" width="140" alt="设置"><br><sub>设置</sub></td><td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/8.png" width="140" alt="通过点击应用列表中的分组徽章打开应用分组"><br><sub>应用分组</sub></td><td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/9.png" width="140" alt="应用日志，显示每个限制过该应用的 Hook 的真实值和伪造值"><br><sub>应用日志</sub></td><td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/10.png" width="140" alt="Hook 编辑器中的 Hook 脚本"><br><sub>Hook 编辑器</sub></td></tr>
</table>

安装
----

Doppel 需要 Android 9 或更高版本，以及已 Root 并安装了 LSPosed 或 Vector 的设备，且框架需支持
[现代 libxposed API](https://github.com/libxposed/api) 101 或更高版本：LSPosed 2.0.1 或 Vector 2.1 及以上。

1. 为设备获取 Root 权限，例如使用 [Magisk](https://topjohnwu.github.io/Magisk/install.html)
2. 安装并启用支持现代 libxposed API 的 LSPosed 或 Vector
3. 从 [Releases](https://github.com/akano12/Doppel/releases) 安装 Doppel，并在框架中启用它，
   将“系统框架”加入其作用域
4. 重启设备
5. 在 Doppel 中点击一个应用，打开“在框架作用域中”，批准框架的请求，然后限制全部或部分分组

> [!IMPORTANT]
> 作用域需要包含“系统框架”（Doppel 服务运行在其中），以及每个你想限制的应用。
> 只添加需要限制的应用：框架会被加载到作用域中的每一个应用里。
>
> 当你为某个应用打开“在框架作用域中”时，Doppel 会发送作用域请求，框架会以通知形式显示：点击“批准”。
> 如果通知已从屏幕上消失，请在通知栏中批准。在此之前，限制不会应用到该应用。

> [!CAUTION]
> 如果你在作用域请求中点击“永不询问”，框架将拒绝 Doppel 之后针对任何应用的所有请求（“无法更改作用域”）。
>
> * **LSPosed：** 在管理器的“模块”中长按 Doppel，然后点击“重置作用域请求设置”。
> * **Vector 2.2：** 没有重置选项。在管理器的“模块”中打开 Doppel，勾选要限制的应用并点击“应用”。
>
> 在 Android 9 上，Vector 2.2 无法连接到 Doppel，因此不会显示“在框架作用域中”：还需要在管理器中添加应用。

### 工作资料与其他用户

Doppel 支持工作资料和其他用户：每个用户或资料都有独立的受限制应用、伪造值和设置，应用之间无法读取彼此的数据。对于工作资料或其他用户：

1. 在该用户或资料中同样安装 Doppel，例如通过资料内的应用商店安装，或执行
   `adb shell pm install-existing --user <id> sk.akano12.doppel`
2. 在框架中为该用户启用 Doppel，并将其应用加入作用域；主用户的“系统框架”已经足够
3. 在该资料或用户中打开 Doppel（工作资料会显示公文包图标），然后限制其中的应用

启用“使用追踪”后，受限制应用不会获知设备上的其他用户和资料。

> [!WARNING]
> 请先卸载 XPrivacyLua：两者使用相同的服务和数据。
> 使用不同密钥签名的版本无法覆盖安装官方版本；请先卸载官方版本。

限制
----

限制会隐藏数据（返回空列表）或伪造数据（返回空值或伪造值）。
如果应用受到“运行命令”限制，或受到某个其值可能被命令读取的分组限制，它就不能运行系统程序或
Shell，例如 getprop、pm、cat 或 sh：每条命令都会像应用无权运行的程序一样失败（`IOException`，error=13，
Permission denied），并且 `File.canExecute`、`Os.access` 和 `Files.isExecutable` 也会返回否，从而无法绕过伪造值读取真实值。应用自身原生库目录中的程序仍然可以运行：它们属于应用的原生代码，
Doppel 本身并不覆盖这部分。
详细定义见 [hooks.json](app/src/main/assets/hooks.json)。

<details>
<summary><b>你是谁</b> · 5 个分组</summary>

* **读取账户名称**：返回伪造名称，联系人和日历中也会使用该名称
* **读取生物识别传感器**：不提供指纹传感器、人脸或虹膜解锁，生物识别提示中也不提供
* **读取标识符**：除非你手动设置，否则序列号返回未知；Android ID（为每个开发者生成一个固定值，与 Android 原生行为一致，
  也可按你的选择每次开机生成新值）、DRM ID（每个应用一个固定值，类似 Widevine）、
  广告 ID 和应用集 ID、MAC 地址、由 UUID 生成的文件系统 ID；
  /sys 中芯片、SD 卡和存储器的永久 ID 不存在，设备厂商服务（Samsung、Lenovo、Asus、OPPO、OnePlus、realme、Honor、Huawei、Coolpad、Nubia、
  Freeme 和 360，以及任何使用其接口的服务）提供的广告 ID（OAID）也不存在，它们和 SDK 保存在设置中的 ID
  （Huawei、Honor、Xiaomi、OnePlus、Amazon Fire OS、Baidu）以及系统属性中的 SIM 序列号同样不存在，
  Play 商店的安装来源（应用安装所来自的广告点击）也不存在；
  Google 服务的 GSF ID 会对除 Play 服务和服务框架自身之外的所有应用隐藏，
  包括 Play 商店和其他 Google 应用，它们会像从未登录过 Google 服务的设备一样拿不到该 ID，
  并可能失去依赖它的功能；
  Play 服务的应用集 ID 服务无法绑定，因此其库会像没有 Play 服务时那样，由应用自身生成一个 ID
* **读取电话数据**：除非你手动设置，否则不提供 IMEI 或 MEID（设置后，每个 SIM 卡槽都有同型号的独立值），
  不提供 ESN，返回伪造电话号码等数据，SIM 的电话账户和通话记录中的号码也会替换；不提供 SIM
  序列号（ICCID）或用户标识（IMSI），这与 Android 11 及以上版本向无特权应用提供的结果一致（SIM 序列号和 IMSI 从 Android 10 起如此）；在 Android 12 及以前，SIM 的电话账户以序列号命名，此时不列出任何 SIM，
  既不作为订阅也不作为电话账户列出，就像关闭了应用电话状态权限一样，不提供服务状态，移动网络类型也返回未知，
  但电话进程、设置和系统界面除外；SIM 的 ID、卡槽和状态仍然保留，电话提供程序中的对应记录也会保留，只是去掉
  序列号、卡 ID 和 IMSI
* **使用追踪**：伪造设备型号和版本（返回 Android 对未设置值使用的 unknown，并根据它们生成 Android 指纹，不提供分区指纹），不提供安全补丁级别，应用密钥中的相关信息也会隐藏，且不提供密钥证明；运营商信息也伪造（测试网络，或在“伪造值”的“移动运营商”中按国家选择运营商，效果就像该 SIM 卡位于运营商所属国家，应用配置中也会同步），设备名称、WebView User-Agent、内核信息（同版本最新 AOSP 内核的版本和构建号）、其他应用的安装时间、
  启动 ID，以及能揭示设备初始化时间的目录时间和 inode 都不提供；/sys 中的硬件文件、
  分区属性文件、GPU 驱动和厂商 HAL 清单、SELinux 上下文以及显示
  配置都不存在；处理器的频率、缓存和空闲状态也不提供（显示为同一集群中的 8 个相同处理器，/proc/cpuinfo 及其 uevent 和 modalias 文件也保持一致，每个处理器使用相同的通用 ARM 核心，只保留其指令集），设备厂商字体不会列出，
  字体配置中也不会出现；编解码器名称、不包含芯片厂商信息的 GPU 和 OpenGL 扩展，以及不包含硬件版本的相机信息都会处理；应用内存映射中隐藏厂商库，挂载表和文件存储中隐藏存储控制器信息；其他用户和工作资料、用户安装的证书（包括应用信任管理器接受的签发者）、温度、振动器、音频缓冲区、屏幕圆角和形状都按普通设备处理（框架资源中的屏幕信息除外，见“限制与边界”）；用户禁用的系统证书仍会被列出，设备始终没有屏幕锁，因此也没有已录入的指纹或人脸，
  需要屏幕锁的应用会拒绝工作或拒绝创建需要它的密钥（之前创建的密钥继续有效，除非同时限制“读取生物识别传感器”，那会使指纹或人脸密钥失效）；设备始终处于未锁定状态，就像没有设置锁屏的设备一样，因此应用可以在锁屏上显示内容，而在允许的应用提示中仍可能看到锁屏状态

</details>

<details>
<summary><b>你在哪里</b> · 5 个分组</summary>

* **识别活动状态**：返回伪造的 unknown 活动状态，在应用读取时即时生成；不提供 Play 服务的活动转换或睡眠事件，即使应用做了混淆处理也一样；Play 服务通过其客户端和旧版 `ActivityRecognitionApi` 发出的请求会被接受但不注册，因此用户移动或醒来时不会收到任何事件；对于没有权限的应用，其返回结果与不使用 Doppel 时相同（Android 10 及以上使用 Android 的权限，之前使用 Play 服务的权限），请求间隔小于 0 或设备没有 Play 服务时也保持一致。限制之前创建、且应用未重新发起的注册结果不会送达任何接收者，但有序广播的已注册接收者除外；从 Android 14 起，Android 等待的广播接收者也会像服务一样收到伪造的 unknown 活动状态。HMS 请求仍会送达，但结果会被伪造；Awareness 返回伪造的 unknown 活动状态，其活动围栏只对该状态为真：对其他活动以及状态变化的围栏都为假，应用回调和查询结果也会与快照保持一致
* **获取位置**：返回伪造位置，不提供地理围栏事件（不调用其接收者，但有序广播的已注册接收者除外；从 Android 14 起，Android 等待的接收者也会像服务一样收到没有转换或围栏的事件），不提供 NMEA 消息或原始 GNSS 测量值，不提供 Wi-Fi 接入点位置（RTT），也不提供照片和视频中的位置信息，应用自身 APK 内置的照片和视频除外。
  对于需要保留照片位置的相机、图库和照片编辑应用，请不要限制此项：这类应用保存的内容（例如编辑副本）会在不携带位置信息的情况下保存
* **获取传感器**：隐藏传感器，包括作为设备特性列出的传感器以及动态传感器（例如耳机的头部追踪器）；距离传感器无法关闭屏幕
* **读取语言**：返回伪造语言，可在“伪造值”的“语言”中设置，默认为 en-US；系统属性、设置和应用配置中也会同步；不提供销售地区信息（Samsung、Xiaomi）；键盘语言也只保留伪造语言对应的选项，设置中同样如此；语言变化时不发送广播。应用若已设置自己的语言，则保留该语言，否则以伪造语言显示文本
* **读取时区**：返回伪造时区，可在“伪造值”的“时区”中设置，默认为 UTC；SQLite、Flutter 和 JNI 库等原生代码的本地时间也会同步

</details>

<details>
<summary><b>你的数据</b> · 9 个分组</summary>

* **获取日历**：隐藏
* **获取通话记录**：隐藏，包括呼入和呼出次数
* **获取联系人**：隐藏联系人，可选择保留收藏或非收藏联系人，以及已屏蔽号码
* **获取短信**：隐藏 SMS、MMS、SIM 卡消息和语音信箱
* **读取剪贴板**：返回空内容，应用自己复制的内容除外
* **学习输入内容**：请求键盘不要学习输入内容，类似无痕模式；键盘可能忽略该请求
* **读取通知**：隐藏其他应用的通知和媒体会话
* **检测屏幕共享**：不提供截图回调（Android 14+），屏幕录制期间始终返回未录制（Android 15+）；除设备自身屏幕外不提供其他显示设备，例如投屏或镜像到的电视、显示器或无线显示器，应用自身创建或正在其上显示的屏幕除外
* **读取同步数据**：隐藏同步数据

</details>

<details>
<summary><b>你的设备与应用</b> · 8 个分组</summary>

* **获取应用列表**：隐藏其他应用，但“可见应用”中的除外（在“伪造值”中通过列表或包名设置，末尾的 `*` 表示前缀匹配），其组件、微件、账户、安装会话、包变化、键盘和无障碍服务也会隐藏，系统权限文件以及系统应用和 overlay 目录中的信息同样处理；隐藏应用当前使用的键盘会变为 Android 在没有该应用时会选择的键盘，其拼写检查器则变为系统第一个可用项；若没有可用键盘，系统键盘会像 Android 此时通常会做的那样被启用，否则不提供键盘；隐藏应用无法访问，其 ContentProvider 无法被观察，也不会被列为 PendingIntent 的创建者、默认浏览器、自动填充服务（此时应用中的自动填充会像未设置时一样关闭）或共享库的使用者；其他应用（包括系统应用）的安装、更新、卸载、重启和挂起不会向应用发送广播；使用情况访问权限会显示为未授予，因此使用统计、事件、事件计数和配置均为空，其他应用的待机分组和存储以及用户存储会被拒绝，数据使用量只包含应用自身流量，设备汇总、其他应用和系统数据会被拒绝，效果与没有该权限的应用相同；但拥有使用情况访问权限的应用也不会得到自己的事件；系统应用的无障碍服务同样隐藏，PackageManager 的服务查询中也看不到，Android 自带的无障碍快捷方式（例如颜色反转）在设置中也会隐藏；如果只有隐藏服务开启了无障碍或触摸探索，则显示为关闭
* **读取电池信息**：电量按 10% 阶梯显示，最低为 15%；不提供充电详情，但会返回典型充电器而非真实充电器的充满时间；省电模式显示为关闭
* **读取调试状态**：开发者选项（包括“保持唤醒”和日志缓冲区大小）以及 USB 或无线调试均显示为关闭；系统显示为使用发布密钥签名、不可调试的用户版本，构建指纹中也会同步；su、Magisk 和 Xposed 相关文件以及分区属性文件均不存在
* **读取设备特性**：只返回“显示的设备特性”中的项目（在“伪造值”中设置），以及 Android 在所有设备上都会添加的特性（RAM 等级和应用枚举）和那些应用无论如何都能正常使用的特性：支持多点触控的触摸屏、Wi-Fi、电话功能（包括无线电、数据、SIM、通话和短信，但不包括 eSIM 或 IMS）以及 WebView；没有对应特性时，Wi-Fi Direct、Aware、RTT 或 MIDI 管理器、Android 14 起的消费级红外管理器、蓝牙适配器或 NFC 适配器也会像设备不具备这些功能时一样不存在；WifiManager 不报告 Wi-Fi Direct 或 RTT，旧版本的红外管理器没有发射器也不会发送任何内容，其广播不会到达任何接收者；不提供外接键盘和游戏手柄，配置中（按键和导航，像没有这些设备的手机一样）以及设备是否具有按键信息中也不会出现；系统的特性和权限文件不存在，但所有 Android 都有的 /system/etc 文件（例如 platform.xml 和 Android 库文件）及其目录除外，其他分区中包含“显示的设备特性”对应文件（例如 android.hardware.wifi.xml）的权限目录也会保留。相机、麦克风、传感器和生物识别传感器的特性分别由“使用相机”“录制音频”“获取传感器”和“读取生物识别传感器”控制
* **读取设备设置**：返回新设备的默认值，例如动画缩放和屏幕超时时间；铃声、通知音和闹钟音均不提供，类似选择了“无”，Android 播放这些声音的副本中也不会出现
* **读取内存和存储**：总量显示为低于设备标称容量的固定比例，设备大小和广告内存按 Android 从这些值推导的方式计算，不包含引导加载程序占用的内存；可用空间向下取整且不超过总量，可用内存按整页向下取整，低内存阈值采用 Android 为没有厂商设置的设备提供的值，应用可用内存也向下取整到统一步长
* **读取网络数据**：隐藏蜂窝基站、Wi-Fi 网络、蓝牙设备（广播中也会隐藏）和本地网络发现；Android 11 及以前返回伪造 Wi-Fi 名称，Android 12 起不返回名称
* **读取 VPN 状态**：显示为没有 VPN，也不提供路由、搜索域和始终开启 VPN 的设置；网络能力、网络信息或链路属性的 Parcel 中也会按同样方式处理；VPN 应用无法启动隧道，就像用户未允许一样，因此当始终开启 VPN 被限制时，流量会绕过 VPN 发出，开启锁定模式时设备则显示为离线；系统平台（IKEv2）VPN 如果已设为始终开启或在限制前启动，仍会继续运行

</details>

<details>
<summary><b>录制</b> · 3 个分组</summary>

* **录制音频**、**录制视频**：阻止录制，也包括语音识别；已启动的 AudioRecord 会返回静音，就像麦克风被其他应用占用；音频设备只保留没有麦克风的内置设备，通话中也是如此；“录制音频”还会隐藏麦克风特性、已连接耳机，以及为应用录制声音的其他应用屏幕、语音识别器和录音器，选择器和 PendingIntent 中同样如此，效果类似设备没有这些功能；MediaRecorder 的录制会像没有收到任何数据一样结束：`stop()` 抛出 `stop failed.`（WebM、MPEG-2 TS 和 RTP 除外），未捕获该异常的应用会崩溃；“录制视频”还会阻止屏幕捕获：应用会得到用户拒绝的响应，因此既无法捕获屏幕，也无法捕获其他应用播放的声音
* **使用相机**：不提供相机，设备特性中也不包含相机，同时不提供手电筒；以相机为来源的 MediaRecorder 在 `start()` 时抛出 `start failed.`，与没有相机的设备一致

</details>

<details>
<summary><b>操作与统计分析</b> · 3 个分组</summary>

* **运行命令**：命令执行失败，例如 `su`、`id` 或 `getprop`，但应用自身原生库目录中的程序除外。“读取生物识别传感器”“获取传感器”“读取标识符”“使用追踪”“读取语言”“读取时区”、
  “获取应用列表”“读取调试状态”“读取设备特性”“读取内存和存储”“读取网络
  数据”“读取电话数据”和“读取 VPN 状态”也会以同样方式拒绝命令，因为命令可能读取这些数据；其中只有“获取应用列表”“读取电话数据”和“使用追踪”还会像“运行命令”一样，拒绝应用通过反射调用 ProcessBuilder 和 Os 启动的程序
* **发送消息**：阻止发送 SMS、MMS 和数据消息
* **使用统计分析**：Adjust、AppsFlyer、Facebook app events、Firebase Analytics（不提供同意状态，因此没有应用实例 ID）、Crashlytics 和 Performance Monitoring、Google Analytics v4、Mixpanel、Segment、Amplitude、Branch、
  Microsoft Clarity、Sentry、Singular、Umeng；Unity Ads 不提供个性化广告同意状态，AppLovin 和 LevelPlay（ironSource）不提供同意状态并附带“请勿出售”标记，Amazon Publisher Services 不提供同意状态和位置；OneSignal 需要同意但拿不到同意，因此不会发送任何数据，应用也无法通过它接收推送消息；Bugsnag 不启用发布阶段，因此不会发送错误或会话；应用中的同意工具保存的 IAB TCF 和 GPP 同意字符串会被移除，只要工具保存过其中任意内容，就会按 GDPR 处理，因此读取这些字符串的广告 SDK 会认为没有同意，Amazon 也不会读取广告 ID 或保存任何内容；读取这些字符串的同意工具可能会重新询问用户

</details>

### 限制与边界

<details>
<summary>Doppel 无法做到的事情</summary>

* Xposed 无法 Hook 原生代码：通过 OpenSL ES 或 AAudio 录制的音频（例如 WhatsApp 使用的路径）、原生代码打开的相机（NDK 相机 API）以及原生读取的文件都无法限制。原生代码还能看到真实的系统属性、语言、编解码器、GPU、处理器、字体和
  传感器，并且可以自行启动进程（例如 `getprop`），这些进程不会被拒绝，也能看到真实值。应用
  直接读取照片字节时仍然能获得位置信息。“读取时区”通过变量 `TZ` 向原生代码提供伪造时区，Java 看不到该变量；原生代码仍可读取 `TZ`（未使用 Doppel 的设备没有该变量），也可以从系统属性读取真实时区；当应用没有自行提供环境时，其启动的程序同样会得到 `TZ`。
* 应用在独立进程中运行的服务，以及其 app zygote 预加载（Android 10 及以上）不会安装 Hook，因为
  框架不会在这些进程中加载模块：它们能看到真实的 `Build` 值（例如型号和指纹），并可以
  将其传给应用。应用自己的 `AppComponentFactory`（Android 9 及以上）会在 Hook 安装之前运行，
  同样能读取真实的 `Build` 值。
* 应用在受到“使用追踪”限制之前通过密钥证明创建的密钥会保留原证书，而证书中的安全补丁由设备按真实值签名。从 Android 12 起，应用密钥在 Keystore 返回的授权信息中仍会保留真实补丁级别，只有绕过隐藏 API 规则的应用才能读取这些信息。
* 屏幕的刘海或挖孔会保留：布局用于避开挖孔的窗口 insets 和状态栏会保留其深度，而 Android 没有无挖孔设备的对应 insets，因此挖孔本身、位置和大小也会保留。应用可以按名称查找的框架屏幕资源中，仍然包含真实的圆角半径和屏幕形状。
* WebView 页面运行在 Chromium 原生代码中。在集成了 androidx.webkit 的应用中，“使用追踪”会在每个页面开始时注入脚本，移除提及 GPU 及其厂商的 WebGL 扩展，或移除只能通过厂商 GL 扩展发现的扩展；“使用追踪”也会从 glGetString 中移除这些信息，并让着色器显示为按 GPU 驱动翻译后的结果；脚本不提供 WebGPU 适配器（类似不支持 WebGPU 的 GPU），且不会向浏览器请求适配器，同时让 navigator.hardwareConcurrency 返回 8 个处理器。Worker、页面自行创建但没有加载的 frame，以及未使用 androidx.webkit 的应用仍能看到真实 GPU 和处理器数量，其余 WebGL 信息（例如限制和其他扩展）也保持真实。脚本函数对 toString 显示浏览器自身文本，但在上述 frame 中除外；脚本运行期间捕获的调用栈（包括页面代码调用它们时产生的栈）会包含脚本帧。未使用 androidx.webkit 的应用在默认 User-Agent 不含构建号时（例如 Android 17 的精简 UA），客户端提示（navigator.userAgentData）中仍会保留真实型号。页面的日期和 `Intl` 使用真实时区，而不是“读取时区”设置的时区。
* “使用统计分析”和其他部分 Hook 会 Hook 应用内部的库，只有在应用没有
  [混淆](https://developer.android.com/studio/build/shrink-code.html)名称时才能生效。混淆了
  AndroidX ExifInterface 的应用会像直接读取照片字节一样获得位置信息；混淆了 Play 服务的应用会得到真实的 Awareness 快照和围栏活动状态，其地理围栏也会按真实区域监听；但它仍然不会收到活动结果或地理围栏事件。所有应用的服务会在对应时刻收到 Intent，其中包含伪造的 unknown 活动状态、无转换事件以及无围栏事件。
  Firebase、Segment、Amazon、Facebook、AppLovin 和 OneSignal SDK 会保存“使用统计分析”设置的退出和同意状态，因此即使移除限制，数据收集仍会保持关闭，直到应用重新开启或清除其数据；Crashlytics 保存在设备上的崩溃也不会自动发送；AppsFlyer 会记录自己已被停止。Firebase Analytics 自身的收集通过 meta-data 关闭，该状态不会被保存，但其同意状态会保持为拒绝。
  Branch 和旧版 Amplitude SDK 会保存退出标记，替代应用在受限期间设置的加入标记。
* “获取应用列表”会保留应用自身、与其共享用户 ID 的应用，以及对单个应用查询和组件列表（例如 Intent 对应的 Activity）可见的系统应用，因为运行在应用中的 Android 代码（例如 WebView）需要这些信息；这些应用的用户 ID 也会保留，因此应用可以通过尝试用户 ID 列出系统应用。完整应用列表（例如启动器、任务、微件、全局搜索和同步适配器）以及会指定应用名称的设置项，会排除系统应用，但默认短信和电话应用以及自动填充服务除外；而 Intent 对应的 Activity（例如主屏幕 Intent 的启动器）仍会列出系统应用。系统应用目录不会列出名称，但其中的子目录（例如 `/system/priv-app/SettingsProvider`）会保留，因为这些查询会返回路径。
  其他应用调用该应用时（例如绑定到其服务），该调用方同样保持隐藏：应用无法查询调用者身份，调用方的权限也会显示为拒绝。Android 在应用内部对该调用方进行的检查会得到真实结果：包括应用自身的 ContentProvider 和语音识别器对该调用方权限的检查（均在 Android 11 之前，语音识别器还会检查录音应用操作）、应用媒体浏览器服务对该调用方包的检查，以及应用 Slice 为请求显示权限而对该调用方名称的检查（Android 9 及以上）。应用自身代码可以在这些检查过程中运行，或针对任意用户 ID 触发这些检查，因此仍可能获知其他应用拥有哪些包和权限。部分调用仍会暴露调用方名称：
  `ContentProvider.getCallingPackage`、`getCallingPackageUnchecked` 和 `getCallingAttributionSource`，以及会由 `AppOpsManager.checkPackage` 确认的结果；`Activity.getCallingPackage`、`getCallingActivity` 和 `getReferrer`；对于共享身份的应用，还包括 `Activity.getLaunchedFromPackage`、`BroadcastReceiver.getSentFromPackage`（Android 14 及以上）和 `ComponentCaller.getPackage`（Android 15 及以上）；对于媒体浏览器服务和媒体会话客户端，则包括 `onGetRoot`、`getCurrentBrowserInfo` 和 `MediaSession.getCurrentControllerInfo`。
* 当只有隐藏的无障碍服务处于开启状态时，“获取应用列表”会告诉应用无障碍已关闭，但 Android 在应用中的原生 View 仍会向这些服务发送事件；应用自身调用
  `AccessibilityManager.sendAccessibilityEvent` 和 `interrupt` 时也一样，不会像没有这些服务的设备那样因“无障碍已关闭”而停止。应用还可以通过其他方式判断无障碍处于开启状态：其 View 的 `AccessibilityDelegate` 和 `onInitializeAccessibilityEvent` 仍会为事件执行；隐藏的屏幕阅读器在触摸探索时仍会把触摸转换为悬停事件；其无障碍状态监听器仍会收到开启和关闭通知；监听 `accessibility_enabled` 和 `touch_exploration_enabled` 设置的观察者仍会收到变化。隐藏服务启动时及启动后最多一秒内，应用会看到无障碍处于开启状态。应用内的库（例如 androidx、Compose 和 WebView）也会看到无障碍关闭，因此隐藏的屏幕阅读器或密码管理器可能无法与其绘制的内容配合。这包括系统应用的服务，例如预装的 TalkBack：如果你使用屏幕阅读器，请不要为相关应用启用“获取应用列表”。这也包括 Android 在兼容模式下报告为自动填充的服务，因此密码管理器在该模式下可能无法填充浏览器。系统应用的包信息服务（`GET_SERVICES`）仍会列出其无障碍服务。
* 如果没有在“伪造值”中设置 IMEI 或 MEID，“读取电话数据”不会提供型号分配码（TAC）和厂商代码，类似没有报告 IMEI 的调制解调器；但电话类型、调制解调器数量和 SIM 状态（应用无需权限即可读取）仍保持手机的真实值；正常工作的调制解调器手机不会同时给出这些矛盾信息。设置 IMEI 后即可获得同型号的型号分配码。
* 使用应用自身 Socket 发现本地设备（例如 mDNS 或 SSDP）无法阻止。
* “读取网络数据”还会在连接信息中的 Wi-Fi 信息、网络能力和链路属性被写入 Parcel 或进行比较时隐藏设备地址；从 Android 12 起，该 Wi-Fi 信息中完全没有网络名称、接入点和网络 ID，效果与没有位置权限的应用相同。在 Android 9 到 11 上，拥有位置权限的应用其 Wi-Fi 信息 Parcel 仍包含真实网络名称、接入点和网络 ID；所有版本中，写入 Parcel 的网络能力仍包含地址和网络，VPN over Wi-Fi 时“读取 VPN 状态”返回的 Wi-Fi 信息 Parcel 也一样；该信息在 Android 12 及以上的 getter 和文本中没有网络名称、接入点和网络 ID，与其他信息一致。在 Android 9 设备上，如果链路属性写入的字段与 Android 自身不同，链路 Parcel 仍会保留真实值。Android 自身进程（例如电话或蓝牙进程）会保留真实的链路属性，并继续向外发送。
* 其他应用的路径会保留，例如 `/data/app/~~…==/com.example-…==/base.apk`：Android 会在应用内部从这些文件读取图标和标签。它们每次安装都会不同，因此可限制“获取应用列表”来完全隐藏其他应用。
* 启动时间不会被伪造：应用可以通过当前时间减去开机时长推算出来，并在设备重启前用它关联彼此。针对这些时钟的 Hook 无法影响 Android 12 及以上的已编译应用代码。
* 应用通过 `IBinder.transact` 和自行构造的 Parcel 调用 Android 服务时，可以绕过 Hook，因为 Hook 只能看到 Android 的方法，例如“获取应用列表”的查询。
* 受限制应用仍可通过在 Hook 安装前运行的代码或自己的 Binder 事务检测 Doppel，但无法改变任何内容，详见 [常见问题](FAQ.md#user-content-faq21)。
* 拥有 Root 权限的应用可以绕过任何限制。

</details>

帮助
----

* 有问题：查看 [常见问题](FAQ.md)，或在 [XDA 主题](https://xdaforums.com/t/module-6-0-lsposed-doppel-fake-data-for-apps-maintained-continuation-of-xprivacylua.4806280/)中提问
* Doppel 出现问题：提交 [Issue](https://github.com/akano12/Doppel/issues)
* LSPosed 或其他框架出现问题：请到对应框架的支持渠道咨询

不支持 Doppel 与 Island 及类似应用搭配使用。

贡献
----

欢迎提交文档相关的 Pull Request。
代码贡献请先提交 [Issue](https://github.com/akano12/Doppel/issues)。
需要分享的定义请提交到 Downloads，详见[这里](docs/DEFINE.md#sharing)。
参与贡献即表示你同意下方的许可协议。

构建
----

<details>
<summary>从源码构建</summary>

可以使用 [Android Studio](https://developer.android.com/studio)，或在命令行中使用 JDK 17 或更高版本以及 Android SDK（平台 37.1）；界面使用 Kotlin 和 Jetpack Compose，Gradle 会自动下载所需依赖，无需额外安装：

```
./gradlew assembleDebug        # Debug 构建
./gradlew assembleRelease      # Release 构建；存在 keystore.properties 时进行签名
./gradlew testDebugUnitTest    # 在 JVM 上测试 Hook 定义、脚本、服务和备份；
                               # WebView 页面脚本需要 node
./gradlew assembleDebugAndroidTest  # 设备测试：数据库升级、服务写入和伪造文件；
                               # 分配和恢复需要 Doppel 处于活动状态，否则会跳过
adb install -r -t app/build/outputs/apk/androidTest/debug/*.apk    # 先安装 Debug 构建，然后执行：
adb shell am instrument -w sk.akano12.doppel.test/androidx.test.runner.AndroidJUnitRunner
scripts/check-service.sh       # 在已 Root 且安装 Doppel 的设备或模拟器上：检查服务会响应哪些调用
```

代码结构如下（包名 `eu.faircode.xlua`，沿用自 XPrivacyLua）：

* 入口：现代 API 使用 `XLuaModule`（*META-INF/xposed/java_init.list*），它通过 `ModernBackend`
  转交给 `XCore`。
* 服务运行在 system server 中：`XCore.hookSettings` Hook 设置提供程序的 `call` 和 `query`，
  由 `XProvider` 应答；数据库（`XDatabase`）位于 */data/system_de/0/xlua*，任何应用都无法看到，
  不同于放在 */data/system* 下的目录。`XProvider.answers` 决定谁可以获取答案：system server、Doppel 自身，以及受限制应用获取自身数据；其他应用得到的是未安装 Doppel 的设备答案。`scripts/check-service.sh` 可在设备上验证这一点。
* 对于作用域中的每个应用，`XCore` 会向服务（`Data`）请求分配给该应用的 Hook，并在应用自身代码运行之前安装它们，但 `AppComponentFactory` 除外。Hook 是 [hooks.json](app/src/main/assets/hooks.json) 中的定义和 *app/src/main/assets* 中的 Lua
  脚本，由 *org.luaj* 中的 LuaJ 副本配合 `XHook` 和 `XParam` 执行，详见
  [DEFINE.md](docs/DEFINE.md)。服务每次开机时会在后台编译一次内置脚本，并将字节码发送给应用，加载速度远快于每次编译文本；用户脚本则以文本形式发送。Downloads 中的定义（*repo*）会打包为 *assets/repo*。
* 界面（`Activity*`、`Fragment*`）使用 Kotlin 和 Jetpack Compose 绘制，采用 `DoppelTheme` 中的配色、字体和文字样式；该主题也包含共享组件（应用图标、搜索框、加载中的旋转指示器和空内容提示文字），界面同样通过 `Data` 使用服务；Hook 引擎、服务和数据库仍使用 Java。
* 单元测试通过 Lua 对 Android 对象的替身实现（`Scripts`）运行脚本，并检查每个定义是否符合 SDK（`HookDefinitionsTest`）；新增或修改 Hook 时需要在此添加测试。

不要运行 `./gradlew connectedDebugAndroidTest`：它会在测试后卸载 Doppel，从而删除限制、设置和 LSPosed 作用域。

*keystore.properties*（storeFile、storePassword、keyAlias、keyPassword）应放在此文件同级目录。

</details>

致谢
----

<details>
<summary>Doppel 使用的组件</summary>

* [LuaJ](https://sourceforge.net/projects/luaj/)。Copyright 2007-2013 LuaJ. All rights reserved. 参见 [许可证](https://luaj.sourceforge.net/license.txt)。
* [AndroidX](https://developer.android.com/jetpack/androidx)。Copyright (C) 2011 The Android Open Source Project. 参见 [许可证](https://android.googlesource.com/platform/frameworks/support/+/androidx-main/LICENSE.txt)。
* [Material Components for Android](https://github.com/material-components/material-components-android)。Copyright Google LLC. 参见 [许可证](https://www.apache.org/licenses/LICENSE-2.0)（Apache License 2.0）。
* [Kotlin](https://github.com/JetBrains/kotlin)、[协程](https://github.com/Kotlin/kotlinx.coroutines)和[序列化](https://github.com/Kotlin/kotlinx.serialization)。Copyright JetBrains s.r.o. and contributors. 参见 [许可证](https://www.apache.org/licenses/LICENSE-2.0)（Apache License 2.0）。
* [libxposed service](https://github.com/libxposed/service)。参见 [许可证](https://github.com/libxposed/service/blob/master/LICENSE)（Apache License 2.0）。
* [IBM Plex](https://github.com/IBM/plex) 字体，也用于本页图片。Copyright © 2017 IBM Corp. with Reserved Font Name "Plex". 参见 [许可证](LICENSE-FONTS.txt)（SIL Open Font License 1.1）。
* [Material Symbols](https://github.com/google/material-design-icons) 图标，也用于本页图片。Copyright Google LLC. 参见 [许可证](https://www.apache.org/licenses/LICENSE-2.0)（Apache License 2.0）。
* “移动运营商”使用的运营商数据：interactive digital media GmbH 的 [MCC-MNC 数据库](https://mcc-mnc.com/)，以及 Android 的 [运营商数据库](https://android.googlesource.com/platform/packages/providers/TelephonyProvider/+/main/assets/)中的运营商 ID 和名称。Copyright (C) The Android Open Source Project. 参见 [许可证](https://www.apache.org/licenses/LICENSE-2.0)（Apache License 2.0）。

</details>

许可协议
--------

Copyright (c) 2017-2022 Marcel Bokhorst. All rights reserved.<br>
Copyright (c) 2026 akano12. All rights reserved.

Doppel 是自由软件，采用 [GNU 通用公共许可证第 3 版](LICENSE)或其后续版本授权，
不提供任何担保。

*Android 和 Google Play 是 Google LLC 的商标。*
