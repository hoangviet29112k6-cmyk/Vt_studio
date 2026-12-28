package vn.canonphotobridge

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var usbManager: UsbManager
    private lateinit var status: TextView
    private lateinit var details: TextView
    private val permissionAction = "vn.canonphotobridge.USB_PERMISSION"

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == permissionAction) {
                val device = usbDeviceExtra(intent)
                val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                if (device != null && granted) openAndInspect(device)
                else status.text = "USB permission not granted. Reconnect the camera and try again."
            } else if (intent.action == UsbManager.ACTION_USB_DEVICE_ATTACHED) scanUsb()
            else if (intent.action == UsbManager.ACTION_USB_DEVICE_DETACHED) {
                status.text = "Camera disconnected."
                details.text = "Connect the EOS 750D using a data-capable USB OTG adapter."
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun usbDeviceExtra(intent: Intent): UsbDevice? =
        if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
        else intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        usbManager = getSystemService(Context.USB_SERVICE) as UsbManager
        registerUsbReceiver()
        buildScreen()
        scanUsb()
    }

    @Suppress("DEPRECATION")
    private fun registerUsbReceiver() {
        val filter = IntentFilter().apply {
            addAction(permissionAction)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(usbReceiver, filter, RECEIVER_NOT_EXPORTED)
        else registerReceiver(usbReceiver, filter)
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(0xFF10151D.toInt())
        }
        val title = TextView(this).apply {
            text = "CANON PHOTO STUDIO"
            textSize = 23f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "EOS 750D  •  EVENT WORKFLOW"
            textSize = 12f
            setTextColor(0xFF9FB3C8.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 28)
        }
        status = TextView(this).apply {
            text = "Checking USB connection…"
            textSize = 16f
            setTextColor(0xFF65D6A6.toInt())
            setPadding(0, 12, 0, 12)
        }
        details = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFFE1E8F0.toInt())
            setPadding(0, 8, 0, 20)
        }
        val scan = Button(this).apply {
            text = "SCAN USB CAMERA"
            setOnClickListener { scanUsb() }
        }
        val note = TextView(this).apply {
            text = "\nWORKFLOW STATUS\n1  USB device detection\n2  PTP camera communication — pending\n3  Automatic photo transfer — pending\n4  Preset, frame and logo export — pending\n\nConnect the camera with a USB OTG adapter. Grant permission when Android asks."
            textSize = 13f
            setTextColor(0xFFB8C4D1.toInt())
            setPadding(0, 18, 0, 0)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(details)
        root.addView(scan)
        root.addView(note)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun scanUsb() {
        val devices = usbManager.deviceList.values.toList()
        if (devices.isEmpty()) {
            status.text = "No USB device detected"
            details.text = "Check OTG support, cable, camera power and USB connection."
            return
        }
        val camera = devices.first()
        status.text = "USB device found"
        details.text = "Device: ${camera.deviceName}\nVendor ID: ${camera.vendorId}\nProduct ID: ${camera.productId}\nInterfaces: ${camera.interfaceCount}"
        if (usbManager.hasPermission(camera)) openAndInspect(camera) else requestUsbPermission(camera)
    }

    private fun requestUsbPermission(device: UsbDevice) {
        val intent = Intent(permissionAction).setPackage(packageName)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
        val pending = PendingIntent.getBroadcast(this, 0, intent, flags)
        usbManager.requestPermission(device, pending)
        status.text = "Waiting for USB permission…"
    }

    private fun openAndInspect(device: UsbDevice) {
        val connection = usbManager.openDevice(device)
        if (connection == null) {
            status.text = "Could not open USB device"
            return
        }
        val lines = mutableListOf<String>()
        for (i in 0 until device.interfaceCount) {
            val intf = device.getInterface(i)
            lines += "Interface $i: class=${intf.interfaceClass}, subclass=${intf.interfaceSubclass}, endpoints=${intf.endpointCount}"
            for (e in 0 until intf.endpointCount) {
                val endpoint = intf.getEndpoint(e)
                val type = when (endpoint.type) {
                    UsbConstants.USB_ENDPOINT_XFER_BULK -> "BULK"
                    UsbConstants.USB_ENDPOINT_XFER_INT -> "INTERRUPT"
                    UsbConstants.USB_ENDPOINT_XFER_CONTROL -> "CONTROL"
                    UsbConstants.USB_ENDPOINT_XFER_ISOC -> "ISOCHRONOUS"
                    else -> "UNKNOWN"
                }
                lines += "  Endpoint $e: $type, direction=${endpoint.direction}"
            }
        }
        connection.close()
        status.text = "USB device opened — diagnostic only"
        details.text = lines.joinToString("\n") + "\n\nPTP session and photo transfer are not implemented yet."
    }

    override fun onDestroy() {
        try { unregisterReceiver(usbReceiver) } catch (_: Exception) { }
        super.onDestroy()
    }
}
