package cz.fungisoft.coffeecompass2.activity.ui.comments

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.function.Consumer

import cz.fungisoft.coffeecompass2.activity.ui.compose.CoffeeCompassTheme

/** Java Activity bridge. Observation follows its lifecycle without adding a LiveData adapter dependency. */
object CommentsComposeContent {
    @JvmStatic
    fun install(
        activity: ComponentActivity,
        states: LiveData<CommentsUiState>,
        siteName: String,
        onNavigateUp: Runnable,
        onAdd: Runnable,
        onEdit: Consumer<String>,
        onDelete: Consumer<String>
    ) {
        activity.setContent {
            val owner = LocalLifecycleOwner.current
            var state by remember(states) { mutableStateOf(checkNotNull(states.value)) }
            DisposableEffect(states, owner) {
                val observer = Observer<CommentsUiState> { state = it }
                states.observe(owner, observer)
                onDispose { states.removeObserver(observer) }
            }
            CoffeeCompassTheme {
                CommentsScreen(state, siteName, onNavigateUp::run, onAdd::run,
                    onEdit = onEdit::accept, onDelete = onDelete::accept)
            }
        }
    }
}
