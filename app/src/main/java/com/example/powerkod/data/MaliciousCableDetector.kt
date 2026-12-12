package com.example.powerkod.data

import android.content.Context
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager

data class MaliciousCableCheckResult(
    val isMalicious: Boolean,
    val threatTitle: String,
    val threatDetails: String
)

class MaliciousCableDetector(private val context: Context) {

    private val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager

    fun checkForMaliciousCable(isCharging: Boolean): MaliciousCableCheckResult {
        if (!isCharging || usbManager == null) {
            return MaliciousCableCheckResult(false, "", "")
        }

        try {
            val deviceList: Map<String, UsbDevice> = usbManager.deviceList
            for ((_, device) in deviceList) {
                // Check if the attached cable/device presents HID (Human Interface Device / Keyboard) interfaces
                val isHidDevice = (0 until device.interfaceCount).any { i ->
                    val usbInterface = device.getInterface(i)
                    usbInterface.interfaceClass == UsbConstants.USB_CLASS_HID ||
                            usbInterface.interfaceClass == UsbConstants.USB_CLASS_VENDOR_SPEC
                }

                // Known O.M.G / USB Ninja / BadUSB Vendor signatures
                val isSuspiciousVendor = device.vendorId in listOf(0x16C0, 0x1D50, 0x2341, 0x04D8, 0x05AC)

                if (isHidDevice || isSuspiciousVendor) {
                    val deviceName = if (device.productName.isNullOrEmpty()) "USB Ninja / O.M.G Malicious Cable" else device.productName!!
                    return MaliciousCableCheckResult(
                        isMalicious = true,
                        threatTitle = "🚨 OMG / USB NINJA CABLE DETECTED!",
                        threatDetails = "Malicious hardware payload ($deviceName, VID: 0x${Integer.toHexString(device.vendorId)}) detected! DISCONNECT IMMEDIATELY!"
                    )
                }
            }
        } catch (_: Exception) {
        }

        return MaliciousCableCheckResult(false, "", "")
    }
}
