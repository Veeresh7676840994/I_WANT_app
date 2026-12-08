package com.example.iwant.data

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

object DeliveryCalendarAndLogSync {

    fun openCalendarForDelivery(
        context: Context,
        dealershipName: String,
        vehicleLabel: String,
        lockedPriceText: String,
        slotLabel: String,
    ) {
        val startMillis = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 2)
            set(Calendar.HOUR_OF_DAY, 11)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endMillis = startMillis + (90 * 60 * 1000L)

        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, "Car Delivery & Cake Cutting: $vehicleLabel")
            putExtra(CalendarContract.Events.EVENT_LOCATION, dealershipName)
            putExtra(
                CalendarContract.Events.DESCRIPTION,
                "Locked On-Road: $lockedPriceText | Slot: $slotLabel | PDI, HSRP, FASTag & showroom celebration.",
            )
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
        }

        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            Toast.makeText(context, "No calendar app found on device", Toast.LENGTH_SHORT).show()
        }
    }

    fun recordClosedTestDayNote(
        context: Context,
        dayNumber: Int,
        dateLabel: String,
        note: String,
    ) {
        val prefs = context.getSharedPreferences("iwant_closed_test_days_vault", Context.MODE_PRIVATE)
        val existingArray = try {
            JSONArray(prefs.getString("days_json", "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }

        val clampedDay = dayNumber.coerceIn(1, 14)
        val filtered = JSONArray()
        for (i in 0 until existingArray.length()) {
            val obj = existingArray.optJSONObject(i) ?: continue
            if (obj.optInt("dayNumber", -1) != clampedDay) {
                filtered.put(obj)
            }
        }

        val newEntry = JSONObject().apply {
            put("id", "day_${clampedDay}_${System.currentTimeMillis()}")
            put("dayNumber", clampedDay)
            put("dateLabel", dateLabel)
            put("note", note)
        }
        filtered.put(newEntry)

        prefs.edit().putString("days_json", filtered.toString()).apply()
        Toast.makeText(context, "Saved Day $clampedDay note ($dateLabel)", Toast.LENGTH_SHORT).show()
    }
}
