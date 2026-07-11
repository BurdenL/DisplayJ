# DisplayJ

一个用于标记安卓设备身份的小工具。输入一段文本，生成图片并设置为壁纸，同时在通知栏常驻显示，方便在多台测试机/设备farm中快速肉眼区分设备。

## 功能

- **文本转图片壁纸**：输入任意文本，自动居中排版（自动换行、自动缩放字号以适配屏幕），生成的图片按屏幕真实物理分辨率渲染并设置为壁纸，避免因壁纸尺寸大于屏幕（用于桌面多页视差滚动）导致的左右滑动跑位、内容显示不全的问题。
- **常驻通知**：应用文本后，通知栏会常驻显示同一段文本（不可滑动清除），可在锁屏/下拉通知栏时快速识别设备。Android 13+ 首次使用会请求通知权限。
- **开机自动恢复**：重启设备后，`BootCompletedReceiver` 会读取上次保存的文本，自动重新生成壁纸并恢复通知，无需重新打开应用。
- **获取GAID**：点击"获取GAID"按钮读取设备的 Google 广告标识符（Advertising ID），并拼接到输入框已有文本之后，可作为设备唯一标识的一部分。需要设备安装 Google Play 服务；若用户在系统设置中限制了广告跟踪，读取结果可能为空或全零。

## 权限

| 权限 | 用途 |
|---|---|
| `SET_WALLPAPER` | 设置生成的图片为壁纸 |
| `POST_NOTIFICATIONS` | Android 13+ 发送常驻通知 |
| `RECEIVE_BOOT_COMPLETED` | 开机后自动恢复壁纸/通知 |
| `com.google.android.gms.permission.AD_ID` | 读取 GAID |

## 项目结构

```
app/src/main/java/com/jerryteam/displayj/
├── MainActivity.kt              # Compose 界面：文本输入、获取GAID、应用按钮
└── label/
    ├── LabelImageGenerator.kt   # 文本 -> 居中排版位图
    ├── WallpaperApplier.kt      # 设置壁纸（含 visibleCropHint，避免系统二次裁剪）
    ├── LabelNotifier.kt         # 常驻通知的创建与更新
    ├── LabelStore.kt            # SharedPreferences 持久化上次的文本
    ├── LabelApplier.kt          # 串联 生成图片 -> 设壁纸 -> 存文本 -> 发通知
    ├── BootCompletedReceiver.kt # 开机后恢复壁纸与通知
    └── GaidProvider.kt          # 读取 Google 广告标识符（GAID）
```

## 构建

```bash
./gradlew assembleDebug
```

- `compileSdk` / `targetSdk`：37 / 36
- `minSdk`：24
