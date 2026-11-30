package com.zc.phonoplayer.core.common.coroutines

import javax.inject.Qualifier

/**
 * Qualifies an injected `CoroutineDispatcher`, so classes don't hard-code
 * `Dispatchers.IO` and tests can pass a test dispatcher.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
public annotation class Dispatcher(val dispatcher: PhonoDispatchers)
