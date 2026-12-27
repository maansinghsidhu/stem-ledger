# Politique de Confidentialité — StemLedger

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse :** 89 Queens Head Road, Birmingham, UK  
**E-mail de contact :** maanindersinghsidhu@gmail.com  
**ID du paquet :** `com.northfield.stemledger`

## 1. Stockage Local (Local-First)
StemLedger stocke vos événements de mariage, recettes florales, variétés de tiges et listes de préparation localement sur votre appareil à l'aide d'Android Room et DataStore. L'utilisation de base hors ligne ne nécessite aucun compte ni connexion et ne collecte aucune donnée personnelle.

## 2. Connexion Google Optionnelle et Sauvegarde Cloud
Si vous choisissez optionnellement de vous connecter avec Google dans les Outils Studio, StemLedger utilise Google Credential Manager et Firebase Authentication (isolé par locataire) pour synchroniser vos enregistrements d'atelier vers votre chemin Cloud Firestore privé (`/users/{uid}/...`). Aucune donnée n'est partagée avec des publicitaires ou courtiers en données tiers.

## 3. Analyse Optionnelle de Documents et Photos par IA
Lorsque les abonnés Pro sélectionnent une facture PDF ou une photo d'inspiration via le sélecteur de photos Android, le fichier est envoyé uniquement à votre demande explicite via Firebase AI Logic (`gemini-2.5-flash`) pour extraire les noms de tiges, tailles de bottes et prix. StemLedger ne demande aucune autorisation étendue de stockage ou de galerie multimédia.

## 4. Abonnements et Paiements
Les abonnements intégrés et mises à niveau à vie sont traités en toute sécurité par Google Play Billing. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de vos cartes de paiement.

## 5. Suppression des Données et Support
Vous pouvez vous déconnecter, effacer le stockage local de l'application ou demander la suppression de vos enregistrements synchronisés dans le cloud à tout moment en envoyant un e-mail à `maanindersinghsidhu@gmail.com`.