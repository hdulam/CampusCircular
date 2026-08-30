package com.hdulam.campuscircularuvg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hdulam.campuscircularuvg.ui.theme.CampusCircularUVGTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusCircularUVGTheme {
                CampusCircularScreen()
            }
        }
    }
}

@Composable
fun CampusCircularScreen(modifier: Modifier = Modifier) {
    var resources by remember { mutableStateOf(sampleResources()) }
    var selectedCategory by remember { mutableStateOf("Cualquiera") }
    var availableOnly by remember { mutableStateOf(false) }

    val categories = resources.map { it.category }.distinct()
    val visibleResources = filterResources(resources, selectedCategory, availableOnly)

    CampusCircularContent(
        visibleResources = visibleResources,
        categories = categories,
        selectedCategory = selectedCategory,
        availableOnly = availableOnly,
        onCategorySelected = { category -> selectedCategory = category },
        onAvailableOnlyChange = { value -> availableOnly = value },
        onResourceRequested = { id ->
            resources = resources.map { resource ->
                if (resource.id == id) resource.copy(isAvailable = false) else resource
            }
        },
        modifier = modifier
    )
}

@Composable
fun CampusCircularContent(
    visibleResources: List<Resource>,
    categories: List<String>,
    selectedCategory: String,
    availableOnly: Boolean,
    onCategorySelected: (String) -> Unit,
    onAvailableOnlyChange: (Boolean) -> Unit,
    onResourceRequested: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val counts = countByCategory(visibleResources)
    val availableCount = visibleResources.count { it.isAvailable }
    val categorySummary = counts.entries.map { "${it.key}: ${it.value}" }.joinToString(" · ")

    Column() {
        Text(text = "Campus Circular")
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "${visibleResources.size} recursos visibles · $availableCount disponibles")
        if (categorySummary.isNotEmpty()) {
            Text(text = categorySummary)
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            val allCategories = listOf("Cualquiera") + categories
            allCategories.forEach { category ->
                Button(
                    onClick = { onCategorySelected(category) },
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(if (category == selectedCategory) "• $category" else category)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = { onAvailableOnlyChange(!availableOnly) }) {
            Text(if (availableOnly) "Solo disponibles: SI" else "Solo disponibles: NO")
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (visibleResources.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay items para los filtros seleccionados")
            }
        } else {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                visibleResources.forEach { resource ->
                    ResourceCard(
                        resource = resource,
                        onRequest = { onResourceRequested(resource.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ResourceCard(
    resource: Resource,
    onRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().padding(12.dp)) {
        Text(text = resource.name)
        Text(text = "Categoría: ${resource.category}")
        Text(text = "Prestador: ${resource.lender}")
        Text(text = "Nota: ${resource.displayNote()}")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = if (resource.isAvailable) "Estado: Disponible" else "Estado: No disponible")
            Button(onClick = onRequest, enabled = resource.isAvailable) {
                Text("Solicitar")
            }
        }
    }
}