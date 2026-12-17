package com.remotee.app

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView

class MainActivity : Activity() {

    private var irManager: ConsumerIrManager? = null
    private lateinit var statusText: TextView
    private var selectedBrand = "Samsung"

    // رموز الأشعة القياسية (Samsung و LG)
    private val samsungCodes = mapOf(
        "POWER" to 0xE0E040BFL,
        "MUTE" to 0xE0E0F00FL,
        "VOL_UP" to 0xE0E0E01FL,
        "VOL_DOWN" to 0xE0E0D02FL,
        "CH_UP" to 0xE0E048B7L,
        "CH_DOWN" to 0xE0E008F7L,
        "UP" to 0xE0E006F9L,
        "DOWN" to 0xE0E08679L,
        "LEFT" to 0xE0E0A659L,
        "RIGHT" to 0xE0E046B9L,
        "OK" to 0xE0E016E9L,
        "BACK" to 0xE0E01AE5L,
        "HOME" to 0xE0E09E61L
    )

    private val lgCodes = mapOf(
        "POWER" to 0x20DF10EFL,
        "MUTE" to 0x20DF906FL,
        "VOL_UP" to 0x20DF40BFL,
        "VOL_DOWN" to 0x20DFC03FL,
        "CH_UP" to 0x20DF00FFL,
        "CH_DOWN" to 0x20DF807FL,
        "UP" to 0x20DF02FDL,
        "DOWN" to 0x20DF827DL,
        "LEFT" to 0x20DFE01FL,
        "RIGHT" to 0x20DF609FL,
        "OK" to 0x20DF22DDL,
        "BACK" to 0x20DF14EBL,
        "HOME" to 0x20DF3EC1L
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL
        irManager = getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#020617"))
            setPadding(40, 56, 40, 48)
        }

        val title = TextView(this).apply {
            text = "ريموتي"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title)

        statusText = TextView(this).apply {
            val hasIr = irManager?.hasIrEmitter() == true
            text = if (hasIr) "جاهز • هاتفك يدعم الأشعة تحت الحمراء (IR)" else "هاتفك لا يحتوي على قطعة IR — سنضيف الواي فاي لاحقاً"
            textSize = 13f
            setTextColor(Color.parseColor(if (hasIr) "#34D399" else "#FBBF24"))
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 28)
        }
        root.addView(statusText)

        // اختيار الماركة
        val brands = arrayOf("Samsung", "LG")
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, brands)
            setBackgroundColor(Color.parseColor("#1E293B"))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                    selectedBrand = brands[pos]
                    (view as? TextView)?.setTextColor(Color.WHITE)
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
        root.addView(spinner, LinearLayout.LayoutParams(-1, 130).apply { bottomMargin = 28 })

        // الصف الأول: تشغيل / إطفاء + كتم
        root.addView(rowOf(
            makeBtn("تشغيل / إطفاء", "POWER", "#E11D48"),
            makeBtn("كتم الصوت", "MUTE", "#1E293B")
        ))

        // الصوت والقنوات
        root.addView(rowOf(
            makeBtn("صوت +", "VOL_UP", "#1E293B"),
            makeBtn("قناة +", "CH_UP", "#1E293B")
        ))
        root.addView(rowOf(
            makeBtn("صوت −", "VOL_DOWN", "#1E293B"),
            makeBtn("قناة −", "CH_DOWN", "#1E293B")
        ))

        // أسهم التنقل
        root.addView(rowOf(makeSpacer(), makeBtn("▲", "UP", "#1E293B"), makeSpacer()))
        root.addView(rowOf(
            makeBtn("▶", "RIGHT", "#1E293B"),
            makeBtn("موافق", "OK", "#4F46E5"),
            makeBtn("◀", "LEFT", "#1E293B")
        ))
        root.addView(rowOf(makeSpacer(), makeBtn("▼", "DOWN", "#1E293B"), makeSpacer()))

        // رجوع + الرئيسية
        root.addView(rowOf(
            makeBtn("رجوع", "BACK", "#1E293B"),
            makeBtn("الرئيسية", "HOME", "#1E293B")
        ))

        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun rowOf(vararg views: View): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            val lp = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 18 }
            layoutParams = lp
            for (v in views) addView(v)
        }
    }

    private fun makeSpacer(): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, 140, 1f).apply {
                setMargins(10, 0, 10, 0)
            }
        }
    }

    private fun makeBtn(label: String, cmd: String, hexColor: String): Button {
        return Button(this).apply {
            text = label
            textSize = 15f
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor(hexColor))
                cornerRadius = 32f
            }
            layoutParams = LinearLayout.LayoutParams(0, 150, 1f).apply {
                setMargins(10, 0, 10, 0)
            }
            setOnClickListener {
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                sendIr(cmd, label)
            }
        }
    }

    private fun sendIr(cmd: String, label: String) {
        val manager = irManager
        if (manager == null || !manager.hasIrEmitter()) {
            statusText.text = "لا توجد قطعة IR في هذا الهاتف"
            return
        }
        val code = if (selectedBrand == "Samsung") samsungCodes[cmd] else lgCodes[cmd]
        if (code == null) {
            statusText.text = "لا يوجد رمز لـ $label"
            return
        }
        val pattern = buildNecPattern(code, isSamsung = selectedBrand == "Samsung")
        manager.transmit(38000, pattern)
        statusText.text = "تم إرسال: $label ($selectedBrand)"
    }

    private fun buildNecPattern(code: Long, isSamsung: Boolean): IntArray {
        val list = mutableListOf<Int>()
        // النبضة الافتتاحية (Leader)
        list.add(if (isSamsung) 4500 else 9000)
        list.add(4500)
        // 32 بت
        for (i in 31 downTo 0) {
            val bit = (code shr i) and 1L
            list.add(560)
            list.add(if (bit == 1L) 1690 else 560)
        }
        list.add(560)
        return list.toIntArray()
    }
}
