package com.murajaa.platform.tts

import com.murajaa.domain.tts.TTSEngine
import com.murajaa.domain.tts.TTSProvider
import com.murajaa.platform.PlatformContext
import kotlinx.coroutines.CoroutineScope

actual class PlatformTTSEngine actual constructor(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : TTSEngine by DesktopTTSEngine(scope) {
    constructor(scope: CoroutineScope) : this(PlatformContext(), scope)
}

actual class PlatformTTSProvider actual constructor(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : TTSProvider {
    constructor(scope: CoroutineScope) : this(PlatformContext(), scope)

    actual override val engine: TTSEngine = PlatformTTSEngine(platformContext, scope)

    override fun initialize() {}
    override fun shutdown() {}
}
