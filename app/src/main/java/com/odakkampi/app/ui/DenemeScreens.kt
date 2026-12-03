@file:OptIn(ExperimentalLayoutApi::class)

package com.odakkampi.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odakkampi.app.ads.BannerAd
import com.odakkampi.app.data.Deneme
import com.odakkampi.app.data.Exams
import com.odakkampi.app.data.Repo
import com.odakkampi.app.data.Section

@Composable
fun DenemeScreen(onAdd: () -> Unit) {
    val denemeler by Repo.denemeler.collectAsState()
    var toDelete by remember { mutableStateOf<Deneme?>(null) }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Denemeler", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Denemeni kitabından çöz, cevaplarını buraya gir; netlerini biz hesaplayalım.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp
                    )
                }
                if (denemeler.isEmpty()) {
                    item {
                        AppCard {
                            Text("Henüz deneme eklemedin", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "İlk denemeni ekle; netlerinin nasıl yükseldiğini burada grafik gibi takip edeceksin.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp
                            )
                        }
                    }
                }
                // Türlere göre gruplayıp her türde bir öncekiyle karşılaştır
                val byType = denemeler.groupBy { it.type }
                items(denemeler, key = { it.id }) { d ->
                    val sameType = byType[d.type].orEmpty().sortedBy { it.date }
                    val idx = sameType.indexOfFirst { it.id == d.id }
                    val prev = if (idx > 0) sameType[idx - 1] else null
                    DenemeCard(d, prev, onDelete = { toDelete = d })
                }
            }
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Deneme ekle") },
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
            )
        }
        BannerAd()
    }

    toDelete?.let { d ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Denemeyi sil") },
            text = { Text("\"${d.title}\" silinsin mi?") },
            confirmButton = { TextButton(onClick = { Repo.deleteDeneme(d.id); toDelete = null }) { Text("Sil") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun DenemeCard(d: Deneme, prev: Deneme?, onDelete: () -> Unit) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(d.title, fontWeight = FontWeight.Bold)
                Text("${d.type} · ${formatDate(d.date)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatNet(d.net), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                if (prev != null) {
                    val diff = d.net - prev.net
                    val up = diff >= 0
                    Text(
                        (if (up) "+" else "") + formatNet(diff) + " net",
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        color = if (up) Color(0xFF16794A) else Color(0xFFB42318)
                    )
                } else {
                    Text("net", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(8.dp))
        d.sections.forEach { s ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                Text(s.name, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text("${s.dogru}D ${s.yanlis}Y ${s.bos}B", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
                Text(formatNet(s.net), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun AddDenemeScreen(onDone: () -> Unit) {
    val profile by Repo.profile.collectAsState()
    val types = Exams.denemeTypes(profile.exam)
    var type by remember { mutableStateOf(types.first()) }
    var title by remember { mutableStateOf("") }
    val template = Exams.templates[type].orEmpty()
    val dogru = remember(type) { mutableStateListOf<String>().apply { repeat(template.size) { add("") } } }
    val yanlis = remember(type) { mutableStateListOf<String>().apply { repeat(template.size) { add("") } } }
    var error by remember { mutableStateOf<String?>(null) }

    fun num(s: String) = s.toIntOrNull() ?: 0
    val sections = template.mapIndexed { i, (name, total) ->
        Section(name, total, num(dogru.getOrElse(i) { "" }), num(yanlis.getOrElse(i) { "" }))
    }
    val totalNet = sections.sumOf { it.net }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(start = 4.dp, top = 8.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri") }
            Text("Deneme ekle", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                types.forEach { t -> FilterChip(selected = t == type, onClick = { type = t }, label = { Text(t) }) }
            }
            OutlinedTextField(
                value = title, onValueChange = { title = it.take(40) },
                label = { Text("Deneme adı (ör. 3. Türkiye geneli)") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            AppCard {
                Row {
                    Text("Ders", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text("Doğru", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(72.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Yanlış", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(72.dp))
                    Text("Net", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(48.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                }
                template.forEachIndexed { i, (name, total) ->
                    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(name, fontSize = 14.sp)
                            Text("$total soru", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        NumField(dogru[i]) { dogru[i] = it }
                        Spacer(Modifier.width(8.dp))
                        NumField(yanlis[i]) { yanlis[i] = it }
                        Text(
                            formatNet(sections[i].net), fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.width(48.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.End
                        )
                    }
                }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            Spacer(Modifier.height(8.dp))
        }
        Row(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Toplam net", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatNet(totalNet), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            Button(onClick = {
                val bad = sections.firstOrNull { it.dogru + it.yanlis > it.total }
                if (bad != null) {
                    error = "${bad.name}: doğru + yanlış, ${bad.total} soruyu geçemez."
                } else {
                    val now = System.currentTimeMillis()
                    Repo.addDeneme(
                        Deneme(
                            id = now, type = type,
                            title = title.ifBlank { "$type denemesi" },
                            date = now, sections = sections
                        )
                    )
                    onDone()
                }
            }, modifier = Modifier.height(52.dp)) { Text("Kaydet") }
        }
    }
}

@Composable
private fun NumField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> onChange(v.filter { it.isDigit() }.take(3)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.width(72.dp)
    )
}
