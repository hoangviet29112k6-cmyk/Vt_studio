package vn.canonphotobridge

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var usbManager: UsbManager
    private lateinit var status: TextView
    private lateinit var details: TextView
    private lateinit var scanButton: Button
    private val permissionAction = "vn.canonphotobridge.USB_PERMISSION"

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == permissionAction) {
                val device = usbDeviceExtra(intent)
                val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                if (device != null && granted) openAndInspect(device)
                else status.text = "USB ACCESS DENIED • CHECK PERMISSION"
            } else if (intent.action == UsbManager.ACTION_USB_DEVICE_ATTACHED) scanUsb()
            else if (intent.action == UsbManager.ACTION_USB_DEVICE_DETACHED) {
                status.text = "CAMERA DISCONNECTED"
                details.text = "Reconnect the EOS 750D using a data-capable USB OTG adapter."
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun usbDeviceExtra(intent: Intent): UsbDevice? =
        if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
        else intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF09090F.toInt()
        window.navigationBarColor = 0xFF09090F.toInt()
        if (Build.VERSION.SDK_INT >= 23) window.decorView.systemUiVisibility = 0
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

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun panel(color: Int = 0xFF151521.toInt(), stroke: Int = 0xFF343044.toInt(), radius: Int = 18): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke)
        }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
        }

    private fun sectionTitle(kicker: String, title: String): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(label(kicker, 10f, 0xFFFF4F9A.toInt(), true))
            addView(label(title, 19f, 0xFFF5F2FF.toInt(), true).apply { setPadding(0, dp(3), 0, 0) })
        }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(28))
            setBackgroundColor(0xFF09090F.toInt())
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; weightSum = 1f }
        brand.addView(label("FCC-FUSHICO", 22f, 0xFFFFFFFF.toInt(), true))
        brand.addView(label("CLB TRUYỀN THÔNG  •  PHOTO STUDIO", 9f, 0xFFB8FF3B.toInt(), true).apply { setPadding(0, dp(3), 0, 0) })
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(label("PUNK\nEDITION", 10f, 0xFFFF4F9A.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(7), dp(10), dp(7))
            background = panel(0xFF241426.toInt(), 0xFFFF4F9A.toInt(), 10)
        })
        root.addView(top)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(18))
            background = panel(0xFF171521.toInt(), 0xFF6650A4.toInt(), 22)
            setBackgroundTintList(null)
            elevation = dp(3).toFloat()
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.fushico_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Fushico camera club logo"
        }
        hero.addView(logo, LinearLayout.LayoutParams(dp(112), dp(112)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            bottomMargin = dp(12)
        })
        val heroTag = label("FCC-FUSHICO  /  EVENT PHOTO STUDIO", 10f, 0xFFB8FF3B.toInt(), true)
        hero.addView(heroTag)
        hero.addView(label("CAPTURE.\nCONNECT.\nCREATE.", 32f, 0xFFFFFFFF.toInt(), true).apply {
            setPadding(0, dp(12), 0, dp(7))
            letterSpacing = 0.02f
        })
        hero.addView(label("Your event workflow starts here.", 13f, 0xFFB9B5C8.toInt()))
        val cameraChip = label("EOS 750D  /  USB OTG", 11f, 0xFFFF78B7.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = panel(0xFF251729.toInt(), 0xFF9B3E79.toInt(), 9)
        }
        hero.addView(cameraChip, LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(18) })
        root.addView(hero, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(22) })

        root.addView(sectionTitle("01 / CONNECTION", "Camera link"), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(26); bottomMargin = dp(12)
        })

        val connection = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = panel()
        }
        val statusRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        statusRow.addView(label("LIVE STATUS", 10f, 0xFF8D879F.toInt(), true), LinearLayout.LayoutParams(0, -2, 1f))
        status = label("SCANNING USB…", 11f, 0xFFB8FF3B.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(9), dp(6), dp(9), dp(6))
            background = panel(0xFF202B18.toInt(), 0xFF789C32.toInt(), 8)
        }
        statusRow.addView(status)
        connection.addView(statusRow)
        details = label("Connect your Canon camera with a USB OTG cable.", 12f, 0xFFD0CCDA.toInt()).apply {
            setPadding(0, dp(13), 0, 0)
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        connection.addView(details)
        root.addView(connection, LinearLayout.LayoutParams(-1, -2))

        scanButton = Button(this).apply {
            text = "↻   SCAN CAMERA"
            textSize = 13f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            setTextColor(0xFF11110B.toInt())
            isAllCaps = false
            background = panel(0xFFB8FF3B.toInt(), 0xFFB8FF3B.toInt(), 12)
            setPadding(dp(12), dp(7), dp(12), dp(7))
            setOnClickListener { scanUsb() }
        }
        root.addView(scanButton, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(12) })

        root.addView(sectionTitle("02 / WORKFLOW", "Studio pipeline"), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(27); bottomMargin = dp(12)
        })
        val steps = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(4), dp(15), dp(4))
            background = panel()
        }
        addStep(steps, "01", "USB DEVICE DETECTION", "Active • device scan and interface diagnostics", true)
        addStep(steps, "02", "PTP CAMERA CONTROL", "In development • camera communication", false)
        addStep(steps, "03", "AUTO PHOTO TRANSFER", "In development • import original photos", false)
        addStep(steps, "04", "PRESET / FRAME / LOGO", "In development • event-ready export", false)
        root.addView(steps)

        root.addView(label("FCC-FUSHICO  •  BÌNH TĨNH – HỒNG ĐÀ – CÒN NỮA", 9f, 0xFF777184.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(22), 0, dp(4))
        })
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(root)
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }
        setContentView(scroll)
    }

    private fun addStep(parent: LinearLayout, number: String, title: String, subtitle: String, active: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(13), 0, dp(13))
        }
        val numberView = label(number, 12f, if (active) 0xFFB8FF3B.toInt() else 0xFFFF4F9A.toInt(), true).apply {
            gravity = Gravity.CENTER
            background = panel(if (active) 0xFF202B18.toInt() else 0xFF251729.toInt(),
                if (active) 0xFF789C32.toInt() else 0xFF71365D.toInt(), 8)
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        row.addView(numberView)
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
            addView(label(title, 11f, 0xFFF3F0FA.toInt(), true))
            addView(label(subtitle, 10f, 0xFF928DA1.toInt()).apply { setPadding(0, dp(3), 0, 0) })
        }
        row.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        parent.addView(row)
        if (number != "04") {
            parent.addView(View(this).apply { setBackgroundColor(0xFF302B3B.toInt()) },
                LinearLayout.LayoutParams(-1, dp(1)))
        }
    }

    private fun scanUsb() {
        val devices = usbManager.deviceList.values.toList()
        if (devices.isEmpty()) {
            status.text = "NO CAMERA FOUND"
            details.text = "Check OTG support, cable, camera power and USB connection. Then scan again."
            return
        }
        val camera = devices.first()
        status.text = "USB DEVICE FOUND"
        details.text = "Device: ${camera.deviceName}\nVendor ID: ${camera.vendorId}\nProduct ID: ${camera.productId}\nInterfaces: ${camera.interfaceCount}"
        if (usbManager.hasPermission(camera)) openAndInspect(camera) else requestUsbPermission(camera)
    }

    private fun requestUsbPermission(device: UsbDevice) {
        val intent = Intent(permissionAction).setPackage(packageName)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
        val pending = PendingIntent.getBroadcast(this, 0, intent, flags)
        usbManager.requestPermission(device, pending)
        status.text = "WAITING FOR ACCESS"
    }

    private fun openAndInspect(device: UsbDevice) {
        val connection = usbManager.openDevice(device)
        if (connection == null) {
            status.text = "CANNOT OPEN USB"
            details.text = "Android detected the device but could not open it. Reconnect and grant USB permission."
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
        status.text = "USB OPENED • DIAGNOSTIC"
        details.text = lines.joinToString("\n") + "\n\nPTP session and photo transfer are not implemented yet."
    }

    override fun onDestroy() {
        try { unregisterReceiver(usbReceiver) } catch (_: Exception) { }
        super.onDestroy()
    }
}
