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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ElectricTier
import com.example.model.HousingTier
import com.example.model.PadalaTier
import com.example.model.SavedLife
import com.example.model.WifiTier
import com.example.model.formatPesos
import com.example.ui.theme.JeepneyCrimson
import com.example.ui.theme.PesoMonoStyle
import com.example.ui.theme.PinoyAmber
import com.example.ui.theme.PinoyGreen
import com.example.ui.theme.PinoyRed
import com.example.ui.theme.TropicalTeal

@Composable
fun BillsBankTab(
    life: SavedLife,
    onSelectHousing: (HousingTier) -> Unit,
    onSelectElectric: (ElectricTier) -> Unit,
    onSelectWifi: (WifiTier) -> Unit,
    onSelectPadala: (PadalaTier) -> Unit,
    onPayUnpaidBills: () -> Unit,
    onBorrow56: (Long) -> Unit,
    onRepay56: () -> Unit
) {
    val bills = life.monthlyBills()
    val netMonthly = life.netMonthlyCashflow()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Monthly Bayarin Ledger Summary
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
                    } else {
                        Spacer(Modifier.height(10.dp))
                        LedgerLine("Buwanang Kita (Sahod + Store)", life.totalMonthlyIncome(), isIncome = true)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        LedgerLine("Bahay / Renta (${life.housing().label})", bills.rentPesos)
                        LedgerLine("Meralco (${life.electric().label})", bills.meralcoPesos)
                        LedgerLine("Maynilad / Tubig", bills.waterPesos)
                        LedgerLine("Internet (${life.wifi().label})", bills.wifiPesos)
                        LedgerLine("Pagkain, Bigas & Commute", bills.foodAndCommutePesos)
                        LedgerLine("Padala sa Pamilya", bills.padalaPesos)
                        if (bills.loan56MonthlyPesos > 0L) {
                            LedgerLine("5-6 Hulog Buwan-buwan", bills.loan56MonthlyPesos, highlightRed = true)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Kabuuang Gastos / Buwan", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = formatPesos(bills.totalPesos),
                                style = PesoMonoStyle.copy(fontSize = 15.sp),
                                color = JeepneyCrimson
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
                            enabled = life.age >= 18L,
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
                            enabled = life.age >= 18L,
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

        // Lifestyle Tier Selectors
        item {
            TierSelectorCard(
                title = "Tirahan / Renta",
                icon = Icons.Filled.Home,
                options = HousingTier.entries.map {
                    TierOptionUi(
                        key = it.name,
                        label = it.label,
                        price = if (it == HousingTier.OWN_HOUSE) "${formatPesos(it.monthlyRentPesos)}/mo (₱120k DP)" else "${formatPesos(it.monthlyRentPesos)}/mo",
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
                            Text(opt.label, style = MaterialTheme.typography.titleSmall)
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
