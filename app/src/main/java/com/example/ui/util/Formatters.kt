package com.example.ui.util

import androidx.compose.ui.graphics.Color
import com.example.data.local.model.ClientType
import com.example.data.local.model.DealStage
import com.example.data.local.model.PropertyStatus
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldMedium
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object EstateFormatters {
  private val currencyFormat: NumberFormat =
    NumberFormat.getCurrencyInstance(Locale.US).apply {
      maximumFractionDigits = 0
    }

  fun formatCurrency(amount: Double): String = currencyFormat.format(amount)

  fun formatCompactCurrency(amount: Double): String {
    val absVal = abs(amount)
    return when {
      absVal >= 1_000_000 -> String.format(Locale.US, "$%.2fM", amount / 1_000_000.0)
      absVal >= 1_000 -> String.format(Locale.US, "$%.0fK", amount / 1_000.0)
      else -> formatCurrency(amount)
    }
  }

  fun calculateCommission(dealValue: Double, ratePercent: Double): Double =
    dealValue * (ratePercent / 100.0)

  fun statusColor(status: PropertyStatus): Color =
    when (status) {
      PropertyStatus.AVAILABLE -> SuccessGreen
      PropertyStatus.UNDER_OFFER -> WarningAmber
      PropertyStatus.SOLD -> InfoBlue
      PropertyStatus.RENTED -> EmeraldMedium
    }

  fun clientTypeColor(type: ClientType): Color =
    when (type) {
      ClientType.BUYER -> EmeraldPrimary
      ClientType.SELLER -> ChampagneGold
      ClientType.TENANT -> InfoBlue
      ClientType.LANDLORD -> EmeraldMedium
      ClientType.INVESTOR -> WarningAmber
    }

  fun dealStageColor(stage: DealStage): Color =
    when (stage) {
      DealStage.LEAD -> InfoBlue
      DealStage.SITE_VISIT -> EmeraldMedium
      DealStage.NEGOTIATION -> WarningAmber
      DealStage.CONTRACT -> ChampagneGold
      DealStage.CLOSED_WON -> SuccessGreen
      DealStage.CLOSED_LOST -> DangerRed
    }
}
