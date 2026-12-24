package com.bengali.phonecontroller

/**
 * Parses raw Bengali speech text into structured VoiceCommand objects.
 * Handles common mispronunciations and alternate phrasings.
 */
object VoiceCommandProcessor {

    sealed class VoiceCommand {
        // Flashlight
        object FlashlightOn : VoiceCommand()
        object FlashlightOff : VoiceCommand()
        object FlashlightSOS : VoiceCommand()

        // Phone & SMS
        data class CallPerson(val name: String) : VoiceCommand()
        data class SendSMS(val name: String) : VoiceCommand()

        // Contacts
        object OpenContacts : VoiceCommand()
        object SaveContact : VoiceCommand()
        data class SearchContact(val name: String) : VoiceCommand()

        // Camera / Gallery
        object TakePhoto : VoiceCommand()
        object OpenGallery : VoiceCommand()

        // Notes
        object OpenNotes : VoiceCommand()
        data class SaveNote(val content: String) : VoiceCommand()

        // System info
        object BatteryStatus : VoiceCommand()
        object StorageStatus : VoiceCommand()
        object PhoneInfo : VoiceCommand()

        // Connectivity
        object WifiOn : VoiceCommand()
        object WifiOff : VoiceCommand()
        object BluetoothOn : VoiceCommand()
        object BluetoothOff : VoiceCommand()

        // Navigation
        object GoHome : VoiceCommand()
        object GoBack : VoiceCommand()
        object Help : VoiceCommand()
        object OpenCalculator : VoiceCommand()
        object OpenFileManager : VoiceCommand()
        object OpenBrowser : VoiceCommand()
        object OpenSettings : VoiceCommand()

        // Email
        object OpenEmail : VoiceCommand()
        data class SendEmail(val recipient: String) : VoiceCommand()

        // Yes / No
        object Yes : VoiceCommand()
        object No : VoiceCommand()

        // Unknown
        data class Unknown(val raw: String) : VoiceCommand()
    }

    // --- Keyword lists (Bengali, with common alternates) ---

    private val FLASHLIGHT_ON = setOf(
        "টর্চ চালু", "টর্চ জ্বালাও", "টর্চ জ্বালো", "বাতি চালু", "বাতি জ্বালাও",
        "আলো চালু", "আলো জ্বালাও", "ফ্ল্যাশ চালু", "ফ্ল্যাশলাইট চালু",
        "লাইট চালু", "লাইট জ্বালাও", "আলো দাও"
    )
    private val FLASHLIGHT_OFF = setOf(
        "টর্চ বন্ধ", "টর্চ নিভাও", "টর্চ নেভাও", "বাতি বন্ধ", "বাতি নিভাও",
        "আলো বন্ধ", "আলো নিভাও", "ফ্ল্যাশ বন্ধ", "ফ্ল্যাশলাইট বন্ধ",
        "লাইট বন্ধ", "লাইট নিভাও"
    )
    private val FLASHLIGHT_SOS = setOf(
        "জরুরি সংকেত", "জরুরী সংকেত", "এস ও এস", "সাহায্য সংকেত", "বিপদ সংকেত"
    )

    private val CALL_TRIGGERS = setOf(
        "ফোন করো", "ফোন দাও", "কল করো", "ফোন করুন", "কল দাও",
        "ফোন লাগাও", "রিং করো", "ডাকো"
    )
    private val SMS_TRIGGERS = setOf(
        "মেসেজ পাঠাও", "এসএমএস পাঠাও", "বার্তা পাঠাও", "মেসেজ দাও",
        "টেক্সট পাঠাও", "লিখে পাঠাও", "মেসেজ করো", "এসএমএস করো"
    )

    private val CONTACTS_OPEN = setOf(
        "পরিচিতি খোলো", "পরিচিতি দেখাও", "কন্টাক্ট খোলো", "নম্বর তালিকা",
        "কন্টাক্ট লিস্ট", "পরিচিতি তালিকা"
    )
    private val CONTACTS_SAVE = setOf(
        "নম্বর সেভ করো", "পরিচিতি যোগ করো", "কন্টাক্ট সেভ", "নম্বর রাখো",
        "নতুন পরিচিতি", "পরিচিতি সংরক্ষণ", "নম্বর রাখো", "নাম রাখো"
    )

    private val CAMERA = setOf(
        "ছবি তুলো", "ক্যামেরা খোলো", "ফটো তুলো", "ছবি তোলো", "ক্যামেরা চালু",
        "সেলফি তুলো", "ফটো তোলো"
    )
    private val GALLERY = setOf(
        "ছবি দেখাও", "গ্যালারি খোলো", "ফটো দেখাও", "ছবিগুলো দেখাও",
        "আমার ছবি", "গ্যালারি দেখাও"
    )

    private val NOTES_OPEN = setOf(
        "নোট খোলো", "নোট দেখাও", "লেখা দেখাও", "নোটপ্যাড খোলো"
    )
    private val NOTES_SAVE = setOf(
        "নোট লিখো", "নোট নাও", "লিখে রাখো", "মনে রেখো", "নোট সেভ করো"
    )

    private val BATTERY = setOf(
        "ব্যাটারি কত", "ব্যাটারি", "চার্জ কত", "চার্জ কতটুকু",
        "ব্যাটারি দেখাও", "চার্জ দেখাও"
    )
    private val STORAGE = setOf(
        "স্টোরেজ কত", "স্টোরেজ", "জায়গা কত", "মেমোরি কত",
        "স্টোরেজ দেখাও"
    )
    private val PHONE_INFO = setOf(
        "ফোনের তথ্য", "ফোন তথ্য", "ডিভাইস তথ্য", "ফোন সম্পর্কে"
    )

    private val WIFI_ON = setOf(
        "ওয়াইফাই চালু", "ওয়াইফাই চালু করো", "ওয়াই ফাই চালু",
        "ইন্টারনেট চালু", "নেট চালু"
    )
    private val WIFI_OFF = setOf(
        "ওয়াইফাই বন্ধ", "ওয়াইফাই বন্ধ করো", "ওয়াই ফাই বন্ধ",
        "ইন্টারনেট বন্ধ", "নেট বন্ধ"
    )
    private val BT_ON = setOf(
        "ব্লুটুথ চালু", "ব্লুটুথ চালু করো", "ব্লু টুথ চালু"
    )
    private val BT_OFF = setOf(
        "ব্লুটুথ বন্ধ", "ব্লুটুথ বন্ধ করো", "ব্লু টুথ বন্ধ"
    )

    private val HOME = setOf(
        "হোমে যাও", "মেনু", "হোম", "মূল মেনু", "ফিরে যাও", "প্রথমে যাও"
    )
    private val BACK = setOf(
        "পেছনে যাও", "পেছনে", "বাক করো", "আগের পাতায়"
    )
    private val HELP = setOf(
        "সাহায্য", "হেল্প", "কী বলব", "কীভাবে ব্যবহার করি", "কমান্ড বলো"
    )
    private val CALCULATOR = setOf(
        "ক্যালকুলেটর", "হিসাব করো", "হিসাব", "যোগ বিয়োগ"
    )
    private val FILE_MANAGER = setOf(
        "ফাইল ম্যানেজার", "ফাইল", "ফাইল দেখাও"
    )
    private val BROWSER = setOf(
        "ব্রাউজার খোলো", "ইন্টারনেট ব্রাউজ করো", "গুগল করো", "ওয়েবসাইট খোলো",
        "গুগল খোলো", "ব্রাউজার"
    )
    private val SETTINGS = setOf(
        "সেটিংস খোলো", "সেটিংস", "নিয়ন্ত্রণ", "নিয়ন্ত্রণ কেন্দ্র"
    )
    private val EMAIL_OPEN = setOf(
        "ইমেইল খোলো", "ইমেইল দেখাও", "মেইল খোলো", "জিমেইল খোলো",
        "ইমেইল চেক করো", "আমার মেইল", "ইমেইল"
    )
    private val EMAIL_SEND_TRIGGERS = setOf(
        "ইমেইল পাঠাও", "মেইল পাঠাও", "ইমেইল করো", "মেইল করো",
        "ইমেইল দাও", "ইমেইল লিখো"
    )
    private val YES_WORDS = setOf(
        "হ্যাঁ", "হা", "ঠিক আছে", "করো", "হ্যা", "আচ্ছা", "জী হ্যাঁ", "জি"
    )
    private val NO_WORDS = setOf(
        "না", "করো না", "বাতিল", "নাহ", "নো"
    )

    fun parse(rawText: String): VoiceCommand {
        val text = rawText.trim().lowercase()

        // Yes / No
        if (YES_WORDS.any { text.contains(it) }) return VoiceCommand.Yes
        if (NO_WORDS.any { text.contains(it) }) return VoiceCommand.No

        // Flashlight
        if (FLASHLIGHT_SOS.any { text.contains(it) }) return VoiceCommand.FlashlightSOS
        if (FLASHLIGHT_ON.any { text.contains(it) }) return VoiceCommand.FlashlightOn
        if (FLASHLIGHT_OFF.any { text.contains(it) }) return VoiceCommand.FlashlightOff

        // WiFi / BT before general checks
        if (WIFI_ON.any { text.contains(it) }) return VoiceCommand.WifiOn
        if (WIFI_OFF.any { text.contains(it) }) return VoiceCommand.WifiOff
        if (BT_ON.any { text.contains(it) }) return VoiceCommand.BluetoothOn
        if (BT_OFF.any { text.contains(it) }) return VoiceCommand.BluetoothOff

        // Call — extract name after trigger
        for (trigger in CALL_TRIGGERS) {
            if (text.contains(trigger)) {
                val name = extractNameAfterTrigger(text, trigger)
                return if (name.isNotBlank()) VoiceCommand.CallPerson(name)
                else VoiceCommand.CallPerson("")
            }
        }

        // SMS — extract name after trigger
        for (trigger in SMS_TRIGGERS) {
            if (text.contains(trigger)) {
                val name = extractNameAfterTrigger(text, trigger)
                return if (name.isNotBlank()) VoiceCommand.SendSMS(name)
                else VoiceCommand.SendSMS("")
            }
        }

        // Contacts
        if (CONTACTS_SAVE.any { text.contains(it) }) return VoiceCommand.SaveContact
        if (CONTACTS_OPEN.any { text.contains(it) }) return VoiceCommand.OpenContacts

        // Camera / Gallery
        if (CAMERA.any { text.contains(it) }) return VoiceCommand.TakePhoto
        if (GALLERY.any { text.contains(it) }) return VoiceCommand.OpenGallery

        // Notes
        if (NOTES_SAVE.any { text.contains(it) }) return VoiceCommand.SaveNote(text)
        if (NOTES_OPEN.any { text.contains(it) }) return VoiceCommand.OpenNotes

        // System info
        if (BATTERY.any { text.contains(it) }) return VoiceCommand.BatteryStatus
        if (STORAGE.any { text.contains(it) }) return VoiceCommand.StorageStatus
        if (PHONE_INFO.any { text.contains(it) }) return VoiceCommand.PhoneInfo

        // Navigation
        if (HOME.any { text.contains(it) }) return VoiceCommand.GoHome
        if (BACK.any { text.contains(it) }) return VoiceCommand.GoBack
        if (HELP.any { text.contains(it) }) return VoiceCommand.Help
        if (CALCULATOR.any { text.contains(it) }) return VoiceCommand.OpenCalculator
        if (FILE_MANAGER.any { text.contains(it) }) return VoiceCommand.OpenFileManager
        if (BROWSER.any { text.contains(it) }) return VoiceCommand.OpenBrowser
        if (SETTINGS.any { text.contains(it) }) return VoiceCommand.OpenSettings

        // Email
        for (trigger in EMAIL_SEND_TRIGGERS) {
            if (text.contains(trigger)) {
                val name = extractNameAfterTrigger(text, trigger)
                return VoiceCommand.SendEmail(name)
            }
        }
        if (EMAIL_OPEN.any { text.contains(it) }) return VoiceCommand.OpenEmail

        return VoiceCommand.Unknown(rawText)
    }

    private fun extractNameAfterTrigger(text: String, trigger: String): String {
        val idx = text.indexOf(trigger)
        if (idx < 0) return ""
        val after = text.substring(idx + trigger.length).trim()
        // Remove common filler words
        return after.removePrefix("কে").removePrefix("কে ").trim()
    }
}
