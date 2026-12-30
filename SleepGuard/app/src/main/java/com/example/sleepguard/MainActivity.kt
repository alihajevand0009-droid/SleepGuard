package com.example.sleepguard

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.view.ViewGroup
import android.graphics.Color
import android.text.TextUtils

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val title = TextView(this).apply {
            text = "SleepGuard"
            textSize = 28f
            setTextColor(Color.BLACK)
        }
        val info = TextView(this).apply {
            text = "از ساعت ۳ بامداد، اگر ۱۵ دقیقه هیچ تعاملی با گوشی ثبت نشود، صفحه قفل می‌شود. برای کارکرد، دو دسترسی زیر را فعال کنید."
            textSize = 16f
            setPadding(0, 24, 0, 24)
        }
        val adminButton = Button(this).apply {
            text = "۱) فعال‌کردن مجوز قفل صفحه"
            setOnClickListener {
                val dpm = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
                val admin = ComponentName(this@MainActivity, SleepGuardAdminReceiver::class.java)
                startActivity(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                    putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
                    putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                        "این مجوز فقط برای قفل‌کردن صفحه پس از ۱۵ دقیقه بی‌تحرکی در بازه شبانه استفاده می‌شود.")
                })
            }
        }
        val accessibilityButton = Button(this).apply {
            text = "۲) بازکردن تنظیمات دسترس‌پذیری"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        val note = TextView(this).apply {
            text = "در فهرست خدمات نصب‌شده، SleepGuard را پیدا و روشن کنید. اندروید ممکن است برای فعال‌سازی، تأیید جداگانه بخواهد. برای توقف برنامه، همین دسترسی را خاموش کنید."
            textSize = 14f
            setPadding(0, 24, 0, 0)
        }

        layout.addView(title)
        layout.addView(info)
        layout.addView(adminButton, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        layout.addView(accessibilityButton, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        layout.addView(note)
        setContentView(layout)
    }
}
