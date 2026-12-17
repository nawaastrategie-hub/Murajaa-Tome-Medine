package com.murajaa.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.dispatchers.Main
import com.murajaa.data.repository.VocabRepository
import com.murajaa.domain.srs.SM2Algorithm
import com.murajaa.domain.tts.TTSProvider
import com.murajaa.domain.stt.STTProvider
import com.murajaa.platform.db.provideDatabase
import com.murajaa.platform.tts.PlatformTTSProvider
import com.murajaa.platform.stt.PlatformSTTProvider
import com.murajaa.ui.MurajaaApp

class MainActivity : ComponentActivity() {
    private val scope = CoroutineScope(SupervisorJob() + Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize database and repository
        val database = provideDatabase(this)
        val vocabRepository = VocabRepository(database)
        val ttsProvider = PlatformTTSProvider(this, scope)
        val sttProvider = PlatformSTTProvider(this, scope)
        val sm2 = SM2Algorithm()

        setContent {
            MaterialTheme {
                Surface {
                    MurajaaApp(
                        ttsProvider = ttsProvider,
                        sttProvider = sttProvider,
                        vocabRepository = vocabRepository,
                        scope = scope
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        scope.coroutineContext.cancelChildren()
        super.onDestroy()
    }
}