package sn.cfpc.tlincoterms.ui.screens

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sn.cfpc.tlincoterms.native.OcrEngine
import sn.cfpc.tlincoterms.native.PdfExporter
import sn.cfpc.tlincoterms.ui.theme.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Studio documentaire :
 * - Scanner doc (ML Kit Document Scanner : JPEG + PDF recadrés) ou Importer photo
 * - Après scan, 2 choix clairs :
 *   1) Enregistrer le document scanné / encadré en Image (JPG) ou en PDF
 *   2) Extraire tout le texte proprement (OCR multi-pages) et exporter en PDF vérifié (non vide)
 */
@Composable
fun StudioScreen(
    onBack: () -> Unit,
    onSaveRecord: (type: String, title: String, content: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var scannedImageFiles by remember { mutableStateOf<List<File>>(emptyList()) }
    var scannedPdfFile by remember { mutableStateOf<File?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var ocrText by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf("Scanne un document ou importe une photo pour choisir : enregistrer le scan (JPG / PDF) ou extraire le texte en PDF.") }
    var isError by remember { mutableStateOf(false) }

    fun timestampName(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.FRANCE).format(Date())

    // 1A. Exporter le document scanné (encadré) en PDF réel
    val saveScanPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            isError = false
            runCatching {
                val bytesWritten = withContext(Dispatchers.IO) {
                    val out = context.contentResolver.openOutputStream(uri, "w")
                        ?: throw IllegalStateException("Impossible d'ouvrir le fichier destination.")
                    out.use { stream ->
                        val nativePdf = scannedPdfFile
                        if (nativePdf != null && nativePdf.exists() && nativePdf.length() > 100L) {
                            nativePdf.inputStream().use { input ->
                                val copied = input.copyTo(stream)
                                stream.flush()
                                copied
                            }
                        } else {
                            val bitmaps = scannedImageFiles.mapNotNull { decodeScaledBitmap(it, 1800) }
                            require(bitmaps.isNotEmpty()) { "Aucune image scannée disponible." }
                            try {
                                PdfExporter.writeImagesPdf(stream, bitmaps)
                            } finally {
                                bitmaps.forEach { it.recycle() }
                            }
                        }
                    }
                }
                check(bytesWritten > 100L) { "Le fichier PDF enregistré est vide." }
                val kb = (bytesWritten / 1024L).coerceAtLeast(1L)
                onSaveRecord("PDF_SCAN", "Scan encadré (PDF · $kb Ko)", "${scannedImageFiles.size} page(s) enregistrée(s).")
                statusMsg = "Document scanné enregistré en PDF ($kb Ko) !"
            }.onFailure {
                isError = true
                statusMsg = "Erreur export PDF du scan : ${it.message}"
            }
            busy = false
        }
    }

    // 1B. Exporter le document scanné (page 1 encadrée) en Image JPG
    val saveScanJpgLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/jpeg")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            isError = false
            runCatching {
                val firstFile = scannedImageFiles.firstOrNull()
                    ?: throw IllegalStateException("Aucune image scannée disponible.")
                val bytesWritten = withContext(Dispatchers.IO) {
                    val out = context.contentResolver.openOutputStream(uri, "w")
                        ?: throw IllegalStateException("Impossible d'ouvrir le fichier destination.")
                    out.use { stream ->
                        val bmp = decodeScaledBitmap(firstFile, 2400)
                            ?: throw IllegalStateException("Impossible de lire l'image scannée.")
                        try {
                            PdfExporter.writeBitmapJpeg(stream, bmp, 92)
                        } finally {
                            bmp.recycle()
                        }
                    }
                }
                check(bytesWritten > 100L) { "L'image enregistrée est vide." }
                val kb = (bytesWritten / 1024L).coerceAtLeast(1L)
                onSaveRecord("IMG_SCAN", "Scan encadré (JPG · $kb Ko)", "Image enregistrée dans vos fichiers.")
                statusMsg = "Document scanné enregistré en Image JPG ($kb Ko) !"
            }.onFailure {
                isError = true
                statusMsg = "Erreur export image : ${it.message}"
            }
            busy = false
        }
    }

    // 2. Exporter le texte extrait (OCR) en PDF propre et vérifié
    val saveTextPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val textToExport = ocrText.trim()
        if (textToExport.isBlank()) {
            isError = true
            statusMsg = "Aucun texte à exporter. Clique d'abord sur « Extraire le texte (OCR) »."
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            busy = true
            isError = false
            runCatching {
                val bytesWritten = withContext(Dispatchers.IO) {
                    val out = context.contentResolver.openOutputStream(uri, "w")
                        ?: throw IllegalStateException("Impossible d'ouvrir le fichier PDF destination.")
                    out.use { stream ->
                        PdfExporter.writeTextPdf(
                            output = stream,
                            title = "Document OCR · TL Incoterms Pro",
                            body = textToExport
                        )
                    }
                }
                check(bytesWritten > 100L) { "Le PDF généré est vide." }
                val kb = (bytesWritten / 1024L).coerceAtLeast(1L)
                onSaveRecord("PDF_EXPORT", "Export PDF OCR ($kb Ko)", textToExport.take(180))
                statusMsg = "PDF texte exporté avec succès ($kb Ko) !"
            }.onFailure {
                isError = true
                statusMsg = "Erreur export PDF texte : ${it.message}"
            }
            busy = false
        }
    }

    fun runOcrExtraction() {
        if (scannedImageFiles.isEmpty()) {
            isError = true
            statusMsg = "Scanne ou importe d'abord une image."
            return
        }
        scope.launch {
            busy = true
            isError = false
            statusMsg = "Extraction du texte OCR en cours sur ${scannedImageFiles.size} page(s)..."
            runCatching {
                val uris = scannedImageFiles.map { it.toUri() }
                val text = OcrEngine.recognizeFromUris(context, uris)
                ocrText = text
                onSaveRecord("OCR", "Texte extrait (OCR)", text.take(400))
                statusMsg = "Texte extrait proprement ! Vérifie-le ci-dessous puis exporte en PDF."
            }.onFailure {
                isError = true
                statusMsg = "Erreur OCR : ${it.message}"
            }
            busy = false
        }
    }

    // Import depuis la galerie
    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            isError = false
            statusMsg = "Chargement de l'image..."
            runCatching {
                val cached = withContext(Dispatchers.IO) {
                    copyUriToCacheFile(context, uri, "import_${timestampName()}.jpg")
                }
                scannedImageFiles = listOf(cached)
                scannedPdfFile = null
                previewBitmap = withContext(Dispatchers.IO) { decodeScaledBitmap(cached, 1000) }
                ocrText = ""
                statusMsg = "Image prête ! Choisis : enregistrer l'image/PDF ou extraire tout le texte (OCR)."
            }.onFailure {
                isError = true
                statusMsg = "Erreur lecture image : ${it.message}"
            }
            busy = false
        }
    }

    // Scanner ML Kit (JPEG + PDF recadrés)
    val docScannerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        if (res.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val result = GmsDocumentScanningResult.fromActivityResultIntent(res.data) ?: return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            isError = false
            statusMsg = "Préparation du document scanné..."
            runCatching {
                val stamp = timestampName()
                val imgFiles = withContext(Dispatchers.IO) {
                    result.pages.orEmpty().mapIndexedNotNull { idx, page ->
                        runCatching {
                            copyUriToCacheFile(context, page.imageUri, "scan_${stamp}_p${idx + 1}.jpg")
                        }.getOrNull()
                    }
                }
                val pdfFile = withContext(Dispatchers.IO) {
                    result.pdf?.uri?.let { pdfUri ->
                        runCatching {
                            copyUriToCacheFile(context, pdfUri, "scan_${stamp}.pdf")
                        }.getOrNull()
                    }
                }
                require(imgFiles.isNotEmpty() || pdfFile != null) { "Aucune page retournée par le scanner." }
                scannedImageFiles = imgFiles
                scannedPdfFile = pdfFile
                previewBitmap = imgFiles.firstOrNull()?.let { f ->
                    withContext(Dispatchers.IO) { decodeScaledBitmap(f, 1000) }
                }
                ocrText = ""
                statusMsg = "Document scanné (${imgFiles.size.coerceAtLeast(1)} page(s)) ! Choisis l'action ci-dessous."
            }.onFailure {
                isError = true
                statusMsg = "Erreur lors de la récupération du scan : ${it.message}"
            }
            busy = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(
            onClick = onBack,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Retour", tint = TLNavy, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Retour aux Incoterms", color = TLNavy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(TLNavy, TLViolet)))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "SCANNER & OCR HORS-LIGNE",
                    color = Color(0xFFFDE68A),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    "Studio documentaire",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Scanne un document pour l'enregistrer encadré (JPG ou PDF) ou extraire proprement son texte en PDF.",
                    color = Color(0xFFE2E8F0),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isError) Color(0xFFFEE2E2) else TLTurquoise.copy(alpha = 0.12f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                statusMsg,
                modifier = Modifier.padding(12.dp),
                fontSize = 12.sp,
                fontWeight = if (isError) FontWeight.Bold else FontWeight.Medium,
                color = if (isError) Color(0xFFB91C1C) else TLNavy
            )
        }

        // Boutons principaux : Scanner / Importer
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 2.dp,
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        enabled = !busy,
                        onClick = {
                            val activity = context as? Activity ?: return@Button
                            val opts = GmsDocumentScannerOptions.Builder()
                                .setGalleryImportAllowed(true)
                                .setPageLimit(5)
                                .setResultFormats(
                                    GmsDocumentScannerOptions.RESULT_FORMAT_JPEG,
                                    GmsDocumentScannerOptions.RESULT_FORMAT_PDF
                                )
                                .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
                                .build()
                            GmsDocumentScanning.getClient(opts)
                                .getStartScanIntent(activity)
                                .addOnSuccessListener { sender ->
                                    docScannerLauncher.launch(IntentSenderRequest.Builder(sender).build())
                                }
                                .addOnFailureListener {
                                    isError = true
                                    statusMsg = "Scanner indisponible sur cet appareil — utilise « Importer photo »."
                                }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TLViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.DocumentScanner, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Scanner doc", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        enabled = !busy,
                        onClick = { pickImageLauncher.launch("image/*") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ImageSearch, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Importer photo", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        // Panneau des 2 choix après scan / import
        if (scannedImageFiles.isNotEmpty() || scannedPdfFile != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 2.dp,
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Document prêt (${scannedImageFiles.size.coerceAtLeast(1)} page)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            color = TLNavy
                        )
                    }

                    previewBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Aperçu du document scanné",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF1F5F9))
                        )
                    }

                    // CHOIX 1 : Enregistrer le document scanné et encadré
                    Text(
                        "Choix 1 · Enregistrer le document scanné (encadré)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TLNavy
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            enabled = !busy && scannedImageFiles.isNotEmpty(),
                            onClick = { saveScanJpgLauncher.launch("TL_Scan_${timestampName()}.jpg") },
                            colors = ButtonDefaults.buttonColors(containerColor = TLNavy),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Image JPG", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            enabled = !busy,
                            onClick = { saveScanPdfLauncher.launch("TL_Scan_${timestampName()}.pdf") },
                            colors = ButtonDefaults.buttonColors(containerColor = TLViolet),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("PDF scanné", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    // CHOIX 2 : Extraire le texte (OCR) et exporter en PDF
                    Text(
                        "Choix 2 · Extraire tout le texte proprement (OCR)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TLNavy
                    )
                    Button(
                        enabled = !busy && scannedImageFiles.isNotEmpty(),
                        onClick = { runOcrExtraction() },
                        colors = ButtonDefaults.buttonColors(containerColor = TLTurquoise),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.TextSnippet, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Extraire le texte (OCR)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Zone texte OCR éditable + Export PDF vérifié
        if (ocrText.isNotBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 2.dp,
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = ocrText,
                        onValueChange = { ocrText = it },
                        label = { Text("Texte extrait (modifiable)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 7
                    )
                    Button(
                        enabled = !busy && ocrText.isNotBlank(),
                        onClick = { saveTextPdfLauncher.launch("TL_Texte_OCR_${timestampName()}.pdf") },
                        colors = ButtonDefaults.buttonColors(containerColor = TLOrange),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Exporter le texte en PDF", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

private fun copyUriToCacheFile(context: Context, uri: Uri, filename: String): File {
    val dir = File(context.cacheDir, "scans").apply { mkdirs() }
    val dest = File(dir, filename)
    context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(dest).use { output ->
            val copied = input.copyTo(output)
            output.flush()
            check(copied > 0L) { "Fichier source vide." }
        }
    } ?: throw IllegalStateException("Impossible de lire le fichier scanné.")
    return dest
}

private fun decodeScaledBitmap(file: File, maxDim: Int): Bitmap? {
    if (!file.exists()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
        sample *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeFile(file.absolutePath, opts)
}
