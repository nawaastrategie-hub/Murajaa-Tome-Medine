package com.murajaa.platform.tts

import android.content.Context
import com.murajaa.domain.tts.TTSEngine
import com.murajaa.domain.tts.TTSProvider
import com.murajaa.platform.PlatformContext
import kotlinx.coroutines.CoroutineScope

actual class PlatformTTSEngine actual constructor(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : TTSEngine by AndroidTTSEngine(platformContext.context, scope) {
    constructor(context: Context, scope: CoroutineScope) : this(PlatformContext(context), scope)
}

actual class PlatformTTSProvider actual constructor(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : TTSProvider {
    constructor(context: Context, scope: CoroutineScope) : this(PlatformContext(context), scope)

    private val androidEngine = AndroidTTSEngine(platformContext.context, scope)
    actual override val engine: TTSEngine = androidEngine

    override fun initialize() {}

    override fun shutdown() {
        androidEngine.shutdown()
    }
}
