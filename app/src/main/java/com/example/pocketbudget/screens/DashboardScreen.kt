package com.example.pocketbudget.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pocketbudget.ui.components.GlassCard
import com.example.pocketbudget.ui.theme.AccentGreen
import com.example.pocketbudget.ui.theme.AccentRed
import com.example.pocketbudget.ui.theme.TextSecondary
import com.example.pocketbudget.viewmodel.BudgetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: BudgetViewModel) {
    // 1. Ambil data Transaksi (Otomatis update jika database berubah)
    val transactions by viewModel.transactions.collectAsState()

    // 2. Ambil data Saldo Awal (Otomatis update jika diedit)
    val initialBalance by viewModel.initialBalance

    // 3. HITUNG LANGSUNG DI SINI (Supaya Real-time)
    // Setiap kali 'transactions' atau 'initialBalance' berubah, rumus ini jalan ulang.
    val income = transactions.filter { it.isIncome }.sumOf { it.amount }
    val expense = transactions.filter { !it.isIncome }.sumOf { it.amount }
    val totalBalance = initialBalance + (income - expense)

    var showSheet by remember { mutableStateOf(false) }
    var showBalanceDialog by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showSheet = true },
                containerColor = Color.White.copy(alpha = 0.2f),
                contentColor = Color.White,
                shape = androidx.compose.foundation.shape.CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Ringkasan Dana", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { showBalanceDialog = true }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Saldo", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Kartu Saldo Utama (Menggunakan variable 'totalBalance' yang real-time)
            GlassCard {
                Text("Total Saldo Akhir", color = TextSecondary, fontSize = 14.sp)
                Text(
                    text = "Rp ${String.format("%,.0f", totalBalance)}",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                if (initialBalance > 0) {
                    Text(
                        text = "Saldo Awal: Rp ${String.format("%,.0f", initialBalance)}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Kartu Pemasukan & Pengeluaran (Real-time)
            Row(modifier = Modifier.fillMaxWidth()) {
                GlassCard(modifier = Modifier.weight(1f)) {
                    Text("Pemasukan", color = AccentGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Rp ${String.format("%,.0f", income)}", color = Color.White, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                GlassCard(modifier = Modifier.weight(1f)) {
                    Text("Pengeluaran", color = AccentRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Rp ${String.format("%,.0f", expense)}", color = Color.White, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text("Riwayat Transaksi", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            // List Transaksi
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 80.dp)) {
                items(transactions) { item ->
                    TransactionItem(item.title, item.amount, item.isIncome)
                }
            }
        }
    }

    // Dialog Input Saldo Awal
    if (showBalanceDialog) {
        InitialBalanceDialog(
            currentBalance = initialBalance,
            onDismiss = { showBalanceDialog = false },
            onSave = { newAmount ->
                viewModel.updateInitialBalance(newAmount)
                showBalanceDialog = false
            }
        )
    }

    // Sheet Input Transaksi Baru
    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }, sheetState = sheetState, containerColor = Color(0xFF1A1A2E)) {
            TransactionInputForm(onSave = { title, amount, isIncome ->
                viewModel.addTransaction(title, amount, isIncome)
                showSheet = false
            })
        }
    }
}

// --- Komponen Pendukung (Tetap Sama) ---

@Composable
fun InitialBalanceDialog(currentBalance: Double, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var amountText by remember { mutableStateOf(if(currentBalance > 0) currentBalance.toLong().toString() else "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur Saldo Awal") },
        text = {
            Column {
                Text("Masukkan saldo awal Anda saat ini.")
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Nominal Rp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(amountText.toDoubleOrNull() ?: 0.0) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun TransactionItem(title: String, amount: Double, isIncome: Boolean) {
    GlassCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Medium)
                Text(if (isIncome) "Uang Masuk" else "Uang Keluar", color = TextSecondary, fontSize = 12.sp)
            }
            Text(
                text = (if (isIncome) "+" else "-") + "Rp ${String.format("%,.0f", amount)}",
                color = if (isIncome) AccentGreen else AccentRed,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TransactionInputForm(onSave: (String, Double, Boolean) -> Unit) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(24.dp).fillMaxWidth().navigationBarsPadding()) {
        Text("Transaksi Baru", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nama Transaksi") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(unfocusedTextColor = Color.White, focusedTextColor = Color.White))
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Nominal (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(unfocusedTextColor = Color.White, focusedTextColor = Color.White))
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = isIncome, onCheckedChange = { isIncome = it })
            Text("Pemasukan", color = Color.White)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { if (title.isNotBlank() && amount.toDoubleOrNull() != null) onSave(title, amount.toDouble(), isIncome) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)) {
            Text("Simpan Transaksi", color = Color.Black, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}