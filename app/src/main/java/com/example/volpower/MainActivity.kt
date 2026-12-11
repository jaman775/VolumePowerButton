package com.example.volpower

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var container: LinearLayout
    private lateinit var statusCard: View
    private lateinit var statusIcon: ImageView
    private lateinit var statusTitle: TextView
    private lateinit var statusDesc: TextView
    private lateinit var openSettingsBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = Prefs(this)

        statusCard = findViewById(R.id.statusCard)
        statusIcon = findViewById(R.id.statusIcon)
        statusTitle = findViewById(R.id.statusTitle)
        statusDesc = findViewById(R.id.statusDesc)
        openSettingsBtn = findViewById(R.id.openSettingsBtn)
        container = findViewById(R.id.container)

        openSettingsBtn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        val enableSwitch = findViewById<Switch>(R.id.enableSwitch)
        enableSwitch.isChecked = prefs.enabled
        applyEnabledLook(prefs.enabled)
        enableSwitch.setOnCheckedChangeListener { _, checked ->
            prefs.enabled = checked
            applyEnabledLook(checked)
        }
        findViewById<View>(R.id.enableRow).setOnClickListener { enableSwitch.toggle() }

        val screenOffSwitch = findViewById<Switch>(R.id.screenOffSwitch)
        screenOffSwitch.isChecked = prefs.screenOffEnabled
        screenOffSwitch.setOnCheckedChangeListener { _, checked -> prefs.screenOffEnabled = checked }
        findViewById<View>(R.id.screenOffRow).setOnClickListener { screenOffSwitch.toggle() }

        findViewById<View>(R.id.batteryCard).setOnClickListener { openBatterySettings() }

        addSection("up", R.string.vol_up, R.drawable.ic_vol_up)
        addSection("down", R.string.vol_down, R.drawable.ic_vol_down)
    }

    override fun onResume() {
        super.onResume()
        updateStatus(isServiceEnabled())
    }

    private fun updateStatus(on: Boolean) {
        if (on) {
            statusCard.setBackgroundResource(R.drawable.bg_status_on)
            statusIcon.setImageResource(R.drawable.ic_status_on)
            statusTitle.setText(R.string.status_on_title)
            statusDesc.setText(R.string.status_on_desc)
            openSettingsBtn.visibility = View.GONE
        } else {
            statusCard.setBackgroundResource(R.drawable.bg_status_off)
            statusIcon.setImageResource(R.drawable.ic_status_off)
            statusTitle.setText(R.string.status_off_title)
            statusDesc.setText(R.string.status_off_desc)
            openSettingsBtn.visibility = View.VISIBLE
        }
    }

    /** Dim the key cards when key mapping is switched off. */
    private fun applyEnabledLook(enabled: Boolean) {
        container.alpha = if (enabled) 1f else 0.45f
    }

    private fun addSection(key: String, titleRes: Int, iconRes: Int) {
        val inflater = LayoutInflater.from(this)
        val section = inflater.inflate(R.layout.item_section, container, false)
        section.findViewById<TextView>(R.id.sectionTitle).setText(titleRes)
        section.findViewById<ImageView>(R.id.sectionIcon).setImageResource(iconRes)
        val rows = section.findViewById<LinearLayout>(R.id.sectionRows)

        val actions = Action.values()
        val labels = actions.map { getString(it.label) }.toTypedArray()
        val gestures = Gesture.values()

        for ((index, gesture) in gestures.withIndex()) {
            val row = inflater.inflate(R.layout.item_gesture_row, rows, false)
            row.findViewById<TextView>(R.id.rowLabel).setText(gesture.label)
            val value = row.findViewById<TextView>(R.id.rowValue)
            value.setText(prefs.get(key, gesture).label)
            if (index == gestures.lastIndex) row.findViewById<View>(R.id.rowDivider).visibility = View.GONE

            row.findViewById<View>(R.id.rowContent).setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle(gesture.label)
                    .setSingleChoiceItems(labels, prefs.get(key, gesture).ordinal) { dialog, which ->
                        prefs.set(key, gesture, actions[which])
                        value.setText(actions[which].label)
                        dialog.dismiss()
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
            rows.addView(row)
        }
        container.addView(section)
    }

    private fun openBatterySettings() {
        try {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (e: ActivityNotFoundException) {
            try {
                startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
                )
            } catch (e2: ActivityNotFoundException) {
                // nothing else to open
            }
        }
    }

    private fun isServiceEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val me = ComponentName(this, VolumeKeyService::class.java).flattenToString()
        return enabled.split(':').any { it.equals(me, ignoreCase = true) }
    }
}
