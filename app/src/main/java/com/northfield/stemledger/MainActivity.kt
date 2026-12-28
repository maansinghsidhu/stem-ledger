package com.northfield.stemledger

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.stemledger.ui.StemLedgerApp
import com.northfield.stemledger.ui.StemLedgerViewModel
import com.northfield.stemledger.ui.StudioSideEffect
import com.northfield.stemledger.ui.theme.StemLedgerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: StemLedgerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            viewModel.handleIntentRoute(intent?.getStringExtra(EXTRA_INITIAL_TAB))
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }

            LaunchedEffect(viewModel) {
                viewModel.sideEffects.collect { effect ->
                    when (effect) {
                        is StudioSideEffect.ShowMessage -> {
                            snackbarHostState.showSnackbar(effect.message)
                        }
                        is StudioSideEffect.ShareText -> {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, effect.subject)
                                putExtra(Intent.EXTRA_TEXT, effect.body)
                            }
                            startActivity(Intent.createChooser(sendIntent, effect.subject))
                        }
                        is StudioSideEffect.ShareFile -> {
                            val uri = FileProvider.getUriForFile(
                                this@MainActivity,
                                "$packageName.fileprovider",
                                effect.file,
                            )
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = effect.mimeType
                                putExtra(Intent.EXTRA_SUBJECT, effect.subject)
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            startActivity(Intent.createChooser(sendIntent, effect.subject))
                        }
                    }
                }
            }

            StemLedgerTheme(dynamicColor = state.preferences.dynamicColorEnabled) {
                StemLedgerApp(
                    state = state,
                    snackbarHostState = snackbarHostState,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.handleIntentRoute(intent.getStringExtra(EXTRA_INITIAL_TAB))
    }

    companion object {
        const val EXTRA_INITIAL_TAB = "extra_initial_tab"
        const val TAB_COOLER = "cooler"
        const val TAB_NEW_RECIPE = "new_recipe"
    }
}
