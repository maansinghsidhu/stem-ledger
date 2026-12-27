# 隐私政策 — StemLedger

**生效日期:** 2026年12月27日  
**开发者:** Northfield Software LTD (Maani Singh)  
**地址:** 89 Queens Head Road, Birmingham, UK  
**联系邮箱:** maanindersinghsidhu@gmail.com  
**软件包 ID:** `com.northfield.stemledger`

## 1. 离线优先数据存储
StemLedger 使用 Android Room 和 DataStore 在您的设备本地存储婚礼活动、花艺配方、花材品种和冷库检查清单。核心离线使用无需账户、无需登录且不收集任何个人数据。

## 2. 可选的 Google 登录与云端备份
如果您在工作室工具中选择可选的 Google 登录，StemLedger 会使用 Google Credential Manager 和 Firebase Authentication（租户隔离）将您的工作室记录同步到您的私有 Cloud Firestore 路径（`/users/{uid}/...`）。任何数据都不会与第三方广告商或数据经纪人共享。

## 3. 可选的 AI 文档与照片解析
当专业版订阅者通过 Android 照片选择器选择发票 PDF 或灵感照片时，所选文件仅在您的明确请求下通过 Firebase AI Logic（`gemini-2.5-flash`）发送，以提取花材名称、每扎数量和价格。StemLedger 不请求广泛的存储或媒体库权限。

## 4. 订阅与支付
应用内订阅和永久升级由 Google Play 计费安全处理。Northfield Software LTD 绝不会接收或存储您的支付卡详细信息。

## 5. 数据删除与支持
您可以随时登出、清除本地应用存储，或通过发送电子邮件至 `maanindersinghsidhu@gmail.com` 请求删除您的已同步云端记录。
