package com.example.dairyfarm.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.dairyfarm.ui.theme.*
import com.example.dairyfarm.ui.viewmodels.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: DashboardViewModel) {
    val totalIncome by viewModel.totalIncome.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()
    val netProfit by viewModel.netProfit.collectAsState()
    val expenses by viewModel.allExpenses.collectAsState()
    val incomeList by viewModel.allIncome.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    
    val isProfitable = netProfit >= 0
    var showRecommendDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(currentUser?.farmName ?: "Dairy Farm", color = Color.White, style = MaterialTheme.typography.titleLarge)
                        Text(currentUser?.username?.let { "@$it" } ?: "Dashboard", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryGreen),
                actions = {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    IconButton(onClick = { 
                        com.example.dairyfarm.utils.ExportUtils.exportToPdfAndShare(
                            context, totalIncome, totalExpense, netProfit, incomeList, expenses
                        )
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = Color.White)
                    }
                    IconButton(onClick = { showRecommendDialog = true }) {
                        Icon(Icons.Filled.Star, contentDescription = "Recommend", tint = Color.White)
                    }
                    IconButton(onClick = {
                        navController.navigate("login") {
                            popUpTo("dashboard") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Filled.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            RecommendationBanner(totalIncome, totalExpense)
        },
        floatingActionButton = {
            Column {
                FloatingActionButton(
                    onClick = { navController.navigate("add_expense") },
                    containerColor = PrimaryRed,
                    contentColor = Color.White,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Expense")
                }
                FloatingActionButton(
                    onClick = { navController.navigate("add_income") },
                    containerColor = PrimaryGreen,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Income")
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                // Profit Indicator Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isProfitable) LightGreen else LightRed
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Financial Health",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isProfitable) "PROFITABLE" else "LOSS",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isProfitable) ProfitGreen else LossRed
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "₹${"%.2f".format(netProfit)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    IncomeExpenseCard("Total Income", totalIncome, PrimaryGreen, Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(16.dp))
                    IncomeExpenseCard("Total Expense", totalExpense, PrimaryRed, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Text(
                    text = "Expense Analysis",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                // Calculate category sums
                val categoryTotals = expenses.groupBy { it.category }
                    .mapValues { it.value.sumOf { exp -> exp.amount } }
                
                if (categoryTotals.isNotEmpty()) {
                    PieChartNative(data = categoryTotals)
                } else {
                    Text("No expenses recorded yet.", color = TextSecondary)
                }
            }
        }
    }
    if (showRecommendDialog) {
        RecommendationDialog(totalIncome, totalExpense) { showRecommendDialog = false }
    }
}

@Composable
fun RecommendationDialog(income: Double, expense: Double, onDismiss: () -> Unit) {
    val recommendations = remember(income, expense) {
        mutableListOf<String>().apply {
            if (expense > income) {
                add("CRITICAL: Your expenses (₹$expense) are higher than income (₹$income).")
                add("Action: Audit fodder wastage and reduce unnecessary labor costs.")
            } else if (income > 0 && expense / income > 0.7) {
                add("ADVICE: High input costs detected (70%+ of income).")
                add("Action: Look for wholesale fodder suppliers or cultivate your own fodder.")
            } else if (income > 100000) {
                add("OPPORTUNITY: Your revenue is strong.")
                add("Action: Consider automated milking machines to improve efficiency.")
            } else {
                add("GOOD: Farm is running stably.")
                add("Action: Keep regular health checkups for cows to maintain yield.")
            }
            if (income > 0) {
                add("Insight: Your current profit margin is ${"%.1f".format(((income - expense) / income) * 100)}%.")
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Farm Recommendations", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column {
                recommendations.forEach { rec ->
                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text("• ", fontWeight = FontWeight.Bold)
                        Text(rec)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Got it") }
        }
    )
}

@Composable
fun RecommendationBanner(income: Double, expense: Double) {
    val recommendation = remember(income, expense) {
        when {
            expense > income -> "Warning: Expenses exceed income. Review labor and fodder costs."
            expense > 0 && income / expense < 1.5 -> "Tip: Consider optimizing feed costs to increase profit margin."
            income > 0 && expense == 0.0 -> "Great start! Remember to log all maintenance and feed expenses."
            income > 50000 -> "Stable income detected. Maybe it's time to invest in better quality breeds?"
            else -> "Keep monitoring your daily yields and expenses for better insights."
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = recommendation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun IncomeExpenseCard(title: String, amount: Double, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceGray),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = title, fontSize = 14.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "₹${"%.2f".format(amount)}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun PieChartNative(data: Map<String, Double>) {
    val total = data.values.sum()
    val colors = listOf(ChartFodder, ChartMedical, ChartLabor, ChartOther)
    
    Row(
        modifier = Modifier.fillMaxWidth().height(200.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(150.dp).padding(16.dp)) {
            var startAngle = 0f
            data.values.forEachIndexed { index, value ->
                val sweepAngle = (value / total).toFloat() * 360f
                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true
                )
                startAngle += sweepAngle
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column {
            data.keys.forEachIndexed { index, category ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Box(modifier = Modifier.size(12.dp).background(colors[index % colors.size], CircleShape))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = category, fontSize = 14.sp)
                }
            }
        }
    }
}
