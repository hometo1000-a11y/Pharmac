package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MedicineEntity
import com.example.ui.components.MedicineListCard
import com.example.ui.components.TouchSafeChip
import com.example.ui.model.pharmacyCategories
import com.example.ui.theme.BackgroundWarm
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    medicines: List<MedicineEntity>,
    onBack: () -> Unit,
    onSelectCategory: (String, String) -> Unit,
) {
    BackHandler(onBack = onBack)
    var selectedFilter by remember { mutableStateOf("all") }

    val counts = remember(medicines) {
        medicines.groupingBy { it.categoryId }.eachCount()
    }

    val visibleCategories = remember(selectedFilter) {
        when (selectedFilter) {
            "chronic" -> pharmacyCategories.filter { it.id in listOf("diabetes_heart", "health_conditions", "devices", "bone_joint") }
            "wellness" -> pharmacyCategories.filter { it.id in listOf("personal_care", "skin_care", "hair_care", "body_care", "baby_mom") }
            else -> pharmacyCategories
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
    ) {
        TopAppBar(
            title = {
                Text(
                    "Shop by Category",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("categories_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { TouchSafeChip("All (12)", selectedFilter == "all", { selectedFilter = "all" }) }
            item { TouchSafeChip("Chronic & Devices", selectedFilter == "chronic", { selectedFilter = "chronic" }) }
            item { TouchSafeChip("Daily Wellness", selectedFilter == "wellness", { selectedFilter = "wellness" }) }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = androidx.compose.ui.graphics.Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, OutlineLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Healthcare Essentials", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = DeepNavy)
                            Text("100% genuine medicines & wellness products", style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                        }
                        Image(
                            painter = painterResource(id = R.drawable.sticker_essentials),
                            contentDescription = "Healthcare essentials",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }
            }
            // 4-column category grid rows matching the brief
            val rows = visibleCategories.chunked(4)
            items(rows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { cat ->
                        val itemCount = counts[cat.id] ?: 0
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectCategory(cat.id, cat.title) }
                                .padding(vertical = 4.dp)
                                .testTag("category_tile_${cat.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(cat.bgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = cat.title,
                                    tint = cat.tintColor,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = cat.shortTitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DeepNavy,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$itemCount item${if (itemCount == 1) "" else "s"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NavyMuted,
                                maxLines = 1
                            )
                        }
                    }
                    repeat(4 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }

            item {
                Text(
                    "Browse Subcategories",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DeepNavy
                )
            }

            items(visibleCategories) { cat ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectCategory(cat.id, cat.title) },
                    shape = RoundedCornerShape(16.dp),
                    color = BackgroundWarm,
                    border = BorderStroke(1.dp, OutlineLight)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(cat.bgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(cat.icon, contentDescription = null, tint = cat.tintColor)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepNavy)
                            Text(
                                cat.subcategories.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = NavyMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(color = SurfaceWhite, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "${counts[cat.id] ?: 0}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = CoralPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    query: String,
    medicines: List<MedicineEntity>,
    cartQuantities: Map<Int, Int>,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onOpenProductDetail: (Int) -> Unit,
    onAddToCart: (MedicineEntity) -> Unit,
    onDecrementCart: (Int) -> Unit,
) {
    BackHandler(onBack = onBack)
    var searchMode by remember { mutableStateOf("All") }

    val filtered = remember(query, medicines, searchMode) {
        val q = query.trim().lowercase()
        medicines.filter { med ->
            if (q.isEmpty()) true
            else when (searchMode) {
                "Salt" -> med.composition.lowercase().contains(q)
                "Brand" -> med.name.lowercase().contains(q)
                "Maker" -> med.manufacturer.lowercase().contains(q)
                else -> med.name.lowercase().contains(q) ||
                    med.composition.lowercase().contains(q) ||
                    med.manufacturer.lowercase().contains(q)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm)
    ) {
        Surface(color = SurfaceWhite, shadowElevation = 2.dp) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_input_field"),
                        placeholder = { Text("Search Dolo, Metformin, Cipla…") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = CoralPrimary) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoralPrimary,
                            unfocusedBorderColor = OutlineLight
                        )
                    )
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(start = 8.dp)
                ) {
                    items(listOf("All", "Salt", "Brand", "Maker")) { mode ->
                        TouchSafeChip(mode, searchMode == mode, { searchMode = mode })
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = NavyMuted, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("No medicines matched \"$query\"", style = MaterialTheme.typography.titleMedium, color = DeepNavy)
                    Text("Try searching by salt like Paracetamol or Metformin.", style = MaterialTheme.typography.bodySmall, color = NavyMuted)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "${filtered.size} results found",
                        style = MaterialTheme.typography.labelMedium,
                        color = NavyMuted
                    )
                }
                items(filtered, key = { it.id }) { med ->
                    MedicineListCard(
                        medicine = med,
                        quantity = cartQuantities[med.id] ?: 0,
                        onClick = { onOpenProductDetail(med.id) },
                        onAdd = { onAddToCart(med) },
                        onDecrement = { onDecrementCart(med.id) }
                    )
                }
            }
        }
    }
}
