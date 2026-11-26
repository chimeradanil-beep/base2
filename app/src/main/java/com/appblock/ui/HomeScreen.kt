package com.appblock.ui

import android.content.Context
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.appblock.util.SystemSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(vm: MainViewModel) {
    val ctx = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()

    val visible = remember(state.apps, state.query) {
        val q = state.query.trim().lowercase()
        if (q.isEmpty()) state.apps else state.apps.filter { it.label.lowercase().contains(q) }
    }
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(Modifier.fillMaxSize().background(AppColors.Bg).statusBarsPadding()) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp + navBottom),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Appblock", color = AppColors.Text, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
            }
            item { StatusCard(state, vm, ctx) }
            item { PermissionsCard(state, ctx) }
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = vm::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Найти приложение") },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Accent,
                        unfocusedBorderColor = Color(0xFF2B3140),
                        focusedContainerColor = AppColors.Surface,
                        unfocusedContainerColor = AppColors.Surface,
                    ),
                )
            }
            if (state.loading) {
                item { Text("Загружаем список приложений…", color = AppColors.Muted) }
            } else if (visible.isEmpty()) {
                item { Text("Ничего не найдено. Измените запрос.", color = AppColors.Muted) }
            }
            items(visible, key = { it.pkg }) { app ->
                AppRow(app, app.pkg in state.blocked) { vm.setAppBlocked(app.pkg, it) }
            }
        }
    }
}

@Composable
private fun StatusCard(state: UiState, vm: MainViewModel, ctx: Context) {
    val (title, sub, color) = when {
        !state.blockingEnabled -> Triple("Блокировка выключена", "Приложения открываются как обычно", AppColors.Muted)
        !state.serviceEnabled -> Triple("Нужно разрешение", "Включите Appblock в специальных возможностях", AppColors.Warn)
        else -> Triple("Блокировка работает", "Заблокировано приложений: ${state.blocked.size}", AppColors.Ok)
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(AppColors.Surface).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                    Spacer(Modifier.size(10.dp))
                    Text(title, color = AppColors.Text, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(6.dp))
                Text(sub, color = AppColors.Muted, fontSize = 14.sp)
            }
            Switch(
                checked = state.blockingEnabled,
                onCheckedChange = {
                    vm.setBlockingEnabled(it)
                    if (it && !state.serviceEnabled) SystemSettings.openAccessibility(ctx)
                },
                colors = switchColors(),
            )
        }
        if (state.blockingEnabled && !state.serviceEnabled) {
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { SystemSettings.openAccessibility(ctx) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Accent),
                shape = RoundedCornerShape(12.dp),
            ) { Text("Открыть специальные возможности") }
        }
    }
}

@Composable
private fun PermissionsCard(state: UiState, ctx: Context) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(AppColors.Surface).padding(vertical = 8.dp, horizontal = 16.dp)
    ) {
        PermRow(
            title = "Специальные возможности",
            note = if (state.serviceEnabled) "Включено" else "Выключено, блокировка не работает",
            color = if (state.serviceEnabled) AppColors.Ok else AppColors.Warn,
            action = "Открыть",
            onClick = { SystemSettings.openAccessibility(ctx) },
        )
        PermRow(
            title = "Экономия заряда",
            note = if (state.batteryOk) "Без ограничений" else "Система может остановить службу",
            color = if (state.batteryOk) AppColors.Ok else AppColors.Warn,
            action = "Настроить",
            onClick = { SystemSettings.openBattery(ctx) },
        )
        PermRow(
            title = "Автозапуск",
            note = "Включите вручную: статус система не показывает",
            color = AppColors.Muted,
            action = "Открыть",
            onClick = { SystemSettings.openAutostart(ctx) },
        )
        OutlinedButton(
            onClick = { SystemSettings.openAppSettings(ctx) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
        ) { Text("Настройки приложения", color = AppColors.Text) }
    }
}

@Composable
private fun PermRow(title: String, note: String, color: Color, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = AppColors.Text, fontSize = 15.sp)
            Text(note, color = AppColors.Muted, fontSize = 12.sp)
        }
        TextButton(onClick = onClick) { Text(action, color = AppColors.Accent) }
    }
}

@Composable
private fun AppRow(app: AppItem, blocked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AppColors.Surface).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(app.pkg)
        Spacer(Modifier.size(14.dp))
        Column(Modifier.weight(1f)) {
            Text(app.label, color = AppColors.Text, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (blocked) "Заблокировано" else "Не блокируется",
                color = if (blocked) AppColors.Accent else AppColors.Muted,
                fontSize = 12.sp,
            )
        }
        Switch(checked = blocked, onCheckedChange = onChange, colors = switchColors())
    }
}

private object IconCache {
    private val cache = LruCache<String, ImageBitmap>(80)
    fun get(pkg: String): ImageBitmap? = cache.get(pkg)
    fun put(pkg: String, bmp: ImageBitmap) { cache.put(pkg, bmp) }
}

@Composable
private fun AppIcon(pkg: String) {
    val ctx = LocalContext.current
    val icon by produceState<ImageBitmap?>(initialValue = IconCache.get(pkg), key1 = pkg) {
        if (value == null) {
            val loaded = withContext(Dispatchers.IO) {
                runCatching { ctx.packageManager.getApplicationIcon(pkg).toBitmap(96, 96).asImageBitmap() }.getOrNull()
            }
            if (loaded != null) {
                IconCache.put(pkg, loaded)
                value = loaded
            }
        }
    }
    val bmp = icon
    if (bmp != null) {
        Image(bitmap = bmp, contentDescription = null, modifier = Modifier.size(40.dp))
    } else {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(AppColors.SurfaceHigh))
    }
}

@Composable
private fun switchColors() = SwitchDefaults.colors(
    checkedThumbColor = AppColors.Bg,
    checkedTrackColor = AppColors.Accent,
    uncheckedThumbColor = AppColors.Muted,
    uncheckedTrackColor = AppColors.SurfaceHigh,
    uncheckedBorderColor = Color(0xFF2B3140),
)
