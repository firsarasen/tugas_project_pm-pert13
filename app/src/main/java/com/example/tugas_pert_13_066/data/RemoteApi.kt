package com.example.tugas_pert_13_066.data

import com.example.tugas_pert_13_066.model.Customer
import com.example.tugas_pert_13_066.model.OrderSummary
import com.example.tugas_pert_13_066.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AuthResult(
    val token: String,
    val username: String,
    val role: String
)

class UnauthorizedException(message: String) : Exception(message)

object RemoteApi {
    private const val BASE_URL = "https://tugas-pert-12-api.radenmochammadrf.workers.dev"

    @Volatile
    private var authToken: String? = null

    fun setToken(token: String?) {
        authToken = token
    }

    private fun request(
        method: String,
        path: String,
        body: String? = null,
        requiresAuth: Boolean = true
    ): String {
        val conn = (URL("$BASE_URL$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            setRequestProperty("Content-Type", "application/json")
            if (requiresAuth && !authToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $authToken")
            }
            connectTimeout = 10000
            readTimeout = 10000
            if (body != null) {
                doOutput = true
                outputStream.use { it.write(body.toByteArray()) }
            }
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val response = stream?.bufferedReader()?.use { it.readText() } ?: ""
        conn.disconnect()

        if (code == 401) {
            throw UnauthorizedException("Sesi habis atau tidak valid (401). Silakan login ulang.")
        }
        if (code !in 200..299) {
            val errMsg = runCatching { JSONObject(response).optString("error") }.getOrNull()
            throw Exception(errMsg?.takeIf { it.isNotBlank() } ?: "HTTP $code: $response")
        }
        return response
    }

    // --- AUTH ---
    suspend fun register(username: String, password: String): String = withContext(Dispatchers.IO) {
        val json = JSONObject().apply {
            put("username", username)
            put("password", password)
        }
        val res = JSONObject(request("POST", "/auth/register", json.toString(), requiresAuth = false))
        res.optString("message", "Registrasi berhasil")
    }

    suspend fun login(username: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        val json = JSONObject().apply {
            put("username", username)
            put("password", password)
        }
        val res = JSONObject(request("POST", "/auth/login", json.toString(), requiresAuth = false))
        val user = res.getJSONObject("user")
        val token = res.getString("token")
        authToken = token
        AuthResult(
            token = token,
            username = user.getString("username"),
            role = user.getString("role")
        )
    }

    // --- PRODUCTS ---
    suspend fun getProducts(): List<Product> = withContext(Dispatchers.IO) {
        val arr = JSONArray(request("GET", "/products"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Product(
                id = o.getLong("id"),
                name = o.getString("name"),
                category = o.getString("category"),
                price = o.getInt("price"),
                stock = o.getInt("stock"),
                isPreorder = o.getBoolean("is_preorder")
            )
        }
    }

    suspend fun addProduct(p: Product) = withContext(Dispatchers.IO) {
        val json = JSONObject().apply {
            put("name", p.name)
            put("category", p.category)
            put("price", p.price)
            put("stock", p.stock)
            put("is_preorder", p.isPreorder)
        }
        request("POST", "/products", json.toString())
    }

    suspend fun deleteProduct(id: Long) = withContext(Dispatchers.IO) {
        request("DELETE", "/products/$id")
    }

    // --- CUSTOMERS ---
    suspend fun getCustomers(): List<Customer> = withContext(Dispatchers.IO) {
        val arr = JSONArray(request("GET", "/customers"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Customer(
                id = o.getLong("id"),
                name = o.getString("name"),
                phone = o.getString("phone"),
                address = o.optString("address", "")
            )
        }
    }

    suspend fun addCustomer(c: Customer) = withContext(Dispatchers.IO) {
        val json = JSONObject().apply {
            put("name", c.name)
            put("phone", c.phone)
            put("address", c.address)
        }
        request("POST", "/customers", json.toString())
    }

    suspend fun deleteCustomer(id: Long) = withContext(Dispatchers.IO) {
        request("DELETE", "/customers/$id")
    }

    // --- ORDERS ---
    suspend fun getOrders(): List<OrderSummary> = withContext(Dispatchers.IO) {
        val arr = JSONArray(request("GET", "/orders"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val custName = o.optJSONObject("customers")?.optString("name") ?: "-"
            val itemsArr = o.optJSONArray("order_items")
            val itemsText = if (itemsArr != null && itemsArr.length() > 0) {
                (0 until itemsArr.length()).joinToString(", ") { idx ->
                    val item = itemsArr.getJSONObject(idx)
                    val pName = item.optJSONObject("products")?.optString("name") ?: "-"
                    "$pName x${item.getInt("quantity")}"
                }
            } else "-"

            OrderSummary(
                id = o.getLong("id"),
                customerName = custName,
                orderDate = o.getString("order_date"),
                status = o.getString("status"),
                totalAmount = o.getInt("total_amount"),
                itemsText = itemsText
            )
        }
    }

    suspend fun createOrder(customerId: Long, product: Product, quantity: Int) =
        withContext(Dispatchers.IO) {
            val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
            val json = JSONObject().apply {
                put("customer_id", customerId)
                put("product_id", product.id)
                put("quantity", quantity)
                put("price", product.price)
                put("is_preorder", product.isPreorder)
                put("stock", product.stock)
                put("order_date", dateStr)
            }
            request("POST", "/orders", json.toString())
        }

    suspend fun markOrderDone(orderId: Long) = withContext(Dispatchers.IO) {
        val json = JSONObject().apply { put("status", "Selesai") }
        request("PATCH", "/orders/$orderId", json.toString())
    }

    suspend fun deleteOrder(orderId: Long) = withContext(Dispatchers.IO) {
        request("DELETE", "/orders/$orderId")
    }
}