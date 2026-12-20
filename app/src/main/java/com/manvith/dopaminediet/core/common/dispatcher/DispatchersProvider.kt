package com.manvith.dopaminediet.core.common.dispatcher

import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Provides coroutine dispatchers used by application and data-layer operations.
 *
 * Depend on this abstraction instead of referencing [Dispatchers] directly
 * in classes that need to switch execution contexts. Tests can supply
 * deterministic test dispatchers through this interface.
 */
interface DispatchersProvider {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}

/**
 * Production dispatcher provider backed by the standard Kotlin coroutine dispatchers.
 */
class DefaultDispatchersProvider @Inject constructor() : DispatchersProvider {
    override val main: CoroutineDispatcher
        get() = Dispatchers.Main

    override val io: CoroutineDispatcher
        get() = Dispatchers.IO

    override val default: CoroutineDispatcher
        get() = Dispatchers.Default
}
