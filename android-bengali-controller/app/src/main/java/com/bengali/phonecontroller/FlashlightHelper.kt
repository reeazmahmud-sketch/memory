package com.bengali.phonecontroller

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.util.Log

object FlashlightHelper {

    private var cameraId: String? = null
    private var isOn = false

    private fun getCameraId(context: Context): String? {
        if (cameraId != null) return cameraId
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        for (id in manager.cameraIdList) {
            val chars = manager.getCameraCharacteristics(id)
            val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            val facing = chars.get(CameraCharacteristics.LENS_FACING)
            if (hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK) {
                cameraId = id
                return id
            }
        }
        return null
    }

    fun turnOn(context: Context) {
        try {
            val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val id = getCameraId(context) ?: return
            manager.setTorchMode(id, true)
            isOn = true
        } catch (e: Exception) {
            Log.e("Flashlight", "turnOn error: ${e.message}")
        }
    }

    fun turnOff(context: Context) {
        try {
            val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val id = getCameraId(context) ?: return
            manager.setTorchMode(id, false)
            isOn = false
        } catch (e: Exception) {
            Log.e("Flashlight", "turnOff error: ${e.message}")
        }
    }

    fun toggle(context: Context): Boolean {
        return if (isOn) { turnOff(context); false } else { turnOn(context); true }
    }

    fun isFlashOn() = isOn

    fun hasFlash(context: Context): Boolean {
        return getCameraId(context) != null
    }
}
