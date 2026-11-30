package com.zc.phonoplayer.core.common.coroutines

/** The dispatchers that can be injected with [Dispatcher]. */
public enum class PhonoDispatchers {
    /** CPU work: sorting, grouping, mapping large lists. */
    Default,

    /** Blocking I/O: content provider queries, files. */
    IO,
}
