package com.you1mak.ds4light.data

import android.hardware.BatteryState
import android.view.InputDevice
import com.you1mak.ds4light.Ds4LightService
import kotlin.math.roundToInt

/**
 * Pure public InputDevice scanner for controller diagnostics & battery status.
 * Uses zero extra permissions.
 */
object ControllerScanner {
    fun scanAll(): List<ControllerInfo> {
        val result = mutableListOf<ControllerInfo>()
        for (id in InputDevice.getDeviceIds()) {
            val device = InputDevice.getDevice(id) ?: continue
            val isSupported = Ds4LightService.isLikelySupportedController(device)
            val hasRgb = Ds4LightService.findRgbLight(device) != null
            if (!isSupported && !hasRgb) continue

            val battery = runCatching { device.batteryState }.getOrNull()
            val present = battery?.isPresent == true
            val percent = if (present && battery != null && !battery.capacity.isNaN()) {
                (battery.capacity * 100f).roundToInt().coerceIn(0, 100)
            } else {
                null
            }
            val statusCode = if (present && battery != null) {
                battery.status
            } else {
                BatteryState.STATUS_UNKNOWN
            }

            result.add(
                ControllerInfo(
                    deviceId = device.id,
                    name = device.name?.takeIf { it.isNotBlank() } ?: "Controller",
                    vendorId = device.vendorId,
                    productId = device.productId,
                    hasRgbLight = hasRgb,
                    isLikelySupported = isSupported,
                    batteryPresent = present,
                    batteryPercent = percent,
                    batteryStatusCode = statusCode
                )
            )
        }
        return result.sortedWith(
            compareByDescending<ControllerInfo> { it.hasRgbLight }
                .thenByDescending { it.isLikelySupported }
        )
    }

    fun pickPrimary(devices: List<ControllerInfo>): ControllerInfo? =
        devices.firstOrNull { it.hasRgbLight } ?: devices.firstOrNull()
}
