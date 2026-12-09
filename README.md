# HidePadDate

极简纯 Java LSPosed 模块，用于在小米平板 MIUI 14（Android 13）上彻底隐藏状态栏左上角的系统日期控件（`com.android.systemui` 中 `pad_clock.xml` 的 `MiuiClock`，ID `0x7f0b05d3`）。

## 模块特性
- 纯 Java 实现，无 Activity，无多余第三方依赖（仅 `compileOnly 'de.robv.android.xposed:api:82'`）。
- 作用域：`com.android.systemui`。
- 双重 Hook：
  - `View#onAttachedToWindow()`：挂载时若命中目标 ID 且非 `View.GONE`，立即隐藏并记录日志。
  - `View#setVisibility(int)`：拦截后续系统刷新，强制保持 `View.GONE`。

## 构建方式
推送到 GitHub 后由 GitHub Actions 自动构建 APK，或在本地执行：

```bash
./gradlew assembleRelease
```
