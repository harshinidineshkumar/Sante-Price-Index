package com.example.sante_priceindex

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. DATA MODEL
data class SanteItem(
    val itemName: String,
    val price: Double,
    val category: String,
    val imageRes: Int,
    val unit: String = "kg"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SanteAppNavigation()
                }
            }
        }
    }
}

@Composable
fun SanteAppNavigation() {
    var currentScreen by remember { mutableStateOf("login") }
    var selectedCategory by remember { mutableStateOf("") }
    var selectedItem by remember { mutableStateOf<SanteItem?>(null) }

    val allItems = listOf(
        // Vegetables (4 items)
        SanteItem("Fresh Tomato", 30.0, "Vegetables", R.drawable.veg_1),
        SanteItem("Ladies Finger", 100.0, "Vegetables", R.drawable.veg_2),
        SanteItem("Onion", 50.0, "Vegetables", R.drawable.veg_3),
        SanteItem("Fresh Carrot", 60.0, "Vegetables", R.drawable.veg_4),

        // Vegetable Leaves (4 items)
        SanteItem("Coriander Leaves", 20.0, "Vegetable Leaves", R.drawable.l_1),
        SanteItem("Green Methi", 15.0, "Vegetable Leaves", R.drawable.l_2),
        SanteItem("Laal Saag", 10.0, "Vegetable Leaves", R.drawable.l_3),
        SanteItem("Palak", 12.0, "Vegetable Leaves", R.drawable.l_4),

        // Fruits (4 items with Corrected Names)
        SanteItem("Alphonso Mango", 180.0, "Fruits", R.drawable.f_1),
        SanteItem("Grapes", 120.0, "Fruits", R.drawable.f_2),
        SanteItem("Pineapple", 60.0, "Fruits", R.drawable.f_3),
        SanteItem("Kashmiri Apples", 100.0, "Fruits", R.drawable.f_4),

        // Gram Masala (3 items)
        SanteItem("Green Cardamom", 500.0, "Gram masala items", R.drawable.g_1),
        SanteItem("Pepper", 400.0, "Gram masala items", R.drawable.g_2),
        SanteItem("Black Cloves", 350.0, "Gram masala items", R.drawable.g_3)
    )

    when (currentScreen) {
        "login" -> LoginPage(onLoginSuccess = { currentScreen = "home" }, onForgotClick = { currentScreen = "forgot" })
        "forgot" -> ForgotPasswordScreen { currentScreen = "login" }
        "home" -> CategoryHomeScreen { cat -> selectedCategory = cat; currentScreen = "list" }
        "list" -> SantePriceList(
            category = selectedCategory,
            items = allItems.filter { it.category == selectedCategory },
            onBack = { currentScreen = "home" },
            onBuyClick = { item -> selectedItem = item; currentScreen = "checkout" }
        )
        "checkout" -> CheckoutScreen(
            item = selectedItem,
            onBack = { currentScreen = "list" },
            onPaymentComplete = { currentScreen = "confirmation" }
        )
        "confirmation" -> ConfirmationScreen { currentScreen = "home" }
    }
}

// 2. LOGIN PAGE
@Composable
fun LoginPage(onLoginSuccess: () -> Unit, onForgotClick: () -> Unit) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Sante Login", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
        Spacer(modifier = Modifier.height(30.dp))
        OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(15.dp))
        OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        TextButton(onClick = onForgotClick, modifier = Modifier.align(Alignment.End)) { Text("Forgot Password?") }
        Button(onClick = onLoginSuccess, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Login") }
    }
}

// 3. FORGOT PASSWORD (Reset)
@Composable
fun ForgotPasswordScreen(onReset: () -> Unit) {
    var p1 by remember { mutableStateOf("") }
    var p2 by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Set New Password", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(value = p1, onValueChange = { p1 = it }, label = { Text("New Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(value = p2, onValueChange = { p2 = it }, label = { Text("Confirm Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(30.dp))
        Button(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("Save & Return to Login") }
    }
}

// 4. CATEGORY HOME
@Composable
fun CategoryHomeScreen(onCategoryClick: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Market Categories", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
        Spacer(modifier = Modifier.height(20.dp))
        listOf("Vegetables", "Fruits", "Vegetable Leaves", "Gram masala items").forEach { category ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(85.dp).clickable { onCategoryClick(category) }, colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9))) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) { Text(category, fontSize = 20.sp, fontWeight = FontWeight.Medium) }
            }
        }
    }
}

// 5. ITEM LIST
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SantePriceList(category: String, items: List<SanteItem>, onBack: () -> Unit, onBuyClick: (SanteItem) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(category) }, navigationIcon = { IconButton(onClick = onBack) { Text("← Back") } })
        LazyColumn {
            items(items) { item ->
                Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(painter = painterResource(id = item.imageRes), contentDescription = null, modifier = Modifier.size(100.dp), contentScale = ContentScale.Crop)
                        Column(modifier = Modifier.padding(start = 16.dp)) {
                            Text(item.itemName, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("₹${item.price} / ${item.unit}", color = Color(0xFF388E3C))
                            Button(onClick = { onBuyClick(item) }, modifier = Modifier.padding(top = 8.dp)) { Text("Buy Now") }
                        }
                    }
                }
            }
        }
    }
}

// 6. CHECKOUT WITH ENTER AMOUNT
@Composable
fun CheckoutScreen(item: SanteItem?, onBack: () -> Unit, onPaymentComplete: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf(item?.price?.toString() ?: "") }
    var selectedPay by remember { mutableStateOf("PhonePe") }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Final Payment", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Mobile Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))

        // Editable Amount Field
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Enter Amount to Pay") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            prefix = { Text("₹ ") }
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text("Payment Method", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        listOf("PhonePe", "Google Pay", "Paytm").forEach { method ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { selectedPay = method }.padding(vertical = 4.dp)) {
                RadioButton(selected = (selectedPay == method), onClick = { selectedPay = method })
                Text(method, fontSize = 16.sp)
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = onPaymentComplete, modifier = Modifier.fillMaxWidth().height(55.dp)) {
            Text("Pay ₹$amount Now", fontSize = 18.sp)
        }
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Go Back") }
    }
}

// 7. CONFIRMATION
@Composable
fun ConfirmationScreen(onHome: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("✅", fontSize = 80.sp)
        Text("Transaction Successful!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
        Spacer(modifier = Modifier.height(40.dp))
        Button(onClick = onHome) { Text("Continue Shopping") }
    }
}