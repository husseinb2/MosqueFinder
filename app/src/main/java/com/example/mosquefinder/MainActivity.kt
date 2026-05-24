package com.example.mosquefinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mosquefinder.ui.MapScreen
import com.example.mosquefinder.ui.MosqueDetailScreen
import com.example.mosquefinder.ui.MosqueFormScreen
import com.example.mosquefinder.ui.MosqueViewModel
import com.example.mosquefinder.ui.theme.MosqueFinderTheme

/** Lightweight, in-memory navigation between the three screens. */
private sealed interface Screen {
    data object Map : Screen
    data class Form(val mosqueId: Long?, val lat: Double, val lng: Double) : Screen
    data class Detail(val mosqueId: Long) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MosqueFinderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppRoot()
                }
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val viewModel: MosqueViewModel = viewModel()
    val mosques by viewModel.mosques.collectAsStateWithLifecycle()

    var screen by remember { mutableStateOf<Screen>(Screen.Map) }

    // Photo picker plumbing: store the requesting callback, launch, then deliver.
    var pendingPhotoCallback by remember { mutableStateOf<((String?) -> Unit)?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        val callback = pendingPhotoCallback
        pendingPhotoCallback = null
        if (uri != null) viewModel.savePhoto(uri) { path -> callback?.invoke(path) }
        else callback?.invoke(null)
    }
    val onPickPhoto: (onResult: (String?) -> Unit) -> Unit = { cb ->
        pendingPhotoCallback = cb
        photoPicker.launch("image/*")
    }

    when (val current = screen) {
        is Screen.Map -> {
            MapScreen(
                mosques = mosques,
                onAddMosque = { lat, lng -> screen = Screen.Form(null, lat, lng) },
                onMosqueClick = { id -> screen = Screen.Detail(id) }
            )
        }

        is Screen.Form -> {
            val existing = current.mosqueId?.let { viewModel.mosqueById(it) }
            BackHandler {
                screen = if (current.mosqueId != null) Screen.Detail(current.mosqueId)
                else Screen.Map
            }
            MosqueFormScreen(
                existing = existing,
                lat = current.lat,
                lng = current.lng,
                onSave = { mosque -> viewModel.save(mosque) { id -> screen = Screen.Detail(id) } },
                onBack = {
                    screen = if (current.mosqueId != null) Screen.Detail(current.mosqueId)
                    else Screen.Map
                },
                onPickPhoto = onPickPhoto
            )
        }

        is Screen.Detail -> {
            val mosque = viewModel.mosqueById(current.mosqueId)
            if (mosque == null) {
                // Was deleted (or not yet loaded) — fall back to the map.
                screen = Screen.Map
            } else {
                BackHandler { screen = Screen.Map }
                MosqueDetailScreen(
                    mosque = mosque,
                    onBack = { screen = Screen.Map },
                    onEdit = {
                        screen = Screen.Form(mosque.id, mosque.latitude, mosque.longitude)
                    },
                    onDelete = {
                        viewModel.delete(mosque)
                        screen = Screen.Map
                    }
                )
            }
        }
    }
}
