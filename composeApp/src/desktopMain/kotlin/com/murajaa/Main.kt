package com.murajaa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.singleWindowApplication
import com.murajaa.data.repository.VocabRepository
import com.murajaa.domain.srs.SM2Algorithm
import com.murajaa.domain.tts.TTSProvider
import com.murajaa.domain.stt.STTProvider
import com.murajaa.platform.tts.PlatformTTSProvider
import com.murajaa.platform.stt.PlatformSTTProvider
import com.murajaa.ui.MurajaaApp
import com.murajaa.ui.theme.MurajaaTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers.Default
import kotlinx.coroutines.flow.flowOf
import app.cash.sqldelight.db.SqlDriver

// Mock SqlDriver for desktop testing
class MockSqlDriver : SqlDriver {
    override fun close() = Unit
    override fun execute(query: String, vararg args: Any?) = throw UnsupportedOperationException("Mock driver")
    override fun executeTransaction(queries: Array<String>) = throw UnsupportedOperationException("Mock driver")
    override fun beginTransaction() = throw UnsupportedOperationException("Mock driver")
    override fun endTransaction() = throw UnsupportedOperationException("Mock driver")
    override fun setLogWriter(writer: java.io.PrintWriter?) = Unit
    override val schema: String = ""
}

// Mock repository for desktop testing
class MockVocabRepository : VocabRepository(com.murajaa.data.db.MurajaaDatabase(MockSqlDriver())) {
    override suspend fun getVocabById(id: String) = null
    override fun observeDueCards(lessonId: Int) = flowOf(emptyList<com.murajaa.domain.srs.SRSState>())
}

fun main() = singleWindowApplication(
    title = "Murajaa - Révision Arabe",
    resizable = true
) {
    val scope = CoroutineScope(SupervisorJob() + Default)
    
    val vocabRepository = MockVocabRepository()
    val ttsProvider = PlatformTTSProvider(scope)
    val sttProvider = PlatformSTTProvider(scope)

    MurajaaTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            MurajaaApp(
                ttsProvider = ttsProvider,
                sttProvider = sttProvider,
                vocabRepository = vocabRepository,
                scope = scope
            )
        }
    }
}