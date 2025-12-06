package com.example.bitora.presentation.market

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.bitora.data.model.CryptoPrice
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketScreen(
    viewModel: MarketViewModel
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var showBuyDialog by remember { mutableStateOf(false) }
    var showSellDialog by remember { mutableStateOf(false) }
    var selectedCrypto by remember { mutableStateOf<CryptoPrice?>(null) }
    
    // Reload data when screen becomes visible
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    LaunchedEffect(state.successMessage, state.error) {
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mercado") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (state.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(
                            text = "Saldo: ${String.format(Locale.getDefault(), "%.2f €", state.user?.balance ?: 0.0)}",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                items(state.prices) { crypto ->
                    CryptoMarketCard(
                        crypto = crypto,
                        userAmount = state.user?.wallet?.getCryptoAmount(crypto.id) ?: 0.0,
                        onBuyClick = {
                            selectedCrypto = crypto
                            showBuyDialog = true
                        },
                        onSellClick = {
                            selectedCrypto = crypto
                            showSellDialog = true
                        }
                    )
                }
            }
        }
    }
    
    // Buy Dialog
    if (showBuyDialog && selectedCrypto != null) {
        BuySellDialog(
            crypto = selectedCrypto!!,
            isBuy = true,
            userBalance = state.user?.balance ?: 0.0,
            userCryptoAmount = state.user?.wallet?.getCryptoAmount(selectedCrypto!!.id) ?: 0.0,
            isProcessing = state.isProcessing,
            onConfirm = { amount ->
                viewModel.buyCrypto(selectedCrypto!!.id, amount)
                showBuyDialog = false
            },
            onDismiss = { showBuyDialog = false }
        )
    }
    
    // Sell Dialog
    if (showSellDialog && selectedCrypto != null) {
        BuySellDialog(
            crypto = selectedCrypto!!,
            isBuy = false,
            userBalance = state.user?.balance ?: 0.0,
            userCryptoAmount = state.user?.wallet?.getCryptoAmount(selectedCrypto!!.id) ?: 0.0,
            isProcessing = state.isProcessing,
            onConfirm = { amount ->
                viewModel.sellCrypto(selectedCrypto!!.id, amount)
                showSellDialog = false
            },
            onDismiss = { showSellDialog = false }
        )
    }
}

@Composable
fun CryptoMarketCard(
    crypto: CryptoPrice,
    userAmount: Double,
    onBuyClick: () -> Unit,
    onSellClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = crypto.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = crypto.symbol,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Text(
                    text = String.format(Locale.getDefault(), "%.2f €", crypto.priceEur),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            if (userAmount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Possui: ${String.format(Locale.getDefault(), "%.6f", userAmount)} ${crypto.symbol}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(onClick = onBuyClick) {
                    Text("Comprar")
                }
                Spacer(modifier = Modifier.width(8.dp))
                if (userAmount > 0) {
                    Button(onClick = onSellClick) {
                        Text("Vender")
                    }
                }
            }
        }
    }
}

@Composable
fun BuySellDialog(
    crypto: CryptoPrice,
    isBuy: Boolean,
    userBalance: Double,
    userCryptoAmount: Double,
    isProcessing: Boolean,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isBuy) "Comprar ${crypto.name}" else "Vender ${crypto.name}")
        },
        text = {
            Column {
                Text(
                    text = "Preço atual: ${String.format(Locale.getDefault(), "%.2f €", crypto.priceEur)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                if (isBuy) {
                    Text(
                        text = "Saldo disponível: ${String.format(Locale.getDefault(), "%.2f €", userBalance)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text(
                        text = "Quantidade disponível: ${String.format(Locale.getDefault(), "%.6f", userCryptoAmount)} ${crypto.symbol}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { 
                        amountText = it
                        errorMessage = null
                    },
                    label = { 
                        Text(if (isBuy) "Valor em EUR" else "Quantidade de ${crypto.symbol}") 
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                errorMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                if (isBuy && amountText.isNotBlank()) {
                    val eurAmount = amountText.toDoubleOrNull() ?: 0.0
                    val cryptoAmount = eurAmount / crypto.priceEur
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Receberá: ${String.format(Locale.getDefault(), "%.6f", cryptoAmount)} ${crypto.symbol}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else if (!isBuy && amountText.isNotBlank()) {
                    val cryptoAmount = amountText.toDoubleOrNull() ?: 0.0
                    val eurAmount = cryptoAmount * crypto.priceEur
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Receberá: ${String.format(Locale.getDefault(), "%.2f €", eurAmount)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (amount == null || amount <= 0) {
                        errorMessage = "Introduza um valor válido"
                        return@Button
                    }
                    
                    if (isBuy && amount > userBalance) {
                        errorMessage = "Saldo insuficiente"
                        return@Button
                    }
                    
                    if (!isBuy && amount > userCryptoAmount) {
                        errorMessage = "Quantidade insuficiente"
                        return@Button
                    }
                    
                    onConfirm(amount)
                },
                enabled = !isProcessing
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Confirmar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

