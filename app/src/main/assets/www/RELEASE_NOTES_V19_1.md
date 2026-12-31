# TL Incoterms Pro v19.1 - livraison de travail

Modifications effectives : échappement de la référence QR dans les messages HTML, échappement du QR inconnu, validation de secours du planning refusant les imports non validés, message explicite sur les imports invalides. Ajout d'un atelier documentaire accessible par le bouton flottant : import d'image, prise de photo via sélecteur natif du navigateur, aperçu, OCR via Tesseract.js si chargé, export PNG, export PDF via jsPDF si chargé, correction manuelle du texte OCR.

Vérifications : 8/8 tests Node existants passent, scripts JavaScript syntaxiquement valides. Aucune validation matérielle de la caméra, du scanner QR, de l'OCR ou de l'export PDF sur Android n'a été effectuée. Les bibliothèques CDN demeurent externes; le mode hors ligne intégral n'est pas garanti. Ceci est une PWA, pas une APK. Ne pas remplacer la production sans tests mobiles.

Pour tester : héberger le dossier sous HTTPS (ou localhost), ouvrir index.html, utiliser le bouton « Atelier documents ». Autoriser l'appareil photo si le navigateur le demande. Vérifier la disponibilité de Tesseract.js et jsPDF en ligne avant OCR/PDF. Ne pas ouvrir via file:// pour tester les fonctions PWA.
