package sn.cfpc.tlincoterms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import sn.cfpc.tlincoterms.data.ScanRecord
import sn.cfpc.tlincoterms.ui.screens.LearnScreen
import sn.cfpc.tlincoterms.ui.screens.ProfileScreen
import sn.cfpc.tlincoterms.ui.screens.StudioScreen
import sn.cfpc.tlincoterms.ui.theme.TLIncotermsTheme

private enum class AppSpace { LEARN, STUDIO, PROFILE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = (application as TLApplication).database.scanDao()

        setContent {
            TLIncotermsTheme {
                var current by remember { mutableStateOf(AppSpace.LEARN) }
                val records by dao.observeAll().collectAsState(initial = emptyList())

                // Conserve 100 % la structure d'origine (en-tête, menu latéral gauche, barre basse)
                // sans ajouter de deuxième barre haute ni de deuxième menu natif.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    when (current) {
                        AppSpace.LEARN -> LearnScreen(
                            onOpenStudio = { current = AppSpace.STUDIO },
                            onOpenProfile = { current = AppSpace.PROFILE },
                            onSaveQrRecord = { title, payload ->
                                lifecycleScope.launch {
                                    dao.insert(ScanRecord(type = "NOTE", title = title, content = payload))
                                }
                            }
                        )
                        AppSpace.STUDIO -> StudioScreen(
                            onBack = { current = AppSpace.LEARN },
                            onSaveRecord = { type, title, content ->
                                lifecycleScope.launch {
                                    dao.insert(ScanRecord(type = type, title = title, content = content))
                                }
                            }
                        )
                        AppSpace.PROFILE -> ProfileScreen(
                            onBack = { current = AppSpace.LEARN },
                            records = records,
                            onDelete = { rec -> lifecycleScope.launch { dao.delete(rec) } },
                            onClearAll = { lifecycleScope.launch { dao.clearAll() } }
                        )
                    }
                }
            }
        }
    }
}
