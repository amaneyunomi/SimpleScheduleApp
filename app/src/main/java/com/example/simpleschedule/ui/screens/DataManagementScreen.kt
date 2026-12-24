package com.example.simpleschedule.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simpleschedule.ui.miuix.LocalUseMiuix
import com.example.simpleschedule.ui.miuix.StyleDialog
import com.example.simpleschedule.ui.theme.*
import com.example.simpleschedule.viewmodel.ScheduleViewModel
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.SmallTitle as MiuixSmallTitle
import top.yukonga.miuix.kmp.basic.TabRowWithContour as MiuixTabRowWithContour
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun DataSectionTitle(title: String, textColor: Color) {
    if (LocalUseMiuix.current) {
        MiuixSmallTitle(text = title)
    } else {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = textColor.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun DataCard(
    surfaceColor: Color,
    borderColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    if (LocalUseMiuix.current) {
        MiuixCard(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = PaddingValues(16.dp),
            content = content
        )
    } else {
        Surface(
            color = surfaceColor,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(0.5.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

@Composable
private fun DataTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    if (LocalUseMiuix.current) {
        MiuixTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            useLabelAsPlaceholder = true,
            singleLine = true,
            modifier = modifier,
            insideMargin = DpSize(12.dp, 12.dp),
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon
        )
    } else {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it) } },
            singleLine = true,
            modifier = modifier,
            shape = RoundedCornerShape(10.dp),
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon
        )
    }
}

@Composable
private fun DataActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isPrimary: Boolean = false,
    isTonal: Boolean = false,
    shapeRadius: Int = 10,
) {
    if (LocalUseMiuix.current) {
        MiuixButton(
            onClick = onClick,
            modifier = modifier,
            cornerRadius = 12.dp,
            insideMargin = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            colors = if (isPrimary) MiuixButtonDefaults.buttonColorsPrimary() else MiuixButtonDefaults.buttonColors()
        ) {
            if (icon != null) {
                MiuixIcon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            MiuixText(text, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    } else if (isPrimary) {
        Button(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(shapeRadius.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(text, fontSize = if (shapeRadius >= 12) 13.sp else 12.sp)
        }
    } else if (isTonal) {
        Button(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(shapeRadius.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(text, fontSize = if (shapeRadius >= 12) 13.sp else 12.sp)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(shapeRadius.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(text, fontSize = if (shapeRadius >= 12) 13.sp else 12.sp)
        }
    }
}

@Composable
fun DataManagementContent(
    viewModel: ScheduleViewModel,
    isDark: Boolean
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val useMiuix = LocalUseMiuix.current

    val textColor = if (isDark) TextDark else TextLight
    val borderColor = if (isDark) BorderDark else BorderLight
    val surfaceColor = if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5)
    val accent = LocalAccentColor.current ?: if (isDark) Color.White else Color.Black

    // WebDAV Settings state
    val savedWebdavUrl by viewModel.webdavUrl.collectAsState()
    val savedWebdavUsername by viewModel.webdavUsername.collectAsState()
    val savedWebdavPassword by viewModel.webdavPassword.collectAsState()
    val savedWebdavRemotePath by viewModel.webdavRemotePath.collectAsState()

    var webdavUrl by remember(savedWebdavUrl) { mutableStateOf(savedWebdavUrl) }
    var webdavUsername by remember(savedWebdavUsername) { mutableStateOf(savedWebdavUsername) }
    var webdavPassword by remember(savedWebdavPassword) { mutableStateOf(savedWebdavPassword) }
    var webdavRemotePath by remember(savedWebdavRemotePath) { mutableStateOf(savedWebdavRemotePath) }
    var showWebdavPassword by remember { mutableStateOf(false) }

    // SMB Settings state
    val savedSmbHost by viewModel.smbHost.collectAsState()
    val savedSmbPort by viewModel.smbPort.collectAsState()
    val savedSmbShare by viewModel.smbShare.collectAsState()
    val savedSmbUsername by viewModel.smbUsername.collectAsState()
    val savedSmbPassword by viewModel.smbPassword.collectAsState()
    val savedSmbDomain by viewModel.smbDomain.collectAsState()
    val savedSmbRemotePath by viewModel.smbRemotePath.collectAsState()

    var smbHost by remember(savedSmbHost) { mutableStateOf(savedSmbHost) }
    var smbPortStr by remember(savedSmbPort) { mutableStateOf(savedSmbPort.toString()) }
    var smbShare by remember(savedSmbShare) { mutableStateOf(savedSmbShare) }
    var smbUsername by remember(savedSmbUsername) { mutableStateOf(savedSmbUsername) }
    var smbPassword by remember(savedSmbPassword) { mutableStateOf(savedSmbPassword) }
    var smbDomain by remember(savedSmbDomain) { mutableStateOf(savedSmbDomain) }
    var smbRemotePath by remember(savedSmbRemotePath) { mutableStateOf(savedSmbRemotePath) }
    var showSmbPassword by remember { mutableStateOf(false) }

    val lastBackupTime by viewModel.lastBackupTime.collectAsState()

    var selectedCloudTab by remember { mutableIntStateOf(0) } // 0: WebDAV, 1: SMB
    var isLoading by remember { mutableStateOf(false) }
    var loadingText by remember { mutableStateOf("正在处理...") }

    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    var showImportConfirmDialog by remember { mutableStateOf(false) }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    // SAF Launchers
    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        uri?.let {
            val content = pendingExportJson ?: return@let
            try {
                context.contentResolver.openOutputStream(it)?.use { os ->
                    os.write(content.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(context, "文件导出成功！", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "导出失败: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            } finally {
                pendingExportJson = null
            }
        }
    }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val content = context.contentResolver.openInputStream(it)?.use { ins ->
                    ins.bufferedReader(Charsets.UTF_8).readText()
                }
                if (!content.isNullOrBlank()) {
                    pendingImportJson = content
                    showImportConfirmDialog = true
                } else {
                    Toast.makeText(context, "所选文件内容为空", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "读取文件失败: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (useMiuix) 0.dp else 20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            DataSectionTitle("本地数据备份与恢复", textColor)

            DataCard(surfaceColor = surfaceColor, borderColor = borderColor) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (useMiuix) {
                        MiuixIcon(Icons.Rounded.SaveAlt, contentDescription = null, tint = MiuixTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        MiuixText("本地导出 JSON", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                    } else {
                        Icon(Icons.Rounded.SaveAlt, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("本地导出 JSON", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DataActionButton(
                        text = "导出全量备份",
                        icon = Icons.Rounded.FileDownload,
                        shapeRadius = 12,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            coroutineScope.launch {
                                val dateStr = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                                pendingExportJson = viewModel.exportFullBackupJson()
                                exportFileLauncher.launch("simpleschedule_full_backup_$dateStr.json")
                            }
                        }
                    )
                    DataActionButton(
                        text = "仅导出当前课表",
                        icon = Icons.Rounded.IosShare,
                        shapeRadius = 12,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            coroutineScope.launch {
                                val dateStr = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                                pendingExportJson = viewModel.exportCurrentScheduleJson()
                                exportFileLauncher.launch("simpleschedule_courses_$dateStr.json")
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                if (useMiuix) {
                    MiuixHorizontalDivider()
                } else {
                    HorizontalDivider(color = borderColor.copy(alpha = 0.5f))
                }
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (useMiuix) {
                        MiuixIcon(Icons.Rounded.FileUpload, contentDescription = null, tint = MiuixTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        MiuixText("本地导入 JSON", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                    } else {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("本地导入 JSON", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (useMiuix) {
                    MiuixButton(
                        onClick = { importFileLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = MiuixButtonDefaults.buttonColorsPrimary()
                    ) {
                        MiuixIcon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        MiuixText("选择本地 JSON 文件恢复", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { importFileLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.15f), contentColor = accent)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("选择本地 JSON 文件恢复", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // --- Section 2: 云端备份 (WebDAV / SMB) ---
            Spacer(modifier = Modifier.height(20.dp))
            DataSectionTitle("云端备份与同步", textColor)

            DataCard(surfaceColor = surfaceColor, borderColor = borderColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (useMiuix) {
                            MiuixIcon(Icons.Rounded.CloudSync, contentDescription = null, tint = MiuixTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            MiuixText("云存储设置", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onSurface)
                        } else {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("云存储设置", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                        }
                    }
                    if (lastBackupTime.isNotEmpty()) {
                        if (useMiuix) {
                            MiuixText("上次云备份: $lastBackupTime", fontSize = 11.sp, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        } else {
                            Text("上次云备份: $lastBackupTime", fontSize = 11.sp, color = textColor.copy(alpha = 0.5f))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Segmented Tabs: WebDAV vs SMB
                if (useMiuix) {
                    MiuixTabRowWithContour(
                        tabs = listOf("WebDAV", "SMB 局域网"),
                        selectedTabIndex = selectedCloudTab,
                        onTabSelected = { selectedCloudTab = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isDark) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selectedCloudTab == 0) accent.copy(alpha = 0.2f) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedCloudTab = 0 }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Cloud, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (selectedCloudTab == 0) accent else textColor)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WebDAV", fontSize = 14.sp, fontWeight = if (selectedCloudTab == 0) FontWeight.Bold else FontWeight.Normal, color = if (selectedCloudTab == 0) accent else textColor)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selectedCloudTab == 1) accent.copy(alpha = 0.2f) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedCloudTab = 1 }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Lan, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (selectedCloudTab == 1) accent else textColor)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("SMB 局域网", fontSize = 14.sp, fontWeight = if (selectedCloudTab == 1) FontWeight.Bold else FontWeight.Normal, color = if (selectedCloudTab == 1) accent else textColor)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedCloudTab == 0) {
                    // --- WebDAV Configuration ---
                    DataTextField(
                        value = webdavUrl,
                        onValueChange = { webdavUrl = it },
                        label = "WebDAV 服务器地址",
                        placeholder = "https://dav.jianguoyun.com/dav/",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    DataTextField(
                        value = webdavRemotePath,
                        onValueChange = { webdavRemotePath = it },
                        label = "云端文件保存路径",
                        placeholder = "SimpleSchedule/backup.json",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DataTextField(
                            value = webdavUsername,
                            onValueChange = { webdavUsername = it },
                            label = "用户名",
                            modifier = Modifier.weight(1f)
                        )
                        DataTextField(
                            value = webdavPassword,
                            onValueChange = { webdavPassword = it },
                            label = if (useMiuix) "密码" else "密码/应用授权码",
                            visualTransformation = if (showWebdavPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                if (useMiuix) {
                                    MiuixIconButton(onClick = { showWebdavPassword = !showWebdavPassword }) {
                                        MiuixIcon(if (showWebdavPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null)
                                    }
                                } else {
                                    IconButton(onClick = { showWebdavPassword = !showWebdavPassword }) {
                                        Icon(if (showWebdavPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // WebDAV Actions
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DataActionButton(
                            text = "测试连接",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.saveWebDavSettings(webdavUrl, webdavUsername, webdavPassword, webdavRemotePath)
                                isLoading = true
                                loadingText = "正在测试 WebDAV 连接..."
                                viewModel.testWebDavConnection(webdavUrl, webdavUsername, webdavPassword, webdavRemotePath) { _, msg ->
                                    isLoading = false
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                        DataActionButton(
                            text = "云端备份",
                            icon = Icons.Rounded.CloudUpload,
                            isPrimary = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.saveWebDavSettings(webdavUrl, webdavUsername, webdavPassword, webdavRemotePath)
                                isLoading = true
                                loadingText = "正在导出备份到 WebDAV 云端..."
                                viewModel.backupToWebDav { _, msg ->
                                    isLoading = false
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                        DataActionButton(
                            text = "云端恢复",
                            icon = Icons.Rounded.CloudDownload,
                            isTonal = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.saveWebDavSettings(webdavUrl, webdavUsername, webdavPassword, webdavRemotePath)
                                isLoading = true
                                loadingText = "正在从 WebDAV 云端恢复..."
                                viewModel.restoreFromWebDav(mode = "FULL") { _, msg ->
                                    isLoading = false
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                    }
                } else {
                    // --- SMB Configuration ---
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DataTextField(
                            value = smbHost,
                            onValueChange = { smbHost = it },
                            label = "服务器 IP / 主机名",
                            placeholder = "192.168.1.100",
                            modifier = Modifier.weight(2f)
                        )
                        DataTextField(
                            value = smbPortStr,
                            onValueChange = { smbPortStr = it },
                            label = "端口",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DataTextField(
                            value = smbShare,
                            onValueChange = { smbShare = it },
                            label = "共享文件夹名称",
                            placeholder = "shared",
                            modifier = Modifier.weight(1f)
                        )
                        DataTextField(
                            value = smbRemotePath,
                            onValueChange = { smbRemotePath = it },
                            label = "文件路径/文件名",
                            placeholder = "SimpleSchedule/backup.json",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DataTextField(
                            value = smbUsername,
                            onValueChange = { smbUsername = it },
                            label = if (useMiuix) "用户名" else "用户名 (匿名留空)",
                            modifier = Modifier.weight(1f)
                        )
                        DataTextField(
                            value = smbPassword,
                            onValueChange = { smbPassword = it },
                            label = "密码",
                            visualTransformation = if (showSmbPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                if (useMiuix) {
                                    MiuixIconButton(onClick = { showSmbPassword = !showSmbPassword }) {
                                        MiuixIcon(if (showSmbPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null)
                                    }
                                } else {
                                    IconButton(onClick = { showSmbPassword = !showSmbPassword }) {
                                        Icon(if (showSmbPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    DataTextField(
                        value = smbDomain,
                        onValueChange = { smbDomain = it },
                        label = "域名/工作组 (选填)",
                        placeholder = "WORKGROUP",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // SMB Actions
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val portInt = smbPortStr.toIntOrNull() ?: 445
                        DataActionButton(
                            text = "测试连接",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.saveSmbSettings(smbHost, portInt, smbShare, smbUsername, smbPassword, smbDomain, smbRemotePath)
                                isLoading = true
                                loadingText = "正在测试 SMB 共享连接..."
                                viewModel.testSmbConnection(smbHost, portInt, smbShare, smbUsername, smbPassword, smbDomain) { _, msg ->
                                    isLoading = false
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                        DataActionButton(
                            text = "SMB 备份",
                            icon = Icons.Rounded.CloudUpload,
                            isPrimary = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.saveSmbSettings(smbHost, portInt, smbShare, smbUsername, smbPassword, smbDomain, smbRemotePath)
                                isLoading = true
                                loadingText = "正在导出备份到 SMB 共享..."
                                viewModel.backupToSmb { _, msg ->
                                    isLoading = false
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                        DataActionButton(
                            text = "SMB 恢复",
                            icon = Icons.Rounded.CloudDownload,
                            isTonal = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.saveSmbSettings(smbHost, portInt, smbShare, smbUsername, smbPassword, smbDomain, smbRemotePath)
                                isLoading = true
                                loadingText = "正在从 SMB 共享恢复..."
                                viewModel.restoreFromSmb(mode = "FULL") { _, msg ->
                                    isLoading = false
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            }
                        )
                    }
                }
            }
        }

        // --- Loading Overlay ---
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                if (useMiuix) {
                    MiuixCard(
                        modifier = Modifier.padding(32.dp),
                        insideMargin = PaddingValues(24.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            MiuixCircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            MiuixText(loadingText, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MiuixTheme.colorScheme.onSurface)
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDark) Color(0xFF18181B) else Color.White,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = accent)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(loadingText, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = textColor)
                        }
                    }
                }
            }
        }

        // --- Import Option Dialog ---
        StyleDialog(
            show = showImportConfirmDialog && pendingImportJson != null,
            onDismissRequest = {
                showImportConfirmDialog = false
                pendingImportJson = null
            },
            title = "选择数据恢复方式",
            summary = "检测到有效的数据文件。\n请选择如何恢复此备份数据：",
            materialShape = RoundedCornerShape(24.dp),
            materialOuterModifier = Modifier,
            materialContentPadding = 24.dp,
        ) { renderTitle ->
            val json = pendingImportJson ?: return@StyleDialog
            if (renderTitle) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = accent)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("选择数据恢复方式", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("检测到有效的数据文件。\n请选择如何恢复此备份数据：")
                Spacer(modifier = Modifier.height(24.dp))
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                if (useMiuix) {
                    MiuixButton(
                        modifier = Modifier.fillMaxWidth(),
                        colors = MiuixButtonDefaults.buttonColorsPrimary(),
                        onClick = {
                            showImportConfirmDialog = false
                            viewModel.restoreFullBackupJson(json, mode = "FULL") { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                            pendingImportJson = null
                        }
                    ) {
                        MiuixText("全量覆盖恢复 (推荐)", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    MiuixButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            showImportConfirmDialog = false
                            viewModel.restoreFullBackupJson(json, mode = "MERGE") { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                            pendingImportJson = null
                        }
                    ) {
                        MiuixText("增量合并导入")
                    }
                } else {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            showImportConfirmDialog = false
                            viewModel.restoreFullBackupJson(json, mode = "FULL") { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                            pendingImportJson = null
                        }
                    ) {
                        Text("全量覆盖恢复 (推荐)")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            showImportConfirmDialog = false
                            viewModel.restoreFullBackupJson(json, mode = "MERGE") { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                            pendingImportJson = null
                        }
                    ) {
                        Text("增量合并导入")
                    }
                }
            }
        }
    }
}
