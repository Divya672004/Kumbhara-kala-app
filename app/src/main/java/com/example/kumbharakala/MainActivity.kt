package com.example.kumbharakala

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbharakala.models.Product
import com.example.kumbharakala.ui.theme.KumbharaKalaTheme
import com.example.kumbharakala.utils.ImageGenerator
import com.example.kumbharakala.utils.ShareUtils

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KumbharaKalaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    KumbaraKalaApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KumbaraKalaApp(modifier: Modifier = Modifier) {
    var artisanName by remember { mutableStateOf("") }
    var artisanPhone by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    val context = LocalContext.current

    // Dummy catalog of clay items
    val products = listOf(
        Product(1, "Alkaline Curd Pot", "A traditional clay pot for setting curd.", "Maintains pH balance & Natural Cooling", R.drawable.curd_pot),
        Product(2, "Terracotta Water Jug", "Keeps water naturally cool.", "Rich in minerals, eco-friendly", R.drawable.water_jug),
        Product(3, "Clay Biryani Handi", "Perfect for slow cooking.", "Even heat distribution, non-toxic", R.drawable.biryani_handi),
        Product(4, "Decorative Diya Lamp", "Handcrafted clay lamps for festivals.", "Sustainable, biodegradable", R.drawable.diya_lamp)
    )

    Column(modifier = modifier
        .fillMaxSize()
        .background(androidx.compose.ui.graphics.Color(0xFFFAF8F5))
        .padding(16.dp)
    ) {
        Text(
            text = "Kumbara-Kala Gallery",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = androidx.compose.ui.graphics.Color(0xFF5D4037),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Artisan Profile Section
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFEFEBE0))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Meet the Maker (Your Profile)", fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color(0xFF5D4037))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = artisanName,
                    onValueChange = { artisanName = it },
                    label = { Text("Your Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = artisanPhone,
                    onValueChange = { artisanPhone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        Text(
            text = "Product Catalog",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = androidx.compose.ui.graphics.Color(0xFF5D4037),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Product Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(products) { product ->
                ProductCard(product) {
                    selectedProduct = product
                }
            }
        }
    }

    // Story Card Dialog
    if (selectedProduct != null) {
        AlertDialog(
            onDismissRequest = { selectedProduct = null },
            title = { Text("Digital Story Card") },
            text = {
                Column {
                    Text("Ready to share the health benefits of ${selectedProduct?.name}?")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Make sure you entered your Artisan name and phone number so customers can contact you!", fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Decode the actual product image
                        val options = android.graphics.BitmapFactory.Options().apply { inMutable = true }
                        val sourceBitmap = if (selectedProduct!!.imageResId != 0) {
                            android.graphics.BitmapFactory.decodeResource(context.resources, selectedProduct!!.imageResId, options)
                        } else {
                            Bitmap.createBitmap(800, 800, Bitmap.Config.ARGB_8888).also { b ->
                                Canvas(b).drawColor(Color.parseColor("#8D6E63"))
                            }
                        }

                        val storyCard = ImageGenerator.generateStoryCard(
                            sourceBitmap = sourceBitmap,
                            productName = selectedProduct!!.name,
                            benefit = selectedProduct!!.benefit,
                            artisanName = if (artisanName.isBlank()) "Local Potter" else artisanName,
                            artisanPhone = if (artisanPhone.isBlank()) "Contact us!" else artisanPhone
                        )

                        ShareUtils.shareToWhatsApp(context, storyCard)
                        selectedProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF25D366))
                ) {

                    Text("Share to WhatsApp")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedProduct = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.8f)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (product.imageResId != 0) {
                Image(
                    painter = painterResource(id = product.imageResId),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(androidx.compose.ui.graphics.Color(0xFF8D6E63))
                ) {
                    Text(
                        "Image",
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = androidx.compose.ui.graphics.Color(0xFF5D4037)
                )
                Text(
                    text = product.description,
                    fontSize = 12.sp,
                    color = androidx.compose.ui.graphics.Color.Gray,
                    maxLines = 2
                )
            }
        }
    }
}