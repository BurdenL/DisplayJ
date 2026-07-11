package com.jerryteam.displayj

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jerryteam.displayj.label.GaidProvider
import com.jerryteam.displayj.label.LabelApplier
import com.jerryteam.displayj.label.LabelNotifier
import com.jerryteam.displayj.label.LabelStore
import com.jerryteam.displayj.ui.theme.DisplayJTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DisplayJTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LabelScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun LabelScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var text by rememberSaveable { mutableStateOf(LabelStore.load(context) ?: "") }
    var pendingApplyText by remember { mutableStateOf<String?>(null) }
    var isFetchingGaid by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        pendingApplyText?.let { applyLabel(context, it) }
        pendingApplyText = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.label_input_hint)) },
            minLines = 3
        )
        OutlinedButton(
            onClick = {
                isFetchingGaid = true
                coroutineScope.launch {
                    when (val result = GaidProvider.fetch(context)) {
                        is GaidProvider.Result.Success -> {
                            text = if (text.isBlank()) result.gaid else "$text\n${result.gaid}"
                        }

                        is GaidProvider.Result.Failure -> {
                            Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                    isFetchingGaid = false
                }
            },
            enabled = !isFetchingGaid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(if (isFetchingGaid) R.string.gaid_fetching else R.string.gaid_button))
        }
        Button(
            onClick = {
                val label = text.trim()
                if (label.isEmpty()) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.apply_empty_error),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !LabelNotifier.hasNotificationPermission(context)
                ) {
                    pendingApplyText = label
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    applyLabel(context, label)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.apply_button))
        }
    }
}

private fun applyLabel(context: Context, text: String) {
    LabelApplier.apply(context, text)
    Toast.makeText(context, context.getString(R.string.apply_success), Toast.LENGTH_SHORT).show()
}
