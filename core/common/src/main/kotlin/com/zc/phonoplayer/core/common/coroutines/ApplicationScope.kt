package com.zc.phonoplayer.core.common.coroutines

import javax.inject.Qualifier

/**
 * Qualifies the app-wide `CoroutineScope`, for work and shared flows that
 * outlive a screen. It uses a `SupervisorJob` and the default dispatcher.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
public annotation class ApplicationScope
