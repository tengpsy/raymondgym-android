# 硬拉 AI 動作分析室 V2.1 Android 聯網輕量版

此為 Android Studio 原始專案，不是已編譯 APK。保留原 V2.1 HTML、內嵌 3D 影片及 AI 分析邏輯。新增原生影片選取、報告儲存、手機版樣式。模型仍由 jsDelivr / Google Storage 下載，影片由本機處理。Android 10+；需要更新 Android System WebView。AI 模型下載及實機推論尚未驗證。

## 方法一：Android Studio
1. 解壓縮，開啟包含 settings.gradle 的資料夾。
2. 使用 JDK 17、Android SDK 35；Gradle 8.9（若 IDE 要求指定 Gradle，使用本機安裝版本 8.9）。首次同步需網絡。
3. Build > Generate App Bundles or APKs > Generate APKs（選 Debug），或在已安裝 Gradle 8.9 的終端執行 `gradle assembleDebug`。
4. APK 位於 `app/build/outputs/apk/debug/app-debug.apk`。

## 方法二：GitHub Actions
將解壓後所有檔案（包括隱藏 .github 資料夾）推送至自己的 GitHub 儲存庫根目錄。在 Actions 頁選 Build Android APK > Run workflow。成功後下載 Artifacts 中的 ZIP，解壓得到 APK。GitHub 帳號與 Actions 用量限制適用。此流程尚未在本環境實際執行。

## 安裝與驗證
將 APK 傳至 Android 手機，允許該檔案來源安裝未知應用程式。先測試示範影片離線參考模式，再連網測試真人影片 Full/Lite AI 分析、槓鈴校正、角度曲線與 CSV/TXT 儲存。Debug 簽署適合測試，不適合正式商業發行；正式發佈應使用自己的 release 金鑰並審查第三方授權。外部程式庫可執行於 WebView，正式產品應進一步限制與驗證第三方程式碼。
