# プライバシーポリシー — StemLedger

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (Maani Singh)  
**住所:** 89 Queens Head Road, Birmingham, UK  
**連絡先メールアドレス:** maanindersinghsidhu@gmail.com  
**パッケージID:** `com.northfield.stemledger`

## 1. ローカルファーストデータストレージ
StemLedgerは、Android RoomとDataStoreを使用して、ウェディングイベント、フラワーレシピ、ステム品種、クーラーチェックリストをデバイス上にローカルに保存します。コアのオフライン使用には、アカウントやログインは必要なく、個人データは収集されません。

## 2. オプションのGoogleサインイン＆クラウドバックアップ
スタジオツールでGoogleサインインをオプションで選択した場合、StemLedgerはGoogle Credential ManagerおよびFirebase Authentication（テナント分離）を使用して、独自のスタジオレコードをプライベートなCloud Firestoreパス（`/users/{uid}/...`）に同期します。データはサードパーティの広告主やデータブローカーと共有されることはありません。

## 3. オプションのAIドキュメント＆写真解析
ProサブスクライバーがAndroidフォトピッカーから請求書PDFまたはインスピレーション写真を選択した場合、選択されたファイルは、ステム名、バンドルサイズ、価格を抽出するためにお客様の明示的な要求に応じてのみFirebase AI Logic（`gemini-2.5-flash`）経由で送信されます。StemLedgerは、広範なストレージやメディアライブラリのパーミッションを要求しません。

## 4. サブスクリプション＆決済
アプリ内サブスクリプションおよびライフタイムアップグレードは、Google Play Billingによって安全に処理されます。Northfield Software LTDはお客様の決済カード詳細を受信または保存することはありません。

## 5. データ削除＆サポート
いつでもサインアウト、ローカルアプリストレージのクリア、または `maanindersinghsidhu@gmail.com` へのメール送信により、同期されたクラウドレコードの削除をリクエストできます。
