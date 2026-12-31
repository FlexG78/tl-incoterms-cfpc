package sn.cfpc.tlincoterms.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,       // "QR_SCAN", "QR_GEN", "OCR", "DOC_SCAN", "PDF_EXPORT"
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)
