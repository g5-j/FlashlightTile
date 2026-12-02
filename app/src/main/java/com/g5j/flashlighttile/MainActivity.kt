package com.g5j.flashlighttile

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 48, 28, 32)
        }

        val title = TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
        }

        val description = TextView(this).apply {
            text = getString(R.string.app_description)
            textSize = 16f
            setPadding(0, 18, 0, 24)
        }

        statusView = TextView(this).apply {
            textSize = 15f
            setPadding(0, 8, 0, 20)
        }

        val permissionButton = Button(this).apply {
            text = getString(R.string.grant_permission)
            setOnClickListener { requestCameraPermission() }
        }

        val instructions = TextView(this).apply {
            text = getString(R.string.add_tile_instructions)
            textSize = 15f
            setPadding(0, 28, 0, 0)
        }

        root.addView(title, matchWrap())
        root.addView(description, matchWrap())
        root.addView(statusView, matchWrap())
        root.addView(permissionButton, matchWrap())
        root.addView(instructions, matchWrap())
        setContentView(root)
        updatePermissionState()
    }

    override fun onResume() {
        super.onResume()
        if (::statusView.isInitialized) updatePermissionState()
    }

    private fun matchWrap(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

    private fun requestCameraPermission() {
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), REQUEST_CAMERA)
        } else {
            updatePermissionState()
        }
    }

    private fun updatePermissionState() {
        val granted = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        statusView.text = if (granted) {
            getString(R.string.permission_granted)
        } else {
            getString(R.string.permission_required)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CAMERA) updatePermissionState()
    }

    companion object {
        private const val REQUEST_CAMERA = 1001
    }
}
