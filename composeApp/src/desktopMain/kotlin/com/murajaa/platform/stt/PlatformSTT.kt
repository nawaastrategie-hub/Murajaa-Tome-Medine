package com.murajaa.platform.stt

import com.murajaa.domain.stt.STTEngine
import com.murajaa.domain.stt.STTProvider
import com.murajaa.platform.PlatformContext
import kotlinx.coroutines.CoroutineScope

actual class PlatformSTTEngine actual constructor(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : STTEngine by DesktopSTTEngine(scope) {
    constructor(scope: CoroutineScope) : this(PlatformContext(), scope)
}

actual class PlatformSTTProvider actual constructor(
    platformContext: PlatformContext,
    scope: CoroutineScope,
) : STTProvider {
    constructor(scope: CoroutineScope) : this(PlatformContext(), scope)

    actual override val engine: STTEngine = PlatformSTTEngine(platformContext, scope)

    override fun initialize() {}
    override fun shutdown() {}
}
