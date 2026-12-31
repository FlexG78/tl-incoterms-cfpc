package sn.cfpc.tlincoterms.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sn.cfpc.tlincoterms.ui.theme.*

@Composable
fun HomeScreen(
    recordCount: Int,
    onOpenLearn: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(TLNavy, TLViolet, TLTurquoise)
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "CFPC MAURICE DELAFOSSE · BTS 1 TL",
                    color = Color(0xFFFDE68A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "TL Incoterms Pro",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Hybride Android natif (v19.1) — 11 Incoterms® 2020, caméra, QR, OCR hors-ligne et exports PDF.",
                    color = Color(0xFFE2E8F0),
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onOpenLearn,
                    colors = ButtonDefaults.buttonColors(containerColor = TLOrange, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Ouvrir les 17 modules pédagogiques", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Quick Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Éléments Room",
                value = recordCount.toString(),
                accent = TLTurquoise
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Incoterms 2020",
                value = "11",
                accent = TLViolet
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Hors-ligne",
                value = "Actif",
                accent = TLEmerald
            )
        }

        Text("Accès rapide aux outils natifs", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TLNavy)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.QrCodeScanner,
                title = "Scanner QR",
                subtitle = "CameraX + ML Kit",
                color = TLNavy,
                onClick = onOpenStudio
            )
            ActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.DocumentScanner,
                title = "Scan & OCR",
                subtitle = "Hors-ligne latin",
                color = TLViolet,
                onClick = onOpenStudio
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.QrCode2,
                title = "Générer QR",
                subtitle = "ZXing PNG & PDF",
                color = TLTurquoise,
                onClick = onOpenStudio
            )
            ActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.FolderOpen,
                title = "Mon espace",
                subtitle = "Historique & SAF",
                color = TLOrange,
                onClick = onOpenProfile
            )
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, title: String, value: String, accent: Color) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = accent)
            Text(title, fontSize = 11.sp, color = Color(0xFF475569))
        }
    }
}

@Composable
private fun ActionCard(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 3.dp,
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color)
            }
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F172A))
            Text(subtitle, fontSize = 11.sp, color = Color(0xFF64748B))
        }
    }
}
