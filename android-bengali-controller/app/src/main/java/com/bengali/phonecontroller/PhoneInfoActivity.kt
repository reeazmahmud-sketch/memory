package com.bengali.phonecontroller

import android.app.ActivityManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.telephony.TelephonyManager
import android.widget.*

class PhoneInfoActivity : BaseVoiceActivity() {

    private lateinit var micBtn: ImageButton
    private lateinit var statusText: TextView
    private lateinit var tvBattery: TextView
    private lateinit var tvStorage: TextView
    private lateinit var tvRam: TextView
    private lateinit var tvModel: TextView
    private lateinit var tvAndroid: TextView
    private lateinit var tvNetwork: TextView
    private lateinit var btnRefresh: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_phone_info)

        micBtn = findViewById(R.id.btnMic)
        statusText = findViewById(R.id.tvStatus)
        tvBattery = findViewById(R.id.tvBattery)
        tvStorage = findViewById(R.id.tvStorage)
        tvRam = findViewById(R.id.tvRam)
        tvModel = findViewById(R.id.tvModel)
        tvAndroid = findViewById(R.id.tvAndroid)
        tvNetwork = findViewById(R.id.tvNetwork)
        btnRefresh = findViewById(R.id.btnRefresh)

        setupMicButton(micBtn, statusText)
        btnRefresh.setOnClickListener { loadInfo() }

        loadInfo()
        tts.speak("${getString(R.string.phone_info_title)}। তথ্য পড়তে মাইকে চাপুন।")
    }

    private fun loadInfo() {
        // Battery
        val battLevel = BatteryHelper.getLevel(this)
        val charging = BatteryHelper.isCharging(this)
        val battText = "$battLevel% ${if (charging) "(${getString(R.string.info_charging)})" else ""}"
        tvBattery.text = "${getString(R.string.info_battery)}: $battText"

        // Storage
        val stat = StatFs(Environment.getExternalStorageDirectory().path)
        val total = stat.blockCountLong * stat.blockSizeLong / (1024 * 1024 * 1024)
        val free = stat.availableBlocksLong * stat.blockSizeLong / (1024 * 1024 * 1024)
        val used = total - free
        tvStorage.text = "${getString(R.string.info_storage)}: ${used}GB / ${total}GB (${getString(R.string.info_free)}: ${free}GB)"

        // RAM
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalRam = memInfo.totalMem / (1024 * 1024)
        val freeRam = memInfo.availMem / (1024 * 1024)
        tvRam.text = "${getString(R.string.info_ram)}: ${freeRam}MB ${getString(R.string.info_free)} / ${totalRam}MB"

        // Model
        tvModel.text = "${getString(R.string.info_model)}: ${Build.MANUFACTURER} ${Build.MODEL}"
        tvAndroid.text = "${getString(R.string.info_android)}: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"

        // Network
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val nc = cm.getNetworkCapabilities(cm.activeNetwork)
        val networkInfo = when {
            nc?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "WiFi"
            nc?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "মোবাইল ডেটা"
            else -> getString(R.string.info_not_connected)
        }
        tvNetwork.text = "${getString(R.string.info_network)}: $networkInfo"
    }

    override fun onVoiceResult(spokenText: String) {
        val cmd = VoiceCommandProcessor.parse(spokenText)
        when (cmd) {
            is VoiceCommandProcessor.VoiceCommand.BatteryStatus -> {
                val level = BatteryHelper.getLevel(this)
                val charging = BatteryHelper.isCharging(this)
                tts.speak("${getString(R.string.tts_battery)} $level ${getString(R.string.tts_percent)}। " +
                    if (charging) getString(R.string.info_charging) else "")
            }
            is VoiceCommandProcessor.VoiceCommand.StorageStatus -> {
                val stat = StatFs(Environment.getExternalStorageDirectory().path)
                val free = stat.availableBlocksLong * stat.blockSizeLong / (1024 * 1024 * 1024)
                tts.speak("${getString(R.string.info_free)} ${getString(R.string.info_storage)} ${free} ${getString(R.string.unit_gb)}")
            }
            else -> handleGlobalCommand(cmd, spokenText)
        }
    }
}
