**[⬇ 点击直接下载「熄屏时间」v1.1 APK](https://github.com/Markjinli/ScreenTimeout/releases/download/v1.1/ScreenTimeout-1.1.apk)**

# 熄屏时间 ScreenTimeout

Android 6.0 及以上的熄屏时长设置工具。无需联网、Root 或 Shizuku。

首次打开请允许修改系统设置，返回后选择预设或输入小时和分钟。选择 10 分钟即可恢复原机常用值。

- 前台每 3 秒读取系统设置，显示下一次刷新的倒计时。切到后台暂停，返回立即刷新。
- 支持 1 分钟到 596 小时 31 分钟。受系统毫秒整数范围限制，无法设置 999 小时。
- 修改的是 `screen_off_timeout`，锁屏密码延迟保持不变。实际熄屏时间可能受省电模式或设备策略限制。长时间亮屏会增加耗电和烧屏风险。

## 构建与测试

准备 JDK 21、OpenSSL、Android SDK Platform 23 和 Build Tools 35。将 Build Tools 目录加入 PATH，确保可运行 aapt、d8、zipalign、apksigner。

```sh
export ANDROID_JAR="$ANDROID_HOME/platforms/android-23/android.jar"
export PATH="$ANDROID_HOME/build-tools/35.0.0:$PATH"
bash build.sh
```

脚本会运行时长测试、编译、签名并验证 APK。首次构建会生成本地签名密钥和密码，请妥善保管。使用新密钥签名的 APK 无法直接覆盖官方发布包。
