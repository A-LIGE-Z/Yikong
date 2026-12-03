# 构建说明

## 环境

- JDK 17
- Android SDK Platform 37
- Android Build Tools 37.0.0

项目使用 Gradle 9.7.1 与 Android Gradle Plugin 9.4.1。

## 命令

```powershell
cd easycontrol
$env:ANDROID_HOME = "D:\Android\Sdk"
.\gradlew.bat :server:copyDebug :app:assembleDebug
```

调试 APK 输出位置：

```text
easycontrol/app/build/outputs/apk/debug/app-debug.apk
```

发布构建：

```powershell
.\gradlew.bat :server:copyRelease :app:assembleRelease
```

Windows 下项目路径包含中文时，Gradle 构建可能受 Android AIDL 路径编码影响。可将仓库通过目录联接映射到纯 ASCII 路径后构建。
