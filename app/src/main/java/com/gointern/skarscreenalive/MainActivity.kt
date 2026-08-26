package com.gointern.skarscreenalive

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var toggleSwitch: Switch
    private lateinit var grantPermissionButton: Button
    private lateinit var permissionExplanationText: TextView

    private val toggleListener = { _: android.widget.CompoundButton, isChecked: Boolean ->
        onToggleChanged(isChecked)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        toggleSwitch = findViewById(R.id.toggleSwitch)
        grantPermissionButton = findViewById(R.id.grantPermissionButton)
        permissionExplanationText = findViewById(R.id.permissionExplanationText)

        grantPermissionButton.setOnClickListener {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            intent.data = Uri.parse("package:$packageName")
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshUiFromState()
    }

    private fun onToggleChanged(isChecked: Boolean) {
        if (isChecked) {
            val enabled = ScreenAliveController.enable(this)
            if (!enabled) {
                refreshUiFromState()
                return
            }
        } else {
            ScreenAliveController.disable(this)
        }
        refreshUiFromState()
    }

    private fun refreshUiFromState() {
        val hasPermission = ScreenAliveController.hasPermission(this)
        val isActive = ScreenAliveController.isActive(this)

        toggleSwitch.setOnCheckedChangeListener(null)
        toggleSwitch.isEnabled = hasPermission
        toggleSwitch.isChecked = isActive
        toggleSwitch.setOnCheckedChangeListener(toggleListener)

        statusText.text = getString(if (isActive) R.string.status_on else R.string.status_off)

        val permissionUiVisibility = if (hasPermission) View.GONE else View.VISIBLE
        grantPermissionButton.visibility = permissionUiVisibility
        permissionExplanationText.visibility = permissionUiVisibility
    }
}
