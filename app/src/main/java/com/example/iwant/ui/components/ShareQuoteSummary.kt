package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.iwant.data.DealershipQuoteItem
import java.text.NumberFormat
import java.util.Locale

object QuoteShareHelper {
    fun shareQuoteSummary(context: Context, quote: DealershipQuoteItem) {
        val inrFormat = NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN"))
        val netInsurance = (quote.insuranceInr - quote.insuranceDiscountInr).coerceAtLeast(0)
        val passId = "IWANT-${quote.id.uppercase()}-BLR26"

        val summaryText = buildString {
            appendLine("I WANT — Bengaluru On-Road Quote Summary")
            appendLine("Dealership: ${quote.dealershipName} (${quote.area})")
            appendLine("Variant & Color: ${quote.variantAndColor}")
            appendLine("----------------------------------------")
            appendLine("Ex-Showroom: ₹${inrFormat.format(quote.exShowroomInr)}")
            appendLine("RTO & Registration: ₹${inrFormat.format(quote.rtoAndRegistrationInr)}")
            appendLine("Insurance (Net): ₹${inrFormat.format(netInsurance)} (Saved ₹${inrFormat.format(quote.insuranceDiscountInr)})")
            appendLine("Accessories: ₹${inrFormat.format(quote.accessoriesBundleInr)}")
            appendLine("Dealer Discount: -₹${inrFormat.format(quote.cashDiscountInr)}")
            appendLine("----------------------------------------")
            appendLine("Final On-Road Price: ₹${inrFormat.format(quote.finalOnRoadInr)}")
            appendLine("Estimated Delivery: ${quote.deliveryDays} days")
            if (quote.isLockedForShowroomDelivery) {
                appendLine("Price-Lock Pass ID: $passId")
            }
        }.trim()

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "I WANT Quote — ${quote.dealershipName}")
            putExtra(Intent.EXTRA_TEXT, summaryText)
        }

        val chooser = Intent.createChooser(sendIntent, "Share Quote via")
        if (sendIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(chooser)
        } else {
            Toast.makeText(context, "No sharing app available on this device", Toast.LENGTH_SHORT).show()
        }
    }
}
