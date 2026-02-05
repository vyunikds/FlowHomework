package otus.homework.flowcats

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch

class CatsViewModel(
    private val catsRepository: CatsRepository
) : ViewModel() {

    private val _catsStateFlow = MutableStateFlow<Result<Fact>?>(null)
    val catsStateFlow: StateFlow<Result<Fact>?> = _catsStateFlow.asStateFlow()

    init {
        Log.d(TAG, "Starting to listen for cat facts")
        viewModelScope.launch {
            catsRepository.listenForCatFacts()
                .flowOn(Dispatchers.IO)
                .catch { e ->
                    Log.e(TAG, "Error while listening for cat facts", e)
                    _catsStateFlow.emit(Result.failure(e))
                }
                .collect { fact ->
                    Log.d(TAG, "Received new cat fact: $fact")
                    _catsStateFlow.emit(Result.success(fact))
                }
        }
    }
}

class CatsViewModelFactory(private val catsRepository: CatsRepository) :
    ViewModelProvider.NewInstanceFactory() {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CatsViewModel::class.java)) {
            Log.d(TAG, "Creating instance of CatsViewModel")
            return CatsViewModel(catsRepository) as T
        }
        val message = "Unknown ViewModel class: ${modelClass.name}"
        Log.e(TAG, message)
        throw IllegalArgumentException(message)
    }
}

private const val TAG = "CatsViewModel"
