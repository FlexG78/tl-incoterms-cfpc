package sn.cfpc.tlincoterms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import sn.cfpc.tlincoterms.data.ScanRecord

class ScanRecordTest {
    @Test
    fun scanRecordStoresTypeAndContent() {
        val rec = ScanRecord(id = 1L, type = "QR_SCAN", title = "CAS-GALSEN", content = "EXW -> DDP")
        assertEquals("QR_SCAN", rec.type)
        assertEquals("CAS-GALSEN", rec.title)
        assertTrue(rec.createdAt > 0L)
    }
}
