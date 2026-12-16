package com.example.edilei.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.edilei.data.model.Custo
import com.example.edilei.data.model.Imovel
import com.example.edilei.data.model.Socio
import com.example.edilei.data.model.StatusImovel
import com.example.edilei.utils.BackupManager
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    imoveis: List<Imovel>,
    custos: List<Custo>,
    socios: List<Socio>,
    socioAtualId: String,
    onSelectSocio: (String) -> Unit,
    onSelectImovel: (Imovel) -> Unit,
    onEditarImovelClick: (Imovel) -> Unit,
    onAdicionarImovelClick: () -> Unit,
    onSalvarSocio: (id: String?, nome: String, email: String, corHex: String) -> Unit,
    onRestaurarBackup: (BackupManager.BackupData) -> Unit
) {
    var showGerenciarSociosDialog by remember { mutableStateOf(false) }
    var showSelecionarSocioDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()
    val successColor = if (darkTheme) Color(0xFF81C784) else Color(0xFF2E7D32)

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val json = BackupManager.lerJsonDeArquivo(context, uri)
            if (json != null) {
                val backupData = BackupManager.parseJsonBancoCompleto(json)
                onRestaurarBackup(backupData)
                Toast.makeText(context, "Backup restaurado com sucesso!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "Erro ao ler arquivo de backup", Toast.LENGTH_SHORT).show()
            }
        }
    }
    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }

    val totalInvestidoEstimado = imoveis.sumOf { it.valorLanceArrematado }
    val totalVendaPretendida = imoveis.sumOf { it.valorVendaPretendido }
    val lucroTotalProjetado = totalVendaPretendida - totalInvestidoEstimado

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.HomeWork,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "EdiLeilões",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { showSelecionarSocioDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = "Alternar Sócio Ativo",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            IconButton(onClick = { showOverflowMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Mais Opções",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Exportar backup") },
                                    onClick = {
                                        showOverflowMenu = false
                                        val json = BackupManager.gerarJsonBancoCompleto(imoveis, custos, socios)
                                        BackupManager.compartilharArquivoJson(context, "EdiLeiloes_Backup_Geral.json", json)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Importar backup") },
                                    onClick = {
                                        showOverflowMenu = false
                                        importLauncher.launch("application/json")
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdicionarImovelClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Novo Imóvel")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                top = 16.dp,
                bottom = 140.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sócio Ativo no Aparelho
            item {
                val socioAtual = socios.find { it.id == socioAtualId } ?: socios.firstOrNull()

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Sócio Ativo neste Dispositivo:",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = socioAtual?.nome ?: "Nenhum sócio",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(onClick = { showGerenciarSociosDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar Sócio",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // Resumo Geral da Carteira
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Carteira de Imóveis (${imoveis.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = successColor
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Lances Arrematados", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    currencyFormatter.format(totalInvestidoEstimado),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text("Projeção de Lucro", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    currencyFormatter.format(lucroTotalProjetado),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = successColor
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Imóveis Arrematados e em Gestão",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (imoveis.isEmpty()) {
                item {
                    Text(
                        text = "Nenhum imóvel cadastrado. Clique no botão '+' para cadastrar o primeiro arremate.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                items(imoveis, key = { it.id }) { imovel ->
                    ImovelCardRow(
                        imovel = imovel,
                        currencyFormatter = currencyFormatter,
                        onClick = { onSelectImovel(imovel) },
                        onEditarClick = { onEditarImovelClick(imovel) }
                    )
                }
            }
        }

        if (showGerenciarSociosDialog) {
            GerenciarSociosDialog(
                socios = socios,
                onDismiss = { showGerenciarSociosDialog = false },
                onSalvarSocio = { id, nome, email, cor ->
                    onSalvarSocio(id, nome, email, cor)
                }
            )
        }

        if (showSelecionarSocioDialog) {
            SelecionarSocioDialog(
                socios = socios,
                socioAtualId = socioAtualId,
                onDismiss = { showSelecionarSocioDialog = false },
                onSelectSocio = { id ->
                    onSelectSocio(id)
                    showSelecionarSocioDialog = false
                }
            )
        }
    }
}

@Composable
fun SelecionarSocioDialog(
    socios: List<Socio>,
    socioAtualId: String,
    onDismiss: () -> Unit,
    onSelectSocio: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Alternar Sócio Ativo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Selecione qual sócio usará este aparelho.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(socios, key = { it.id }) { socio ->
                        val ativo = socio.id == socioAtualId
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectSocio(socio.id) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (ativo) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                runCatching { Color(android.graphics.Color.parseColor(socio.corHex)) }
                                                    .getOrDefault(MaterialTheme.colorScheme.primary)
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = socio.nome,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = socio.email,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (ativo) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Sócio ativo",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Concluir")
            }
        }
    )
}

@Composable
fun ImovelCardRow(
    imovel: Imovel,
    currencyFormatter: NumberFormat,
    onClick: () -> Unit,
    onEditarClick: () -> Unit
) {
    val darkTheme = isSystemInDarkTheme()
    val successColor = if (darkTheme) Color(0xFF81C784) else Color(0xFF2E7D32)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(status = imovel.status)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = imovel.bancoOrigem,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onEditarClick,
                        modifier = Modifier
                            .height(24.dp)
                            .width(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar Imóvel",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = imovel.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = imovel.enderecoCompleto,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Valor Lance", style = MaterialTheme.typography.bodySmall)
                    Text(
                        currencyFormatter.format(imovel.valorLanceArrematado),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (imovel.valorMercado != null) {
                    Column {
                        Text("Valor Mercado", style = MaterialTheme.typography.bodySmall)
                        Text(
                            currencyFormatter.format(imovel.valorMercado),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
                Column {
                    Text("Venda Pretendida", style = MaterialTheme.typography.bodySmall)
                    Text(
                        currencyFormatter.format(imovel.valorVendaPretendido),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = successColor
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: StatusImovel) {
    val darkTheme = isSystemInDarkTheme()
    val (bgColor, textColor) = when (status) {
        StatusImovel.EM_ANALISE -> if (darkTheme) Color(0xFF3E2723) to Color(0xFFFFB74D) else Color(0xFFFFF3E0) to Color(0xFFE65100)
        StatusImovel.ARREMATADO -> if (darkTheme) Color(0xFF0D324D) to Color(0xFF90CAF9) else Color(0xFFE3F2FD) to Color(0xFF1565C0)
        StatusImovel.DESOCUPACAO -> if (darkTheme) Color(0xFF4A148C).copy(alpha = 0.5f) to Color(0xFFCE93D8) else Color(0xFFF3E5F5) to Color(0xFF7B1FA2)
        StatusImovel.REFORMA -> if (darkTheme) Color(0xFF1B381B) to Color(0xFF81C784) else Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        StatusImovel.A_VENDA -> if (darkTheme) Color(0xFF3E2723).copy(alpha = 0.6f) to Color(0xFFFFD54F) else Color(0xFFFFF8E1) to Color(0xFFF57F17)
        StatusImovel.VENDIDO -> if (darkTheme) Color(0xFF004D40).copy(alpha = 0.5f) to Color(0xFF80CBC4) else Color(0xFFE0F2F1) to Color(0xFF00695C)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
