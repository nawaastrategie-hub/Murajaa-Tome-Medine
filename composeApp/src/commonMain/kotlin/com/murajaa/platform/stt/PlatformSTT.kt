package com.murajaa.platform.stt

import com.murajaa.domain.stt.STTEngine
import com.murajaa.domain.stt.STTProvider
import com.murajaa.platform.PlatformContext
import kotlinx.coroutines.CoroutineScope

expect class PlatformSTTEngine(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : STTEngine

expect class PlatformSTTProvider(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : STTProvider {
    override val engine: STTEngine
}
