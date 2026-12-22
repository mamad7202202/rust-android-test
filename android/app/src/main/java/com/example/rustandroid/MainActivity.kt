package com.example.rustandroid

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private data class Expense(
    val id: String,
    val title: String,
    val amount: Long,
    val createdAt: Long
)

class MainActivity : AppCompatActivity() {

    companion object {
        private const val PREFERENCES = "expense_tracker"
        private const val EXPENSES_KEY = "expenses"
        private val GREEN = Color.rgb(11, 110, 79)
        private val INK = Color.rgb(30, 41, 59)
        private val MUTED = Color.rgb(100, 116, 139)
        private val SURFACE = Color.WHITE
        private val BACKGROUND = Color.rgb(246, 248, 247)
        private val LOCALE = Locale("fa", "IR")

        init {
            System.loadLibrary("rust_android_test")
        }
    }

    private external fun sumExpenses(amounts: LongArray): Long

    private val expenses = mutableListOf<Expense>()
    private lateinit var totalText: TextView
    private lateinit var listContainer: LinearLayout
    private lateinit var emptyText: TextView
    private lateinit var titleInput: EditText
    private lateinit var amountInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        expenses.addAll(loadExpenses())
        setContentView(createContent())
        renderExpenses()
    }

    private fun createContent(): ScrollView {
        val scrollView = ScrollView(this).apply {
            setBackgroundColor(BACKGROUND)
            isFillViewport = true
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = LinearLayout.RTL
            setPadding(dp(22), dp(28), dp(22), dp(28))
        }
        scrollView.addView(content)

        content.addView(text("خرج‌هات رو مرتب نگه دار", 26, INK, bold = true))
        content.addView(text("ساده، سریع و فقط روی همین گوشی", 14, MUTED).withTopMargin(6))

        val summary = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = LinearLayout.RTL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
            background = rounded(GREEN, 18)
        }
        summary.addView(text("مجموع هزینه‌ها", 14, Color.WHITE))
        totalText = text("۰ تومان", 26, Color.WHITE, bold = true).withTopMargin(8)
        summary.addView(totalText)
        content.addView(summary.withTopMargin(24))

        content.addView(text("ثبت هزینهٔ جدید", 19, INK, bold = true).withTopMargin(28))
        titleInput = editText("برای چی هزینه کردی؟", InputType.TYPE_CLASS_TEXT)
        content.addView(titleInput.withTopMargin(12))
        amountInput = editText("مبلغ به تومان", InputType.TYPE_CLASS_NUMBER)
        content.addView(amountInput.withTopMargin(10))

        val addButton = Button(this).apply {
            text = "ثبت هزینه"
            isAllCaps = false
            textSize = 16f
            minHeight = dp(52)
            setTextColor(Color.WHITE)
            backgroundTintList = android.content.res.ColorStateList.valueOf(GREEN)
            setOnClickListener { addExpense() }
        }
        content.addView(addButton.withTopMargin(12))

        content.addView(text("هزینه‌های اخیر", 19, INK, bold = true).withTopMargin(30))
        emptyText = text("هنوز هزینه‌ای ثبت نکردی.", 15, MUTED).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(24), dp(12), dp(24))
        }
        content.addView(emptyText.withTopMargin(8))
        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = LinearLayout.RTL
        }
        content.addView(listContainer.withTopMargin(8))
        return scrollView
    }

    private fun addExpense() {
        val title = titleInput.text.toString().trim()
        val rawAmount = normalizeDigits(amountInput.text.toString())
            .replace(",", "")
            .replace("٬", "")
            .trim()
        val amount = rawAmount.toLongOrNull()

        if (title.isBlank()) {
            titleInput.error = "عنوان هزینه را وارد کن"
            titleInput.requestFocus()
            return
        }
        titleInput.error = null
        if (amount == null || amount <= 0L) {
            amountInput.error = "یک مبلغ معتبر و بزرگ‌تر از صفر وارد کن"
            amountInput.requestFocus()
            return
        }
        amountInput.error = null

        expenses.add(0, Expense(UUID.randomUUID().toString(), title, amount, System.currentTimeMillis()))
        saveExpenses()
        titleInput.text.clear()
        amountInput.text.clear()
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(amountInput.windowToken, 0)
        titleInput.clearFocus()
        renderExpenses()
    }

    private fun renderExpenses() {
        totalText.text = "${formatNumber(sumExpenses(expenses.map { it.amount }.toLongArray()))} تومان"
        listContainer.removeAllViews()
        emptyText.visibility = if (expenses.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE

        expenses.forEach { expense ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutDirection = LinearLayout.RTL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(12), dp(10), dp(12))
                background = rounded(SURFACE, 14)
            }
            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutDirection = LinearLayout.RTL
            }
            details.addView(text(expense.title, 16, INK, bold = true))
            details.addView(
                text(
                    "${formatNumber(expense.amount)} تومان · ${formatDate(expense.createdAt)}",
                    12,
                    MUTED
                ).withTopMargin(5)
            )
            row.addView(details, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

            val deleteButton = Button(this).apply {
                text = "حذف"
                isAllCaps = false
                textSize = 13f
                setTextColor(GREEN)
                backgroundTintList = android.content.res.ColorStateList.valueOf(Color.TRANSPARENT)
                setOnClickListener {
                    expenses.removeAll { it.id == expense.id }
                    saveExpenses()
                    renderExpenses()
                }
            }
            row.addView(deleteButton)
            listContainer.addView(row.withBottomMargin(8))
        }
    }

    private fun loadExpenses(): List<Expense> {
        val saved = getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString(EXPENSES_KEY, null) ?: return emptyList()
        return try {
            val json = JSONArray(saved)
            (0 until json.length()).mapNotNull { index ->
                val item = json.optJSONObject(index) ?: return@mapNotNull null
                val id = item.optString("id")
                val title = item.optString("title").trim()
                val amount = item.optLong("amount")
                val createdAt = item.optLong("createdAt")
                if (id.isBlank() || title.isBlank() || amount <= 0L) null
                else Expense(id, title, amount, createdAt)
            }.sortedByDescending { it.createdAt }
        } catch (_: JSONException) {
            Toast.makeText(this, "هزینه‌های ذخیره‌شده خوانده نشدند.", Toast.LENGTH_LONG).show()
            emptyList()
        }
    }

    private fun saveExpenses() {
        val json = JSONArray()
        expenses.forEach { expense ->
            json.put(
                JSONObject()
                    .put("id", expense.id)
                    .put("title", expense.title)
                    .put("amount", expense.amount)
                    .put("createdAt", expense.createdAt)
            )
        }
        getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putString(EXPENSES_KEY, json.toString())
            .apply()
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.START
        }

    private fun editText(hintText: String, type: Int) = EditText(this).apply {
        hint = hintText
        inputType = type
        textSize = 16f
        setTextColor(INK)
        setHintTextColor(MUTED)
        setSingleLine(true)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = rounded(SURFACE, 12, Color.rgb(226, 232, 240))
    }

    private fun rounded(color: Int, radius: Int, stroke: Int? = null) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            stroke?.let { setStroke(dp(1), it) }
        }

    private fun formatNumber(value: Long) = NumberFormat.getIntegerInstance(LOCALE).format(value)

    private fun formatDate(value: Long) =
        SimpleDateFormat("yyyy/MM/dd  HH:mm", LOCALE).format(Date(value))

    private fun normalizeDigits(value: String): String = buildString(value.length) {
        value.forEach { char ->
            append(
                when (char) {
                    in '۰'..'۹' -> char.code - '۰'.code
                    in '٠'..'٩' -> char.code - '٠'.code
                    else -> char.code
                }.let { if (it in 0..9) ('0'.code + it).toChar() else char }
            )
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun android.view.View.withTopMargin(value: Int) = apply {
        val params = (layoutParams as? LinearLayout.LayoutParams)
            ?: LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        params.topMargin = dp(value)
        layoutParams = params
    }

    private fun android.view.View.withBottomMargin(value: Int) = apply {
        val params = (layoutParams as? LinearLayout.LayoutParams)
            ?: LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        params.bottomMargin = dp(value)
        layoutParams = params
    }
}
