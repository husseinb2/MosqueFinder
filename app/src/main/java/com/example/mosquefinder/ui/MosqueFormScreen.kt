package com.example.mosquefinder.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mosquefinder.data.CalculationMethod
import com.example.mosquefinder.data.Mosque
import com.example.mosquefinder.data.SchoolOfThought

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MosqueFormScreen(
    existing: Mosque?,
    lat: Double,
    lng: Double,
    onSave: (Mosque) -> Unit,
    onBack: () -> Unit,
    onPickPhoto: (onResult: (String?) -> Unit) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var school by remember { mutableStateOf(existing?.schoolOfThought ?: SchoolOfThought.OTHER) }
    var method by remember { mutableStateOf(existing?.calculationMethod ?: CalculationMethod.MWL) }
    var khutbah by remember { mutableStateOf(existing?.khutbahTime ?: "") }
    var ladies by remember { mutableStateOf(existing?.ladiesSection ?: false) }
    var madrassah by remember { mutableStateOf(existing?.madrassah ?: false) }
    var imam by remember { mutableStateOf(existing?.imamProfile ?: "") }
    var parking by remember { mutableStateOf(existing?.parking ?: false) }
    var youtube by remember { mutableStateOf(existing?.youtube ?: "") }
    var phone by remember { mutableStateOf(existing?.presidentPhone ?: "") }
    var photoPath by remember { mutableStateOf(existing?.photoPath) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existing == null) "Add mosque" else "Edit mosque") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Location: %.5f, %.5f".format(
                    existing?.latitude ?: lat,
                    existing?.longitude ?: lng
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Mosque name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            EnumDropdown(
                label = "School of thought",
                options = SchoolOfThought.entries,
                selected = school,
                optionLabel = { it.label },
                onSelected = { school = it }
            )

            EnumDropdown(
                label = "Prayer time calculation",
                options = CalculationMethod.entries,
                selected = method,
                optionLabel = { it.label },
                onSelected = { method = it }
            )

            OutlinedTextField(
                value = khutbah,
                onValueChange = { khutbah = it },
                label = { Text("Khutbah / Jumu'ah time") },
                placeholder = { Text("e.g. 13:15") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            SwitchRow("Ladies' section for congregation", ladies) { ladies = it }
            SwitchRow("Madrassah", madrassah) { madrassah = it }
            SwitchRow("Parking available", parking) { parking = it }

            HorizontalDivider()

            OutlinedTextField(
                value = imam,
                onValueChange = { imam = it },
                label = { Text("Imam profile") },
                placeholder = { Text("Name, background, languages…") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = youtube,
                onValueChange = { youtube = it },
                label = { Text("YouTube channel / link") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("President's mobile number") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = { onPickPhoto { saved -> if (saved != null) photoPath = saved } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.AddAPhoto, contentDescription = null)
                Spacer(Modifier.height(0.dp))
                Text(
                    if (photoPath == null) "  Add a photo of the mosque" else "  Photo added — tap to replace",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    val mosque = (existing ?: Mosque(
                        name = "",
                        latitude = lat,
                        longitude = lng
                    )).copy(
                        name = name.trim(),
                        schoolOfThought = school,
                        calculationMethod = method,
                        khutbahTime = khutbah.trim(),
                        ladiesSection = ladies,
                        madrassah = madrassah,
                        imamProfile = imam.trim(),
                        parking = parking,
                        photoPath = photoPath,
                        youtube = youtube.trim(),
                        presidentPhone = phone.trim()
                    )
                    if (mosque.name.isNotEmpty()) onSave(mosque)
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (existing == null) "Save mosque" else "Update mosque")
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> EnumDropdown(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = optionLabel(selected),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
