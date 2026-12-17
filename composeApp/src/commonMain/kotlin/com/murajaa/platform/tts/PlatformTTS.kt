package com.murajaa.platform.tts

import com.murajaa.domain.tts.TTSEngine
import com.murajaa.domain.tts.TTSProvider
import com.murajaa.platform.PlatformContext
import kotlinx.coroutines.CoroutineScope

expect class PlatformTTSEngine(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : TTSEngine

expect class PlatformTTSProvider(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : TTSProvider {
    override val engine: TTSEngine
}
