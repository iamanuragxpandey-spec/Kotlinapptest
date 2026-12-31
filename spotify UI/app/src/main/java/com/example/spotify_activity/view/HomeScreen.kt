package com.example.spotify_activity.view

import android.content.Intent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.spotify_activity.R
import com.example.spotify_activity.model.ProductModel
import com.example.spotify_activity.repo.ProductRepoImpl
import com.example.spotify_activity.ui.theme.DarkBlue

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    var productList by remember { mutableStateOf<List<ProductModel>>(emptyList()) }
    var editingProduct by remember { mutableStateOf<ProductModel?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        ProductRepoImpl().getAllProduct { success, _, products ->
            if (success && products != null) {
                productList = products
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Main content column with bottom padding for bottom nav
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 60.dp)
        ) {
            // Top Purple Dashboard Nav Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBlue)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        (context as? ComponentActivity)?.finish()
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = when (selectedTab) {
                            0 -> "Dashboard"
                            1 -> "Search"
                            2 -> "Profile"
                            else -> "Dashboard"
                        },
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedTab = 1 }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { /* Handle Settings */ }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                }
            }

            // Scrollable Content based on selected tab
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (selectedTab == 0) {
                    // Home Tab (Dashboard & Products with Local Search)
                    Text(
                        text = "Welcome to your Dashboard",
                        style = TextStyle(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    )

                    // Local Search Bar on Home Screen
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search products locally...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val displayedProducts = if (searchQuery.isBlank()) {
                        productList
                    } else {
                        productList.filter {
                            it.productName.contains(searchQuery, ignoreCase = true) ||
                                    it.description.contains(searchQuery, ignoreCase = true)
                        }
                    }

                    Text(
                        text = "Products (${displayedProducts.size})",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkBlue
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    if (displayedProducts.isEmpty()) {
                        Text(
                            text = "No products found matching \"$searchQuery\"",
                            style = TextStyle(fontSize = 14.sp, color = Color.Gray)
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            displayedProducts.forEach { product ->
                                ProductItem(
                                    product = product,
                                    onEdit = { editingProduct = it },
                                    onDelete = { id ->
                                        ProductRepoImpl().deleteProduct(id) { _, msg ->
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                        }
                    }
                } else if (selectedTab == 1) {
                    // Search Tab
                    Text(
                        text = "Search Products",
                        style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search by product name...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val filteredProducts = if (searchQuery.isBlank()) {
                        productList
                    } else {
                        productList.filter { it.productName.contains(searchQuery, ignoreCase = true) }
                    }

                    if (filteredProducts.isEmpty()) {
                        Text(
                            text = "No products found matching \"$searchQuery\"",
                            style = TextStyle(fontSize = 14.sp, color = Color.Gray)
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredProducts.forEach { product ->
                                ProductItem(
                                    product = product,
                                    onEdit = { editingProduct = it },
                                    onDelete = { id ->
                                        ProductRepoImpl().deleteProduct(id) { _, msg ->
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                        }
                    }
                } else if (selectedTab == 2) {
                    // Profile Tab with Dummy Profile Image
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.billgates),
                            contentDescription = "Dummy Profile Picture",
                            modifier = Modifier
                                .size(130.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = "John Doe",
                            style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        )
                        Text(
                            text = "johndoe@spotify.com",
                            style = TextStyle(fontSize = 15.sp, color = Color.Gray)
                        )
                        Button(
                            onClick = {
                                val sharedPreference = context.getSharedPreferences("User", android.content.Context.MODE_PRIVATE)
                                sharedPreference.edit().clear().apply()

                                com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                                val intent = Intent(context, Loginactivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Text("Logout")
                        }
                    }
                }
            }
        }

        // Floating Blue Circular "+" Button positioned above the Profile tab (bottom right)
        FloatingActionButton(
            onClick = {
                val intent = Intent(context, AddProductActivity::class.java)
                context.startActivity(intent)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 75.dp),
            containerColor = Color.Blue,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Product",
                modifier = Modifier.size(28.dp)
            )
        }

        // Bottom Navigation Bar (Home, Search, Profile) with reliable clickable columns
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.85f))
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home Tab
            Column(
                modifier = Modifier
                    .clickable { selectedTab = 0 }
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home",
                    tint = if (selectedTab == 0) Color.White else Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Home",
                    style = TextStyle(
                        color = if (selectedTab == 0) Color.White else Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp
                    )
                )
            }

            // Search Tab
            Column(
                modifier = Modifier
                    .clickable { selectedTab = 1 }
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = if (selectedTab == 1) Color.White else Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Search",
                    style = TextStyle(
                        color = if (selectedTab == 1) Color.White else Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp
                    )
                )
            }

            // Profile Tab
            Column(
                modifier = Modifier
                    .clickable { selectedTab = 2 }
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = if (selectedTab == 2) Color.White else Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Profile",
                    style = TextStyle(
                        color = if (selectedTab == 2) Color.White else Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp
                    )
                )
            }
        }
    }

    // Edit Product Dialog
    editingProduct?.let { product ->
        EditProductDialog(
            product = product,
            onDismiss = { editingProduct = null },
            onUpdated = { editingProduct = null }
        )
    }
}

@Composable
fun ProductItem(
    product: ProductModel,
    onEdit: (ProductModel) -> Unit,
    onDelete: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (product.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.productName,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.productName,
                    style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                )
                Text(
                    text = product.description,
                    style = TextStyle(fontSize = 14.sp, color = Color.Gray)
                )
                Text(
                    text = "₹${product.price}",
                    style = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.Blue)
                )
            }
        }

        Row {
            IconButton(onClick = { onEdit(product) }) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = Color.DarkGray
                )
            }
            IconButton(onClick = { onDelete(product.productId) }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Red
                )
            }
        }
    }
}

@Composable
fun EditProductDialog(
    product: ProductModel,
    onDismiss: () -> Unit,
    onUpdated: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(product.productName) }
    var description by remember { mutableStateOf(product.description) }
    var price by remember { mutableStateOf(product.price.toString()) }
    var imageUrl by remember { mutableStateOf(product.imageUrl) }
    var isLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Product") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Image URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || description.isBlank() || price.isBlank()) {
                        Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val priceDouble = price.toDoubleOrNull() ?: 0.0
                    isLoading = true
                    val updatedModel = ProductModel(
                        productId = product.productId,
                        productName = name,
                        price = priceDouble,
                        description = description,
                        categoryId = product.categoryId,
                        imageUrl = imageUrl
                    )
                    ProductRepoImpl().updateProduct(product.productId, updatedModel) { success, message ->
                        isLoading = false
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        onUpdated()
                    }
                },
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Updating..." else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
