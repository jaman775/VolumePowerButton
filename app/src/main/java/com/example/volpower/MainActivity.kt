package com.example.volpower

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = Prefs(this)
        status = findViewById(R.id.statusText)

        findViewById<Button>(R.id.openSettingsBtn).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Switch>(R.id.enableSwitch).apply {
            isChecked = prefs.enabled
            setOnCheckedChangeListener { _, checked -> prefs.enabled = checked }
        }

        findViewById<Switch>(R.id.screenOffSwitch).apply {
            isChecked = prefs.screenOffEnabled
            setOnCheckedChangeListener { _, checked -> prefs.screenOffEnabled = checked }
        }

        val container = findViewById<LinearLayout>(R.id.container)
        addSection(container, "up", R.string.vol_up)
        addSection(container, "down", R.string.vol_down)
    }

    override fun onResume() {
        super.onResume()
        val on = isServiceEnabled()
        status.setText(if (on) R.string.status_on else R.string.status_off)
    }

    private fun addSection(parent: LinearLayout, key: String, titleRes: Int) {
        parent.addView(TextView(this).apply {
            setText(titleRes)
            textSize = 18f
            setPadding(0, dp(20), 0, dp(4))
        })

        val actions = Action.values()
        val labels = actions.map { getString(it.label) }

        for (gesture in Gesture.values()) {
            parent.addView(TextView(this).apply { setText(gesture.label) })
            parent.addView(Spinner(this).apply {
                adapter = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    labels
                )
                setSelection(prefs.get(key, gesture).ordinal)
                onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                        prefs.set(key, gesture, actions[pos])
                    }
                    override fun onNothingSelected(p: AdapterView<*>?) {}
                }
            })
        }
    }

    private fun isServiceEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val me = ComponentName(this, VolumeKeyService::class.java).flattenToString()
        return enabled.split(':').any { it.equals(me, ignoreCase = true) }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
