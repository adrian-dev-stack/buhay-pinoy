package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ElectricTier
import com.example.model.HousingTier
import com.example.model.PadalaTier
import com.example.model.PinoyDiet
import com.example.model.RealEstateType
import com.example.model.SavedLife
import com.example.model.ValidIdType
import com.example.model.VehicleTier
import com.example.model.WifiTier
import com.example.model.formatPesos
import com.example.ui.theme.FiestaRoyalBlue
import com.example.ui.theme.JeepneyCrimson
import com.example.ui.theme.PesoMonoStyle
import com.example.ui.theme.PinoyAmber
import com.example.ui.theme.PinoyGreen
import com.example.ui.theme.PinoyRed
import com.example.ui.theme.TropicalTeal

private data class IponDialogState(
    val title: String,
    val isDeposit: Boolean,
    val isMp2: Boolean,
    val maxAvailablePesos: Long
)

@Composable
fun BillsBankTab(
    life: SavedLife,
    onSelectHousing: (HousingTier) -> Unit,
    onSelectElectric: (ElectricTier) -> Unit,
    onSelectWifi: (WifiTier) -> Unit,
    onSelectPadala: (PadalaTier) -> Unit,
    onPayUnpaidBills: () -> Unit,
    onBorrow56: (Long) -> Unit,
    onRepay56: () -> Unit,
    onAcquireValidId: (ValidIdType) -> Unit,
    onSelectVehicle: (VehicleTier) -> Unit,
    onDepositMp2: (Long) -> Unit,
    onWithdrawMp2: (Long) -> Unit,
    onDepositDigitalBank: (Long) -> Unit,
    onWithdrawDigitalBank: (Long) -> Unit,
    onBuyProperty: (RealEstateType) -> Unit,
    onSellProperty: (String) -> Unit,
    onSelectDiet: (PinoyDiet) -> Unit = {},
    onTakeSalaryLoan: (Long) -> Unit = {},
    onRepaySalaryLoan: () -> Unit = {}
) {
    val bills = life.monthlyBills()
    val payroll = life.mandatoryPayrollDeductions()
    val extra = life.extraState()
    val netMonthly = life.netMonthlyCashflow()
    var iponDialog by remember { mutableStateOf<IponDialogState?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Philippine Financial Health Dashboard (Credit Score, Emergency Fund, CPI Inflation & COL)
        if (life.age >= 18L) {
            item {
                val creditColor = when {
                    extra.creditScore >= 720 -> PinoyGreen
                    extra.creditScore >= 620 -> FiestaRoyalBlue
                    extra.creditScore >= 520 -> PinoyAmber
                    else -> PinoyRed
                }
                val efMonths = life.emergencyFundMonths()
                val colPct = (life.regionalColMultiplier() * 100).toInt()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, creditColor.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Shield, contentDescription = "Credit Score", tint = creditColor)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("PH Financial Health (${extra.calendarYear})", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${life.socioEconomicClass().label} • CPI Inflation ${extra.inflationPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                color = creditColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${extra.creditScore} • ${life.creditScoreLabel()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = creditColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { ((extra.creditScore - 300).coerceIn(0, 550) / 550f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = creditColor,
                            trackColor = creditColor.copy(alpha = 0.16f),
                            strokeCap = StrokeCap.Round
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Emergency Fund", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = String.format(java.util.Locale.US, "%.1f mos", efMonths),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (efMonths >= 6.0) PinoyGreen else if (efMonths >= 2.0) PinoyAmber else PinoyRed
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Cost of Living", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "${life.hometown.take(12)} ($colPct%)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (colPct > 100) PinoyAmber else TropicalTeal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        // Monthly Bayarin & Mandatory Payroll Deductions Ledger
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Buwanang Bayarin", style = MaterialTheme.typography.titleLarge)
                        Surface(
                            color = if (netMonthly >= 0L) PinoyGreen.copy(alpha = 0.14f) else PinoyRed.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Net ${formatPesos(netMonthly, showPlus = true)}/mo",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (netMonthly >= 0L) PinoyGreen else PinoyRed,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (life.age < 18L) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Sagot pa ng mga magulang mo ang Meralco, tubig, at renta habang bata ka! Pagtungtong ng edad 18, ikaw na ang magbabayad.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (extra.isInJail) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Nakakulong ka (${extra.jailYearsLeft} yrs left) — naka-pause ang sahod at household bills, pero tuloy pa rin ang 5-6 utang kung meron.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PinoyRed
                        )
                    } else {
                        Spacer(Modifier.height(10.dp))
                        LedgerLine("Buwanang Kita (Sahod + Negosyo)", life.totalMonthlyIncome(), isIncome = true)
                        if (life.sssPensionMonthly() > 0L) {
                            LedgerLine("  • Kasama SSS Pension (60+)", life.sssPensionMonthly(), isIncome = true)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        if (payroll.totalPesos > 0L) {
                            Text(
                                text = "Mandatory Payroll Deductions (PH Employee)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = FiestaRoyalBlue,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            LedgerLine("SSS Contribution", payroll.sssPesos)
                            LedgerLine("PhilHealth Contribution", payroll.philHealthPesos)
                            LedgerLine("Pag-IBIG Fund (HDMF)", payroll.pagIbigPesos)
                            LedgerLine(
                                label = if (payroll.withholdingTaxPesos == 0L) "BIR Withholding Tax (TRAIN Exempt)" else "BIR Withholding Tax (TRAIN)",
                                amount = payroll.withholdingTaxPesos
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        }

                        val rentLabel = if (life.housing() == HousingTier.PARENTS_HOUSE && bills.rentPesos > 0L) {
                            "Ambag sa Bahay (Sa Magulang)"
                        } else {
                            "Bahay / Renta (${life.housing().label})"
                        }
                        LedgerLine(rentLabel, bills.rentPesos)
                        LedgerLine("Meralco (${life.electric().label})", bills.meralcoPesos)
                        LedgerLine("Maynilad / Tubig${if (life.age >= 60L) " (-20% Senior)" else ""}", bills.waterPesos)
                        LedgerLine("Internet (${life.wifi().label})", bills.wifiPesos)
                        LedgerLine("Pagkain & Commute (${extra.diet.label.take(12)})${if (life.age >= 60L) " -20%" else ""}", bills.foodAndCommutePesos)
                        if (bills.personalEssentialsPesos > 0L) {
                            LedgerLine("Personal Essentials (Toiletries/Laundry/Misc)", bills.personalEssentialsPesos)
                        }
                        if (bills.vehicleMonthlyPesos > 0L) {
                            LedgerLine("Gas & Maintenance (${extra.vehicle.label})", bills.vehicleMonthlyPesos)
                        }
                        LedgerLine("Padala sa Pamilya", bills.padalaPesos)
                        if (bills.bankLoanMonthlyPesos > 0L) {
                            LedgerLine("SSS / Bank Salary Loan (10% APR)", bills.bankLoanMonthlyPesos)
                        }
                        if (bills.loan56MonthlyPesos > 0L) {
                            LedgerLine("5-6 Hulog Buwan-buwan (20%)", bills.loan56MonthlyPesos, highlightRed = true)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Kabuuang Kaltas & Gastos / Mo", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = formatPesos(bills.totalPesos),
                                style = PesoMonoStyle.copy(fontSize = 15.sp),
                                color = JeepneyCrimson
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        if (life.estimated13thMonthPay() > 0L) {
                            LedgerLine(
                                label = "Net 13th Month (after Pasko/Aguinaldo)",
                                amount = life.net13thMonthAfterHolidays(),
                                isIncome = true
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Projected Ipon sa +1 TAON", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            val projYear = life.projectedAnnualNetSavings()
                            Text(
                                text = formatPesos(projYear, showPlus = true),
                                style = PesoMonoStyle.copy(fontSize = 14.sp),
                                color = if (projYear >= 0L) PinoyGreen else PinoyRed
                            )
                        }
                    }
                }
            }
        }

        // Overdue Bills / Meralco Disconnection Card
        if (life.unpaidBillsPesos > 0L || life.powerCutActive) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PinoyRed.copy(alpha = 0.10f)),
                    border = BorderStroke(1.5.dp, PinoyRed)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Warning, contentDescription = "Unpaid bills", tint = PinoyRed)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (life.powerCutActive) "NAPUTULAN NG MERALCO!" else "May Overdue Bills Ka!",
                                style = MaterialTheme.typography.titleMedium,
                                color = PinoyRed
                            )
                        }
                        Text(
                            text = "Kabuuang overdue: ${formatPesos(life.unpaidBillsPesos)}. Bayaran agad para maibalik ang kuryente at hindi bumagsak ang Saya.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = onPayUnpaidBills,
                            colors = ButtonDefaults.buttonColors(containerColor = PinoyRed),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pay_unpaid_bills_button")
                        ) {
                            Text("Bayaran ang Overdue Bills")
                        }
                    }
                }
            }
        }

        // Valid IDs & Gov't Benefits Card (Adulting PH Edition!)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, FiestaRoyalBlue.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Badge, contentDescription = "Valid IDs", tint = FiestaRoyalBlue)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Philippine Valid IDs & Gov't Benefits", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${extra.ownedIds.size}/${ValidIdType.entries.size} IDs unlocked • Kailangan ng ID para sa OFW, Motor/Kotse & Discounts!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    ValidIdType.entries.forEach { idType ->
                        val owned = idType in extra.ownedIds
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (owned) PinoyGreen.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (owned) BorderStroke(1.dp, PinoyGreen.copy(alpha = 0.4f)) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(idType.label, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = idType.benefitSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                if (owned) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Owned",
                                        tint = PinoyGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Button(
                                        onClick = { onAcquireValidId(idType) },
                                        enabled = !extra.isInJail,
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("acquire_id_${idType.name.lowercase()}")
                                    ) {
                                        val btnText = when {
                                            idType == ValidIdType.LTO_LICENSE -> "Exam ₱2.5k"
                                            idType.costPesos == 0L -> "Kumuha"
                                            else -> formatPesos(idType.costPesos)
                                        }
                                        Text(btnText, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pag-IBIG MP2 & High-Yield Digital Bank Card (with Custom Amount Deposit & Withdraw!)
        item {
            val quickAmount = if (life.cashPesos >= 100_000L) 100_000L else 10_000L
            val quickLabel = if (quickAmount == 100_000L) "+₱100k" else "+₱10k"
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, TropicalTeal.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountBalance, contentDescription = "Investments", tint = TropicalTeal)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Ipon & Investments (MP2 / Digital Bank)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Pwede mag-Custom Amount deposit o withdraw — kita tuwing +1 Taon!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Pag-IBIG MP2
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Pag-IBIG MP2 (7% tax-free/yr)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    formatPesos(extra.mp2BalancePesos),
                                    style = PesoMonoStyle.copy(fontSize = 14.sp),
                                    color = PinoyGreen
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onDepositMp2(quickAmount) },
                                    enabled = !extra.isInJail && life.cashPesos >= quickAmount,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text(quickLabel, style = MaterialTheme.typography.labelSmall) }
                                Button(
                                    onClick = {
                                        iponDialog = IponDialogState(
                                            title = "Mag-Deposit sa Pag-IBIG MP2",
                                            isDeposit = true,
                                            isMp2 = true,
                                            maxAvailablePesos = life.cashPesos.coerceAtLeast(0L)
                                        )
                                    },
                                    enabled = !extra.isInJail && life.cashPesos >= 500L,
                                    colors = ButtonDefaults.buttonColors(containerColor = PinoyGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .testTag("mp2_custom_deposit_button")
                                ) { Text("Custom +", style = MaterialTheme.typography.labelSmall) }
                                OutlinedButton(
                                    onClick = {
                                        iponDialog = IponDialogState(
                                            title = "Mag-Withdraw sa Pag-IBIG MP2",
                                            isDeposit = false,
                                            isMp2 = true,
                                            maxAvailablePesos = extra.mp2BalancePesos
                                        )
                                    },
                                    enabled = extra.mp2BalancePesos > 0L,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Withdraw", style = MaterialTheme.typography.labelSmall, color = TropicalTeal) }
                            }
                        }
                    }

                    // Digital Bank
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Digital Bank Savings (4.5%/yr)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    formatPesos(extra.digitalBankPesos),
                                    style = PesoMonoStyle.copy(fontSize = 14.sp),
                                    color = FiestaRoyalBlue
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onDepositDigitalBank(quickAmount) },
                                    enabled = !extra.isInJail && life.cashPesos >= quickAmount,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text(quickLabel, style = MaterialTheme.typography.labelSmall) }
                                Button(
                                    onClick = {
                                        iponDialog = IponDialogState(
                                            title = "Mag-Deposit sa Digital Bank",
                                            isDeposit = true,
                                            isMp2 = false,
                                            maxAvailablePesos = life.cashPesos.coerceAtLeast(0L)
                                        )
                                    },
                                    enabled = !extra.isInJail && life.cashPesos >= 500L,
                                    colors = ButtonDefaults.buttonColors(containerColor = FiestaRoyalBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .testTag("digibank_custom_deposit_button")
                                ) { Text("Custom +", style = MaterialTheme.typography.labelSmall) }
                                OutlinedButton(
                                    onClick = {
                                        iponDialog = IponDialogState(
                                            title = "Mag-Withdraw sa Digital Bank",
                                            isDeposit = false,
                                            isMp2 = false,
                                            maxAvailablePesos = extra.digitalBankPesos
                                        )
                                    },
                                    enabled = extra.digitalBankPesos > 0L,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Withdraw", style = MaterialTheme.typography.labelSmall, color = FiestaRoyalBlue) }
                            }
                        }
                    }
                }
            }
        }

        // Real Estate & Paupahan Landlord Empire Card
        item {
            val totalRent = life.paupahanMonthlyIncome()
            val portfolioVal = life.realEstatePortfolioValue()
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, PinoyGreen.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Apartment, contentDescription = "Paupahan", tint = PinoyGreen)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Real Estate & Paupahan (${extra.properties.size})", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (totalRent > 0L) {
                                        "Kita sa Renta: +${formatPesos(totalRent)}/mo • Value: ${formatPesos(portfolioVal)}"
                                    } else {
                                        "Bumili ng paupahan — passive rent + tumataas ang presyo taon-taon!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (extra.properties.isNotEmpty()) {
                        Text("Mga Pag-aari Mong Property (Pwede i-Flip!)", style = MaterialTheme.typography.labelLarge, color = PinoyGreen)
                        extra.properties.forEach { prop ->
                            val curVal = prop.currentValuePesos()
                            val gain = curVal - prop.type.purchasePricePesos
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PinoyGreen.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, PinoyGreen.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prop.type.label, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${prop.yearsHeld} yrs • +${formatPesos(prop.type.monthlyRentPesos)}/mo • Value: ${formatPesos(curVal)}" +
                                                if (gain > 0L) " (+${formatPesos(gain)})" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { onSellProperty(prop.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("Ibenta", style = MaterialTheme.typography.labelSmall, color = PinoyGreen)
                                    }
                                }
                            }
                        }
                    }

                    Text("Bumili ng Bagong Paupahan / Lupa", style = MaterialTheme.typography.labelLarge)
                    RealEstateType.entries.forEach { propType ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(propType.label, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${propType.description} (+${formatPesos(propType.monthlyRentPesos)}/mo)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { onBuyProperty(propType) },
                                    enabled = !extra.isInJail && life.age >= 18L && life.cashPesos >= propType.purchasePricePesos && extra.properties.size < 12,
                                    colors = ButtonDefaults.buttonColors(containerColor = PinoyGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("buy_prop_${propType.name.lowercase()}")
                                ) {
                                    Text(formatPesos(propType.purchasePricePesos), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5-6 Loan Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, PinoyAmber.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Payments, contentDescription = "5-6 Loan", tint = PinoyAmber)
                            Spacer(Modifier.width(8.dp))
                            Text("5-6 Emergency Loan", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = formatPesos(life.debt56Pesos),
                            style = PesoMonoStyle.copy(fontSize = 15.sp),
                            color = if (life.debt56Pesos > 0L) PinoyRed else PinoyGreen
                        )
                    }
                    Text(
                        text = "Mabilisang cash kapag gipit sa bills — pero may 20% tubo agad at taunang interes kapag hindi nabayaran!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { onBorrow56(10_000L) },
                            enabled = life.age >= 18L && !extra.isInJail,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("borrow_56_10k_button")
                        ) {
                            Text("Hiram ₱10k")
                        }
                        OutlinedButton(
                            onClick = { onBorrow56(25_000L) },
                            enabled = life.age >= 18L && !extra.isInJail,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("borrow_56_25k_button")
                        ) {
                            Text("Hiram ₱25k")
                        }
                        Button(
                            onClick = onRepay56,
                            enabled = life.debt56Pesos > 0L && life.cashPesos > 0L,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TropicalTeal),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("repay_56_button")
                        ) {
                            Text("Bayaran")
                        }
                    }
                }
            }
        }

        // Commute & Vehicle Ladder
        item {
            TierSelectorCard(
                title = "Sasakyan & Commute (Kailangan LTO License)",
                icon = Icons.Filled.DirectionsCar,
                options = VehicleTier.entries.map { tier ->
                    val priceLabel = if (tier == VehicleTier.COMMUTE) {
                        "Libre"
                    } else {
                        "${formatPesos(tier.purchasePricePesos)} • ${formatPesos(tier.monthlyCostPesos)}/mo"
                    }
                    TierOptionUi(
                        key = "veh_${tier.name}",
                        label = tier.label,
                        price = priceLabel,
                        subtitle = tier.description,
                        selected = extra.vehicle == tier,
                        onClick = { onSelectVehicle(tier) }
                    )
                }
            )
        }

        // Lifestyle Tier Selectors
        item {
            val hasPagIbig = ValidIdType.PAGIBIG in extra.ownedIds
            TierSelectorCard(
                title = "Tirahan / Renta",
                icon = Icons.Filled.Home,
                options = HousingTier.entries.map {
                    val priceStr = if (it == HousingTier.OWN_HOUSE && life.housing() != HousingTier.OWN_HOUSE) {
                        val dp = if (hasPagIbig) "₱90k DP" else "₱120k DP"
                        "$dp • ${formatPesos(it.monthlyRentPesos)}/mo"
                    } else {
                        "${formatPesos(it.monthlyRentPesos)}/mo"
                    }
                    TierOptionUi(
                        key = it.name,
                        label = it.label,
                        price = priceStr,
                        subtitle = it.description,
                        selected = life.housing() == it,
                        onClick = { onSelectHousing(it) }
                    )
                }
            )
        }

        item {
            TierSelectorCard(
                title = "Meralco / Kuryente",
                icon = Icons.Filled.Bolt,
                options = ElectricTier.entries.map {
                    TierOptionUi(
                        key = it.name,
                        label = it.label,
                        price = "${formatPesos(it.monthlyPesos)}/mo",
                        subtitle = it.description,
                        selected = life.electric() == it,
                        onClick = { onSelectElectric(it) }
                    )
                }
            )
        }

        item {
            TierSelectorCard(
                title = "Wi-Fi & Data Plan",
                icon = Icons.Filled.Wifi,
                options = WifiTier.entries.map {
                    TierOptionUi(
                        key = it.name,
                        label = it.label,
                        price = "${formatPesos(it.monthlyPesos)}/mo",
                        subtitle = it.description,
                        selected = life.wifi() == it,
                        onClick = { onSelectWifi(it) }
                    )
                }
            )
        }

        item {
            TierSelectorCard(
                title = "Pagkain & Diet Plan (Apektado ang Health!)",
                icon = Icons.Filled.Restaurant,
                options = PinoyDiet.entries.map {
                    TierOptionUi(
                        key = it.name,
                        label = it.label,
                        price = "${formatPesos(it.monthlyPesos)}/mo",
                        subtitle = it.description,
                        selected = extra.diet == it,
                        onClick = { onSelectDiet(it) }
                    )
                }
            )
        }

        // Legitimate SSS / Pag-IBIG / Bank Salary Loan (10% APR vs 5-6's 20%)
        if (life.age >= 18L) {
            item {
                val hasGovId = ValidIdType.SSS in extra.ownedIds || ValidIdType.PAGIBIG in extra.ownedIds
                val eligible = hasGovId && extra.creditScore >= 620 && !extra.isInJail
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, FiestaRoyalBlue.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AccountBalance, contentDescription = "Salary Loan", tint = FiestaRoyalBlue)
                                Spacer(Modifier.width(8.dp))
                                Text("SSS / Bank Salary Loan (10% APR)", style = MaterialTheme.typography.titleMedium)
                            }
                            if (extra.bankLoanPesos > 0L) {
                                Text(
                                    text = formatPesos(extra.bankLoanPesos),
                                    style = PesoMonoStyle.copy(fontSize = 14.sp),
                                    color = PinoyAmber
                                )
                            }
                        }
                        Text(
                            text = if (eligible) {
                                "Mas mababang interes (10%) kaysa 5-6 (20%)! Pinalalakas din ang Credit Score kapag nabayaran nang buo."
                            } else {
                                "Kailangan ng SSS o Pag-IBIG ID at Credit Score 620+ (kasalukuyan: ${extra.creditScore})."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onTakeSalaryLoan(30_000L) },
                                enabled = eligible,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Loan ₱30k")
                            }
                            OutlinedButton(
                                onClick = { onTakeSalaryLoan(100_000L) },
                                enabled = eligible,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Loan ₱100k")
                            }
                            if (extra.bankLoanPesos > 0L) {
                                Button(
                                    onClick = onRepaySalaryLoan,
                                    enabled = life.cashPesos > 0L,
                                    colors = ButtonDefaults.buttonColors(containerColor = PinoyGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Bayaran")
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            TierSelectorCard(
                title = "Buwanang Padala sa Pamilya",
                icon = Icons.Filled.Payments,
                options = PadalaTier.entries.map {
                    TierOptionUi(
                        key = it.name,
                        label = it.label,
                        price = "${formatPesos(it.monthlyPesos)}/mo",
                        subtitle = it.description,
                        selected = life.padala() == it,
                        onClick = { onSelectPadala(it) }
                    )
                }
            )
        }
    }

    iponDialog?.let { dlg ->
        CustomIponAmountDialog(
            state = dlg,
            onConfirm = { amount ->
                iponDialog = null
                when {
                    dlg.isDeposit && dlg.isMp2 -> onDepositMp2(amount)
                    !dlg.isDeposit && dlg.isMp2 -> onWithdrawMp2(amount)
                    dlg.isDeposit && !dlg.isMp2 -> onDepositDigitalBank(amount)
                    else -> onWithdrawDigitalBank(amount)
                }
            },
            onDismiss = { iponDialog = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomIponAmountDialog(
    state: IponDialogState,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var inputText by remember(state) {
        val defaultAmt = (state.maxAvailablePesos / 4L).coerceAtLeast(if (state.isDeposit) 500L else 1L)
            .coerceAtMost(state.maxAvailablePesos)
        mutableStateOf(defaultAmt.toString())
    }
    val parsedAmount = inputText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val minAllowed = if (state.isDeposit) 500L else 1L
    val isValid = parsedAmount in minAllowed..state.maxAvailablePesos

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(state.title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (state.isDeposit) {
                        "Available Cash: ${formatPesos(state.maxAvailablePesos)}"
                    } else {
                        "Current Balance: ${formatPesos(state.maxAvailablePesos)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(10)
                        inputText = digits
                    },
                    label = { Text("Halaga sa Pesos (₱)") },
                    prefix = { Text("₱") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_ipon_amount_input")
                )

                Text("Quick Select:", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val shortcuts = buildList {
                        add("25%" to (state.maxAvailablePesos / 4L))
                        add("50%" to (state.maxAvailablePesos / 2L))
                        add("75%" to ((state.maxAvailablePesos * 3L) / 4L))
                        add("Lahat (100%)" to state.maxAvailablePesos)
                        if (state.maxAvailablePesos >= 100_000L) add("₱100k" to 100_000L)
                        if (state.maxAvailablePesos >= 1_000_000L) add("₱1M" to 1_000_000L)
                        if (state.maxAvailablePesos >= 5_000_000L) add("₱5M" to 5_000_000L)
                    }.filter { it.second >= minAllowed }

                    shortcuts.forEach { (label, amt) ->
                        FilterChip(
                            selected = parsedAmount == amt,
                            onClick = { inputText = amt.toString() },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(parsedAmount) },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isMp2) PinoyGreen else FiestaRoyalBlue
                ),
                modifier = Modifier.testTag("confirm_custom_ipon_button")
            ) {
                Text(if (state.isDeposit) "Deposit ${formatPesos(parsedAmount)}" else "Withdraw ${formatPesos(parsedAmount)}")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun LedgerLine(
    label: String,
    amount: Long,
    isIncome: Boolean = false,
    highlightRed: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = if (isIncome) formatPesos(amount, showPlus = true) else formatPesos(amount),
            style = PesoMonoStyle.copy(fontSize = 13.sp),
            color = when {
                isIncome -> PinoyGreen
                highlightRed -> PinoyRed
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

private data class TierOptionUi(
    val key: String,
    val label: String,
    val price: String,
    val subtitle: String,
    val selected: Boolean,
    val onClick: () -> Unit
)

@Composable
private fun TierSelectorCard(
    title: String,
    icon: ImageVector,
    options: List<TierOptionUi>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            options.forEach { opt ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (opt.selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = if (opt.selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { opt.onClick() }
                        .testTag("bill_tier_${opt.key}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(opt.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                opt.price,
                                style = PesoMonoStyle.copy(fontSize = 12.sp),
                                color = if (opt.selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            opt.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
