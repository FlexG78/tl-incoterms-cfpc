package sn.cfpc.tlincoterms.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sn.cfpc.tlincoterms.data.ScanRecord
import sn.cfpc.tlincoterms.native.NotificationHelper
import sn.cfpc.tlincoterms.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    records: List<ScanRecord>,
    onDelete: (ScanRecord) -> Unit,
    onClearAll: () -> Unit
) {
    val context = LocalContext.current
    var cloudEnabled by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ok ->
        if (ok) {
            NotificationHelper.showReminder(
                context,
                "Rappel BTS 1 TL · Salle A03",
                "Pense à réviser les 11 Incoterms® 2020 et ton cas GALSEN."
            )
            feedback = "Notification envoyée !"
        } else {
            feedback = "Permission notifications refusée."
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TextButton(
                onClick = onBack,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Retour", tint = TLNavy, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Retour aux Incoterms", color = TLNavy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Text("Mon espace local", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = TLNavy)
            Spacer(Modifier.height(4.dp))
            Text("Base Room locale · Version 19.1-android", fontSize = 12.sp, color = Color(0xFF64748B))
        }

        item {
            Surface(shape = RoundedCornerShape(18.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Synchronisation cloud (facultative)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Désactivée par défaut — données 100 % locales", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                        Switch(checked = cloudEnabled, onCheckedChange = { cloudEnabled = it })
                    }
                    if (cloudEnabled) {
                        Text(
                            "Mode prêt pour connexion future (Firebase / Supabase). Aucun envoi réseau actif tant qu'aucun compte n'est configuré.",
                            fontSize = 11.sp,
                            color = TLOrange
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    NotificationHelper.showReminder(
                                        context,
                                        "Rappel BTS 1 TL · Salle A03",
                                        "Pense à réviser les 11 Incoterms® 2020 et ton cas GALSEN."
                                    )
                                    feedback = "Notification envoyée !"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TLNavy)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tester rappel")
                        }
                        if (records.isNotEmpty()) {
                            OutlinedButton(onClick = onClearAll) {
                                Text("Tout effacer")
                            }
                        }
                    }
                    if (feedback.isNotBlank()) {
                        Text(feedback, fontSize = 12.sp, color = TLEmerald, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Text("Historique Room (${records.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TLNavy)
        }

        if (records.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Aucun enregistrement pour l'instant. Utilise l'onglet Studio pour scanner un QR Code, un document OCR ou exporter un PDF.",
                        modifier = Modifier.padding(18.dp),
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }
        } else {
            items(records, key = { it.id }) { rec ->
                val df = remember { SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE) }
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${rec.type} · ${rec.title}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TLNavy)
                            Text(rec.content.take(120), fontSize = 12.sp, color = Color(0xFF334155))
                            Text(df.format(Date(rec.createdAt)), fontSize = 10.sp, color = Color(0xFF94A3B8))
                        }
                        IconButton(onClick = { onDelete(rec) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer", tint = Color(0xFFEF4444))
                        }
                    }
                }
            }
        }
    }
}
