package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val mutableState = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = mutableState

    private val lock = Any()
    private var started = false
    private var requestInProgress = false

    fun start() {
        synchronized(lock) {
            if (started || requestInProgress) return
            started = true
            requestInProgress = true
        }
        loadInitial()
    }

    fun retry() {
        synchronized(lock) {
            if (requestInProgress || mutableState.value !is PassScreenState.InitialError) return
            requestInProgress = true
            mutableState.value = PassScreenState.InitialLoading
        }
        loadInitial()
    }

    fun refresh() {
        synchronized(lock) {
            val current = mutableState.value
            if (requestInProgress || current !is PassScreenState.Content) return
            requestInProgress = true
            mutableState.value = current.copy(isRefreshing = true)
        }

        scope.launch {
            val result = loadResult()
            synchronized(lock) {
                val previous = mutableState.value as? PassScreenState.Content
                if (previous != null) {
                    mutableState.value = if (result.isSuccess) {
                        PassScreenState.Content(
                            data = result.getOrThrow(),
                            isRefreshing = false,
                            isOffline = false
                        )
                    } else {
                        previous.copy(isRefreshing = false, isOffline = true)
                    }
                }
                requestInProgress = false
            }
        }
    }

    private fun loadInitial() {
        scope.launch {
            val result = loadResult()
            synchronized(lock) {
                mutableState.value = result.fold(
                    onSuccess = { data ->
                        PassScreenState.Content(data, isRefreshing = false, isOffline = false)
                    },
                    onFailure = { error ->
                        PassScreenState.InitialError(
                            error.message?.takeIf { it.isNotBlank() }
                                ?: "Не удалось загрузить пропуск"
                        )
                    }
                )
                requestInProgress = false
            }
        }
    }

    private suspend fun loadResult() = try {
        repository.load()
    } catch (error: CancellationException) {
        throw error
    } catch (error: Throwable) {
        Result.failure(error)
    }
}
