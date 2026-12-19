package com.manvith.dopaminediet.core.common
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
interface DispatchersProvider { val io: CoroutineDispatcher; val main: CoroutineDispatcher }
class DefaultDispatchersProvider : DispatchersProvider {
    override val io = Dispatchers.IO
    override val main = Dispatchers.Main
}
