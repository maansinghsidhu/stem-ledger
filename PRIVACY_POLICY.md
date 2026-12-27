# Privacy Policy — StemLedger

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (Maani Singh)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Contact Email:** maanindersinghsidhu@gmail.com  
**Package ID:** `com.northfield.stemledger`

## 1. Local-First Data Storage
StemLedger stores your wedding events, floral recipes, stem varieties, and cooler checklists locally on your device using Android Room and DataStore. Core offline usage requires no account, no login, and collects no personal data.

## 2. Optional Google Sign-In & Cloud Backup
If you optionally choose to sign in with Google in Studio Tools, StemLedger uses Google Credential Manager and Firebase Authentication (tenant-isolated) to sync your own studio records to your private Cloud Firestore path (`/users/{uid}/...`). No data is shared with third-party advertisers or data brokers.

## 3. Optional AI Document & Photo Parsing
When Pro subscribers select an invoice PDF or inspiration photo via the Android Photo Picker, the selected file is sent only at your explicit request through Firebase AI Logic (`gemini-2.5-flash`) to extract stem names, bunch sizes, and pricing. StemLedger requests zero broad storage or media library permissions.

## 4. Subscriptions & Payments
In-app subscriptions and lifetime upgrades are processed securely by Google Play Billing. Northfield Software LTD never receives or stores your payment card details.

## 5. Data Deletion & Support
You may sign out, clear local app storage, or request deletion of your synced cloud records at any time by emailing `maanindersinghsidhu@gmail.com`.
