package com.g5j.flashlighttile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class FlashlightTileService : TileService() {

    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null
    private var torchCallback: CameraManager.TorchCallback? = null
    private var torchOn = false
    private var cameraAvailable = false

    override fun onCreate() {
        super.onCreate()
        cameraManager = getSystemService(CameraManager::class.java)
    }

    override fun onStartListening() {
        super.onStartListening()
        refreshCamera()
        registerTorchCallback()
        updateTile()
    }

    override fun onStopListening() {
        unregisterTorchCallback()
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()

        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivityAndCollapse(intent)
            return
        }

        refreshCamera()
        val id = cameraId
        if (!cameraAvailable || id == null) {
            updateTile()
            return
        }

        try {
            cameraManager.setTorchMode(id, !torchOn)
        } catch (_: CameraAccessException) {
            cameraAvailable = false
        } catch (_: SecurityException) {
            cameraAvailable = false
        } catch (_: IllegalArgumentException) {
            cameraAvailable = false
        }
        updateTile()
    }

    private fun refreshCamera() {
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            cameraId = null
            cameraAvailable = false
            torchOn = false
            return
        }

        try {
            var foundId: String? = null
            for (id in cameraManager.cameraIdList) {
                val characteristics = cameraManager.getCameraCharacteristics(id)
                val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
                if (hasFlash && (facing == CameraCharacteristics.LENS_FACING_BACK || facing == null)) {
                    foundId = id
                    break
                }
            }

            if (foundId == null) {
                cameraId = null
                cameraAvailable = false
                torchOn = false
            } else {
                if (cameraId != foundId) {
                    torchOn = false
                }
                cameraId = foundId
                cameraAvailable = true
            }
        } catch (_: CameraAccessException) {
            cameraAvailable = false
        } catch (_: SecurityException) {
            cameraAvailable = false
        }
    }

    private fun registerTorchCallback() {
        unregisterTorchCallback()
        val callback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(id: String, enabled: Boolean) {
                if (id == cameraId) {
                    torchOn = enabled
                    cameraAvailable = true
                    updateTile()
                }
            }

            override fun onTorchModeUnavailable(id: String) {
                if (id == cameraId) {
                    cameraAvailable = false
                    updateTile()
                }
            }
        }
        torchCallback = callback
        cameraManager.registerTorchCallback(mainExecutor, callback)
    }

    private fun unregisterTorchCallback() {
        torchCallback?.let {
            cameraManager.unregisterTorchCallback(it)
        }
        torchCallback = null
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        tile.state = when {
            !cameraAvailable -> Tile.STATE_UNAVAILABLE
            torchOn -> Tile.STATE_ACTIVE
            else -> Tile.STATE_INACTIVE
        }
        tile.label = getString(R.string.tile_label)
        tile.subtitle = when {
            !cameraAvailable -> getString(R.string.tile_unavailable)
            torchOn -> getString(R.string.tile_on)
            else -> getString(R.string.tile_off)
        }
        tile.updateTile()
    }
}
