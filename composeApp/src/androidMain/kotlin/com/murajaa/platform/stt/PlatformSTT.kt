package com.murajaa.platform.stt

import android.content.Context
import com.murajaa.domain.stt.STTEngine
import com.murajaa.domain.stt.STTProvider
import com.murajaa.platform.PlatformContext
import kotlinx.coroutines.CoroutineScope

actual class PlatformSTTEngine actual constructor(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : STTEngine by AndroidSTTEngine(platformContext.context, scope) {
    constructor(context: Context, scope: CoroutineScope) : this(PlatformContext(context), scope)
}

actual class PlatformSTTProvider actual constructor(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : STTProvider {
    constructor(context: Context, scope: CoroutineScope) : this(PlatformContext(context), scope)

    private val androidEngine = AndroidSTTEngine(platformContext.context, scope)
    actual override val engine: STTEngine = androidEngine

    override fun initialize() {}

    override fun shutdown() {
        androidEngine.shutdown()
    }
}
