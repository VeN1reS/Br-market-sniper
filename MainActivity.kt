package ru.brmarketsniper

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class WatchItem(val name: String, val category: String, val maxPrice: Long, val enabled: Boolean)

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("brms", Context.MODE_PRIVATE) }
    private lateinit var listBox: LinearLayout
    private val bg = Color.rgb(15, 20, 30)
    private val panel = Color.rgb(27, 36, 51)
    private val green = Color.rgb(112, 224, 160)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        requestNotificationPermission()
        buildUi()
        scheduleBackgroundWorker()
    }

    private fun buildUi() {
        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 38, 36, 36)
            setBackgroundColor(bg)
        }
        scroll.addView(page)
        setContentView(scroll)

        page.addView(label("BR MARKET SNIPER", 13, green, true))
        page.addView(label("Моя скупка", 28, Color.WHITE, true))
        page.addView(label("Сервер: Ufa · Android", 14, Color.LTGRAY))
        page.addView(space(22))

        val name = EditText(this).apply { hint = "Название товара"; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setSingleLine() }
        val category = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Автомобили", "Аксессуары", "Скины", "Компоненты", "Другое"))
        }
        val price = EditText(this).apply {
            hint = "Максимальная цена"; inputType = 2
            setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setSingleLine()
        }
        page.addView(label("Добавить товар", 18, Color.WHITE, true))
        page.addView(inputWrap(name))
        page.addView(category)
        page.addView(inputWrap(price))
        val add = Button(this).apply {
            text = "＋ Добавить в список"
            setTextColor(Color.BLACK); setBackgroundColor(green)
            setOnClickListener {
                val n = name.text.toString().trim()
                val p = price.text.toString().toLongOrNull()
                if (n.isBlank() || p == null || p <= 0) {
                    Toast.makeText(this@MainActivity, "Укажи название и корректную цену", Toast.LENGTH_SHORT).show()
                } else {
                    val items = loadItems().toMutableList()
                    items.add(WatchItem(n, category.selectedItem.toString(), p, true))
                    saveItems(items)
                    name.text.clear(); price.text.clear()
                    renderItems()
                }
            }
        }
        page.addView(add)
        page.addView(space(24))
        page.addView(label("Товары в списке", 18, Color.WHITE, true))
        listBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(listBox)
        page.addView(space(18))
        page.addView(label("Мониторинг пока не подключён", 15, Color.YELLOW, true))
        page.addView(label("Приложение сохраняет твои товары и цены. Фоновый модуль подготовлен, но для реальной проверки нужен разрешённый источник объявлений. Автоматическая покупка не выполняется.", 13, Color.LTGRAY))
        renderItems()
    }

    private fun renderItems() {
        listBox.removeAllViews()
        val items = loadItems()
        if (items.isEmpty()) {
            listBox.addView(label("Пока пусто — добавь первый товар выше.", 14, Color.LTGRAY))
        }
        items.forEachIndexed { index, item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 14, 18, 14)
                setBackgroundColor(panel)
            }
            card.addView(label(item.name, 16, Color.WHITE, true))
            card.addView(label("${item.category} · до ${"%,d".format(item.maxPrice).replace(',', ' ')} ₽", 13, green))
            val row = LinearLayout(this).apply { gravity = Gravity.END }
            val toggle = Button(this).apply {
                text = if (item.enabled) "Пауза" else "Включить"
                setOnClickListener {
                    val changed = loadItems().toMutableList()
                    changed[index] = item.copy(enabled = !item.enabled)
                    saveItems(changed); renderItems()
                }
            }
            val delete = Button(this).apply {
                text = "Удалить"
                setOnClickListener {
                    val changed = loadItems().toMutableList()
                    changed.removeAt(index); saveItems(changed); renderItems()
                }
            }
            row.addView(toggle); row.addView(delete); card.addView(row)
            val lp = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 }
            listBox.addView(card, lp)
        }
    }

    private fun loadItems(): List<WatchItem> {
        val arr = try { JSONArray(prefs.getString("items", "[]")) } catch (_: Exception) { JSONArray() }
        return (0 until arr.length()).mapNotNull { i ->
            try {
                val o = arr.getJSONObject(i)
                WatchItem(o.getString("name"), o.getString("category"), o.getLong("maxPrice"), o.optBoolean("enabled", true))
            } catch (_: Exception) { null }
        }
    }

    private fun saveItems(items: List<WatchItem>) {
        val arr = JSONArray()
        items.forEach { arr.put(JSONObject().put("name", it.name).put("category", it.category).put("maxPrice", it.maxPrice).put("enabled", it.enabled)) }
        prefs.edit().putString("items", arr.toString()).apply()
    }

    private fun scheduleBackgroundWorker() {
        val request = PeriodicWorkRequestBuilder<MarketCheckWorker>(15, TimeUnit.MINUTES)
            .addTag("br_market_monitor")
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "br_market_monitor", ExistingPeriodicWorkPolicy.KEEP, request
        )
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply { this.text = text; textSize = size.toFloat(); setTextColor(color); if (bold) setTypeface(null, 1); setPadding(0, 5, 0, 5) }
    private fun space(h: Int) = TextView(this).apply { height = h }
    private fun inputWrap(v: EditText) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(0, 8, 0, 8); addView(v)
    }
}
