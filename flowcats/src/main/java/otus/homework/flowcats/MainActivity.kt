package otus.homework.flowcats

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val diContainer = DiContainer()
    private val catsViewModel by viewModels<CatsViewModel> { CatsViewModelFactory(diContainer.repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val view = layoutInflater.inflate(R.layout.activity_main, null) as CatsView
        setContentView(view)

        lifecycleScope.launch {
            Log.d(TAG, "Starting to collect catsStateFlow")
            catsViewModel.catsStateFlow
                .filterNotNull()
                .collect { result ->
                    val fact = result.getOrNull()
                    if (fact != null) {
                        Log.d(TAG, "Fact received: $fact")
                        view.populate(fact)
                    } else {
                        val error = result.exceptionOrNull()
                        if (error != null) {
                            Log.e(TAG, "Error loading cat fact", error)
                        }
                        showErrorToast()
                    }
                }
        }
    }

    private fun showErrorToast() {
        return Toast.makeText(
            applicationContext,
            R.string.some_error_occurs,
            Toast.LENGTH_SHORT
        )
            .show()
    }
}

private const val TAG = "MainActivity"