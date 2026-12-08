package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold

enum class OwnershipAuditTool(
    val title: String,
    val subtitle: String,
    val stageTag: String,
) {
    OWNERSHIP_VAULT_SUMMARY("Vault Readiness & Annual TCO", "Combined compliance score & annual Bengaluru running cost rollup", "Overview"),
    COMMUTE_TCO("Bengaluru Commute & 5-Yr Fuel TCO", "Compare Petrol, CNG, Hybrid & BESCOM EV running costs", "Buying"),
    FUEL_VS_EV_TCO("5-Year Fuel vs. EV TCO Simulator", "BLR energy cost/km, depreciation & EV break-even mileage", "Buying"),
    AUTO_LOAN("Auto Loan APR & FOIR Auditor", "Compare direct bank pre-approval vs. dealer finance", "Buying"),
    AUTO_LOAN_APR_AUDITOR("Auto Loan APR & KFS Auditor", "Reducing EMI, total interest, upfront fees & prepayment check", "Buying"),
    AUTO_LOAN_KFS_AUDIT("Auto Loan APR & KFS Auditor", "Verify effective APR, monthly EMI, KFS fees & foreclosure terms", "Buying"),
    AUTO_LOAN_KFS_APR_AUDIT("Auto Loan KFS & APR Auditor", "Reducing-balance EMI, KFS all-in APR & RBI foreclosure rules", "Buying & Finance"),
    AUTO_LOAN_FORECLOSURE_AUDIT("Auto Loan APR & Foreclosure Audit", "Flat-vs-reducing APR trap check, RBI KFS & prepayment math", "Buying"),
    DELIVERY_PDI("Showroom PDI & VIN Handover Guard", "Verify 17-char VIN, odometer ≤60 km, tire DOT & Form 22 before RTO filing", "Buying"),
    PRE_DELIVERY_INSPECTION("Pre-Delivery Inspection (PDI)", "VIN build check, paint/odometer audit & RTO sign-off gate", "Buying"),
    PDI_CHECKLIST("Stockyard PDI & Pre-RTO Audit", "Systematic 10-point paint, panel, glass & cold-start check", "Buying"),
    PRE_DELIVERY_INVOICE_AUDIT("Pre-Delivery Quotation Audit", "Audit ex-showroom, KA tax, 1% TCS (>₹10L) & optional add-ons", "Buying"),
    NEW_VEHICLE_PDI_INVOICE("New Vehicle PDI & Invoice Audit", "Pre-registration VIN/odometer audit, 1% TCS & dealer fee trim", "Buying & Finance"),
    NEW_VEHICLE_PDI_INVOICE_TCS("New Vehicle PDI & Invoice Audit", "Pre-Form 20 yard PDI, dealer fee strip & 1% TCS (>₹10L) credit audit", "Buying & Finance"),
    PRE_DELIVERY_INSPECTION_PDI("Pre-Delivery Inspection (PDI)", "VIN/chassis stamping, odometer check & delivery sign-off log", "Buying"),
    PRE_DELIVERY_INSPECTION_GUARD("PDI & Dealer Invoice Guard", "Pre-registration VIN/tyre check & on-road quote audit", "Buying"),
    VEHICLE_TRADE_IN_AUDIT("Trade-In & Exchange Auditor", "Net exchange credit, deductions & Form 29/30 handover safety", "Buying"),
    INVOICE_AUDITOR("Showroom Invoice & Add-On Auditor", "Trim inflated dealer insurance, accessory bundles & verify net on-road cost", "Buying"),
    INVOICE_ACCESSORY_AUDIT("Quotation & Accessory Auditor", "Spot padded handling fees, add-on markups & target on-road cost", "Buying"),
    QUOTATION_MARKUP_AUDITOR("Showroom Quotation & Markup Audit", "Strip handling charges, accessory packs & insurance markups", "Buying"),
    USED_VEHICLE_HISTORY_AUDIT("Used Vehicle History & Odo Fraud Audit", "Detect odometer rollbacks, flood rust, NCB claims & Vahan blacklists", "Buying"),
    USED_VEHICLE_INSPECTION("Used Vehicle Inspection & Valuation", "Fair-value benchmark, Vahan/chassis check & reconditioning reserve", "Buying & Finance"),
    USED_VEHICLE_VALUATION_VAHAN("Used Valuation & Vahan Audit", "Fair market band, owner serial impact & Vahan blacklist pre-check", "Buying & Finance"),
    CORP_LEASE("Corporate Car Lease (2026 Rule 15)", "Calculate FBP salary tax savings & CBIC 266 GST", "Tax & Biz"),
    BIZ_TAX("Business / MSME Sec. 32 & GST ITC", "15%/40% depreciation & commercial ITC shield", "Tax & Biz"),
    RTO_DOCS("Bengaluru RTO Document Readiness Kit", "KA-01–KA-53 vs. BH-Series Form 60 & Form 34 checklist", "RTO & Vahan"),
    VIP_NUMBER("KA Fancy / VIP Number Auction Planner", "Reserve fees, EMD deposits & 90-day allotment clock", "RTO & Vahan"),
    BH_VS_KA_TAX("KA Lifetime vs. BH-Series Tax Audit", "Compare 2026 Karnataka 15-yr lump-sum tax vs. BH 2-yr blocks", "RTO & Vahan"),
    KA_VS_BH_TAX("Karnataka vs. BH-Series Road Tax Audit", "2026 KA lifetime slabs vs. MoRTH Rule 51B 1.25× factor", "RTO & Vahan"),
    KA_VS_BH_TAX_AUDITOR("KA Lifetime Tax vs. BH-Series Audit", "Upfront cash-flow delta, Form 60 eligibility & resale rules", "RTO & Vahan"),
    KA_VS_BH_ROAD_TAX("KA Road Tax vs. BH-Series", "Upfront KA tax vs. 2-yr BH installments & Form 60 eligibility", "Buying & Finance"),
    KA_VS_BH_ROAD_TAX_GUARD("KA vs. BH Road Tax Guard", "15-yr KA lifetime tax vs. 2-yr BH installment & Form 60 eligibility", "Buying & Finance"),
    KA_VS_BH_ROAD_TAX_AUDIT("KA vs. BH Road Tax Auditor", "Karnataka 15-yr lifetime tax vs. Bharat (BH) 2-yr slabs & Form 60 check", "Buying & Finance"),
    INTERSTATE_NOC("Interstate NOC & KA Re-Reg Audit", "Form 28 NOC checklist, age-depreciated KA tax & prior-state refund", "RTO & Vahan"),
    INTER_STATE_NOC_TAX_REFUND("Inter-State NOC (Form 28) & Tax Refund", "State relocation NOC, 12-mo grace clock & pro-rata KA tax refund", "RTO & Vahan"),
    INTERSTATE_NOC_RE_REG("Form 28 NOC & KA Re-Registration", "12-mo MV Act Sec 47 rule, Form 28 NOC & KA pro-rata tax math", "RTO & Vahan"),
    INTERSTATE_RELOCATION_F28("Interstate Relocation (Form 28)", "MV Act Sec 47/48 12-month rule, Form 28 NOC & tax check", "RTO & Vahan"),
    INTERSTATE_RELOCATION_NOC("Interstate & Form 28 NOC", "Form 28 NOC, KA road tax / refund & interstate readiness", "RTO & Vahan"),
    INTERSTATE_NOC_FORM_28("Interstate NOC (Form 28) & Re-Reg", "MV Act Sec 47 12-month rule, Form 28 NOC & KA tax/refund audit", "RTO & Vahan"),
    RC_TRANSFER("KA RC Transfer & Form 29/30 Tracker", "30-day intrastate transfer & cross-RTO clearance", "RTO & Vahan"),
    OWNERSHIP_TRANSFER("RC Ownership Transfer (Form 29 & 30)", "14/30-day MV Act clocks, Rule 81 fees & 14-day insurance endorsement", "RTO & Vahan"),
    OWNERSHIP_TRANSFER_F29_30("Ownership Transfer (Form 29/30)", "14/45-day MV Act Sec 50 clock, Rule 81 fees & seller liability shield", "RTO & Vahan"),
    OWNERSHIP_TRANSFER_FORM2930("Ownership Transfer (Form 29/30)", "MV Act Sec 50 deadlines, Sec 157 insurance transfer & Rule 81 fee", "RTO & Vahan"),
    OWNERSHIP_TRANSFER_FORM_29_30("Ownership Transfer (Form 29/30)", "MV Act Sec 50 Form 29/30 filing, open-delivery shield & NCB retention", "RTO & Vahan"),
    RC_RENEWAL_ELV("15-Yr RC Renewal & 180-Day ELV Clock", "Form 25 fees, KA Green Tax, late penalties & Vahan ELV lock guard", "RTO & Vahan"),
    RC_RENEWAL_15YR("15-Yr / 20-Yr RC Renewal (Form 25)", "Form 25 fees, ATS fitness test & Karnataka Green Tax", "RTO & Vahan"),
    RC_RENEWAL_FORM25("RC Renewal (Form 25) & Inspection", "60-day Rule 52 window, 5-yr extension & RTO inspection readiness", "RTO & Vahan"),
    RC_RENEWAL_FORM_25("15-Year RC Renewal (Form 25)", "CMVR Rule 52/81 renewal fees, KA 5-yr Green Tax & RTO fitness check", "RTO & Vahan"),
    RC_RENEWAL_F25("RC Renewal & Validity (Form 25)", "CMVR Rule 52 renewal window, Rule 81 fee & RTO inspection check", "RTO & Vahan"),
    RC_RENEWAL_GREEN_TAX("RC Renewal (Form 25) & Green Tax", "15-year CMVR Rule 52 renewal, KA Green Tax & late-fee audit", "RTO & Vahan"),
    DUPLICATE_RC("Duplicate Smart Card RC (Form 26)", "Lost/damaged RC checklist, Rule 81 fees & Parivahan Vahan filing", "RTO & Vahan"),
    DUPLICATE_RC_AND_HSRP("Duplicate RC (Form 26) & HSRP Guard", "Lost/damaged Smart Card RC, FIR/NOC rules & HSRP replacement", "RTO & Vahan"),
    DUPLICATE_RC_AND_HSRP_GUARD("Duplicate RC (Form 26) & HSRP Guard", "Lost/damaged Smart Card RC, FIR/NOC rules & HSRP replacement", "RTO & Vahan"),
    DUPLICATE_RC_FORM_26("Duplicate RC (Form 26)", "CMVR Rule 53 lost/mutilated RC, FIR check & Rule 81 fee", "RTO & Vahan"),
    DUPLICATE_RC_FORM_26_GUARD("Duplicate RC (Form 26) Guard", "CMVR Rule 53 duplicate RC, police NCR gate & financier NOC check", "RTO & Vahan"),
    LOST_RC_RECOVERY("Lost / Mutilated RC Recovery", "CMVR Rule 53 duplicate RC steps, police report & fee check", "RTO & Vahan"),
    LOST_MUTILATED_RC_F26("Lost / Mutilated RC (Form 26)", "Duplicate RC checklist, police/NCRB step & Rule 81 fee", "RTO & Vahan"),
    HSRP_COMPLIANCE("Karnataka HSRP & Fuel Sticker Audit", "Laser-etched plate check, BS-VI 3rd sticker color & official SIAM link", "RTO & Vahan"),
    HSRP_COMPLIANCE_GUARD("HSRP & 3rd Sticker Compliance Guard", "CMVR Rule 50 snap-locks, fuel sticker colors & BookMyHSRP link", "Running & Tolls"),
    HSRP_STICKER_COMPLIANCE("HSRP & Fuel Sticker Guard", "HSRP plates, color-coded windshield sticker & fitment check", "RTO & Vahan"),
    HSRP_COLOR_STICKER_GUARD("HSRP & Color Sticker Guard", "CMVR Rule 50 plates, fuel sticker color & Vahan sync", "Running & Tolls"),
    HSRP_FUEL_STICKER_GUARD("HSRP & Fuel Sticker Guard", "CMVR Rule 50 HSRP, windshield fuel color code & Vahan sync", "RTO & Vahan"),
    RC_ADDRESS_CHANGE("RC Address Change (Form 33 Guide)", "30-day Bengaluru relocation filing, financier consent & Parivahan link", "RTO & Vahan"),
    ADDRESS_CHANGE_FORM33("RC Address Change (Form 33)", "30-day MV Act Sec 49 window, Rule 81 fees & Aadhaar OTP filing", "RTO & Vahan"),
    RC_ADDRESS_CHANGE_F33("RC Address Change (Form 33)", "30-day MV Act Sec 49 window, Rule 81 fees & insurance sync", "RTO & Vahan"),
    ADDRESS_CHANGE_FORM_33("Address Change on RC (Form 33)", "MV Act Sec 49 30-day window, KA RTO jurisdiction & Rule 81 fee", "RTO & Vahan"),
    DL_AND_IDP_PLANNER("KA Driving Licence & IDP Permit Planner", "Sarathi contactless DL renewal, Form 1A medical rule & IDP Form 4A fees", "RTO & Vahan"),
    DRIVING_LICENCE_SARATHI_GUARD("Driving Licence & IDP Guard", "MV Act Sec 15 renewal window, Form 1A medical & Rule 32 Sarathi fee", "RTO & Vahan"),
    INHERITANCE_TRANSFER("Inheritance RC Transfer (Form 31)", "3-month legal heir filing, Vamshavruksha family tree & co-heir NOCs", "RTO & Vahan"),
    INHERITANCE_TRANSFER_F31("Inheritance Transfer (Form 31)", "30-day/3-mo succession rules, Family Tree & co-heir NOC checklist", "RTO & Vahan"),
    INHERITANCE_FORM31_GUARD("Inheritance Transfer (Form 31)", "CMVR Rule 56 3-month succession window, Rule 81 fee & heir docs", "RTO & Vahan"),
    SUCCESSION_TRANSFER_FORM_31("Succession Transfer (Form 31)", "MV Act Sec 50(2) 30-day intimation, 3-month Form 31 window & heir proofs", "RTO & Vahan"),
    COMMERCIAL_FLEET_COMPLIANCE("Commercial FC, Permit & ELV Guard", "10-yr fitness fee slabs, permit/challan check & 180-day ELV clock", "RTO & Vahan"),
    VEHICLE_CATEGORY_CONVERSION("White ↔ Yellow Board Guard", "Permit surrender, KA road tax recalculation & HSRP/insurance sync", "RTO & Vahan"),
    CATEGORY_CONVERSION_GUARD("White ↔ Yellow Board Guard", "MV Act Sec 66 permit, Form 38 fitness, KA tax & insurance class sync", "RTO & Vahan"),
    CATEGORY_CONVERSION_BOARD_GUARD("White ↔ Yellow Board Guard", "MV Act Sec 41/66 class conversion, Fitness/Permit, HSRP & insurance sync", "RTO & Vahan"),
    BTP_ECHALLAN_AUDITOR("BTP E-Challan & Virtual Court Guard", "AI camera fine audit, 60-day court cutoff & false-capture dispute", "RTO & Vahan"),
    BTP_ECHALLAN_GUARD("BTP E-Challan & Virtual Court Guard", "Check Vahan transfer holds, evidence photos & Virtual Court steps", "RTO & Vahan"),
    BTP_CHALLAN_GUARD("BTP E-Challan & Lok Adalat Guard", "Check Vahan hold risks, Lok Adalat options & eChallan portal", "Running & Tolls"),
    BTP_CHALLAN_LOK_ADALAT("BTP Challan & Lok Adalat", "Pending fine tally, Lok Adalat settlement & Vahan clearance", "Running & Tolls"),
    BTP_ECHALLAN_LOK_ADALAT_GUARD("BTP E-Challan & Lok Adalat", "2026 KA 50% concession, KSLSA Lok Adalat & Vahan clearance", "Running & Tolls"),
    PUC_COMPLIANCE_AUDIT("2026 PUC Validity & Vahan Sync Audit", "Nov 2026 BS-VI 3-yr validity, 10-day early window & Sec 190(2) check", "RTO & Vahan"),
    PUC_COMPLIANCE_GUARD("PUC Validity & CMVR Emission Guard", "6/12-mo PUC cycle, Vahan sync & Sec 190(2) ₹10,000 fine guard", "Running & Tolls"),
    PUCC_COMPLIANCE_GUARD("PUCC & Vahan Emission Guard", "CMVR Rule 115 expiry check, Vahan sync & pre-test readiness", "Running & Tolls"),
    PUCC_VAHAN_SYNC_GUARD("PUCC & Vahan Sync Guard", "CMVR Rule 115(7) validity, NIC Vahan upload & MV Act Sec 190(2) protection", "RTO & Vahan"),
    HP_REMOVAL("Loan Closure & RC Lien Removal", "ULI digital e-NOC / Form 35 hypothecation termination", "Ownership"),
    HYPOTHECATION_REMOVAL("Loan Hypothecation Removal (Form 35)", "90-day NOC clock, Vahan e-Hypothecation & ₹200 lien clearance", "Ownership"),
    HYPOTHECATION_REMOVAL_F35("Hypothecation Removal (Form 35)", "CMVR Rule 61 lien termination, 90-day NOC window & insurance sync", "RTO & Vahan"),
    HYPOTHECATION_FORM_35("Hypothecation Removal (Form 35)", "MV Act Sec 51(3) Form 35 lien removal, 90-day NOC window & insurer HPA sync", "RTO & Vahan"),
    WARRANTY_SERVICE("5-Yr Warranty & Service Cost Planner", "Lock delivery extended warranty & strip advisor fluff", "Ownership"),
    SERVICE_ESTIMATE_AUDITOR("Service Job-Card & Warranty Auditor", "Strip non-manual workshop upsells & verify OEM warranty rules", "Ownership"),
    PERIODIC_SERVICE_AUDITOR("Service Schedule & Job Card Audit", "Trim dealer upsells, verify OEM intervals & protect warranty", "Running & Tolls"),
    PERIODIC_SERVICE_JOB_CARD("Service & Job Card Auditor", "Separate OEM service from extras & verify pickup items", "Running & Tolls"),
    SERVICE_JOB_CARD_AUDIT("Service & Job Card Auditor", "Strip unapproved job-card add-ons & benchmark OEM service costs", "Running & Tolls"),
    PERIODIC_SERVICE_WARRANTY("Service, Warranty & RSA Guard", "OEM service interval, warranty protection & 24x7 RSA audit", "Running & Tolls"),
    PUCC_SERVICE_WARRANTY("PUCC, Service & Warranty Guard", "CMVR Rule 115(7) Vahan PUCC sync, OEM warranty intervals & RSA", "Running & Tolls"),
    FUEL_EV_RUNNING_COST("Fuel, EV & Running Cost Guard", "Real-world ₹/km burn, monthly commute outlay & efficiency audit", "Running & Tolls"),
    ENERGY_RUNNING_COST_AUDIT("Energy & Running Cost Auditor", "Real-world ₹/km, Bengaluru fuel/kWh spend & CNG/EV compliance", "Running & Tolls"),
    RUNNING_COST_ENERGY_TCO("Running Cost & Energy Audit", "Cost/km, home vs. DC charging mix & monthly maintenance reserve", "Running & Tolls"),
    EV_CHARGER("EV Wallbox, BESCOM & PM E-DRIVE Audit", "Apartment RWA NOC, LT-6(c) tariff & 2W subsidy", "Ownership"),
    INSURANCE_RENEWAL("Motor Insurance Renewal & IDV Auditor", "IRDAI IDV check, NCB, RTI & monsoon engine-lock cover", "Ownership"),
    MOTOR_INSURANCE_AUDIT("Motor Insurance IDV & Add-On Audit", "Tariff IDV depreciation, Engine/Zero-Dep add-ons & 90-day NCB rule", "Ownership"),
    INSURANCE_IDV_NCB_AUDIT("Insurance IDV, Add-Ons & NCB Audit", "Verify target IDV, NCB discount & flood/zero-dep add-ons", "Running & Tolls"),
    MOTOR_INSURANCE_NCB("Insurance, IDV & NCB Guard", "Target IDV, NCB claim break-even & four-layer coverage audit", "Buying & Finance"),
    MOTOR_INSURANCE_IDV_NCB("Insurance IDV, NCB & Coverage Audit", "Target IDV, NCB claim break-even & four-layer coverage audit", "Buying & Finance"),
    INSURANCE_CLAIM_GUARD("Insurance Claim & Ombudsman Guard", "Cashless vs. reimbursement, Zero-Dep & GRO/Ombudsman path", "Running & Tolls"),
    ACCIDENT_CLAIM_SURVEYOR("Accident Claim & Surveyor Guard", "FIR/CSR rules, surveyor gate & out-of-pocket claim split", "Running & Tolls"),
    ACCIDENT_CLAIM_MACT_GUARD("Accident Claim, FIR & MACT Guard", "Cashless OD surveyor steps, police FIR/GDR & MV Act Sec 161/164/166", "Running & Tolls"),
    PUC_COMPLIANCE("2026 PUC Validity & Emission Guard", "3-yr BS-VI PUC cycle, 10-day renewal window & Parivahan check", "Ownership"),
    FASTAG_PASS("NHAI FASTag Annual Pass & KYV Audit", "₹3,075 pass break-even across 200 NH plazas & NPCI KYV check", "Ownership"),
    FASTAG_ANNUAL_PASS("NHAI FASTag Annual Pass (₹3,075)", "200 NH crossings break-even, NICE Road exclusion & 2026 tag rules", "Ownership"),
    FASTAG_ANNUAL_PASS_PLANNER("NHAI FASTag Annual Pass (₹3,075)", "200-crossing break-even math, SH exclusions & 2026 KYV rules", "Running & Tolls"),
    FASTAG_ANNUAL_PASS_KYC("FASTag & Annual Pass Guard", "NHAI ₹3,075 Annual Pass (200 crossings / 1 yr) break-even & KYV check", "Running & Tolls"),
    FASTAG_TOLL_BUDGET("FASTag & Toll Budget Guard", "Tag balance buffer, monthly toll budget & KYC/unlink check", "Running & Tolls"),
    FASTAG_TOLL_KYC_GUARD("FASTag & Highway Toll Guard", "2026 NHAI/KYV rules, One-Vehicle-One-Tag & toll buffer", "Running & Tolls"),
    FASTAG_TOLL_AUDIT("FASTag & Annual Pass Guard", "One Vehicle One FASTag, FY 2026–27 ₹3,075 Annual Pass & toll audit", "Running & Tolls"),
    E_CHALLAN("KA e-Challan & Transfer Dues Auditor", "50% Nov–Dec 2026 concession & Parivahan verification", "Ownership"),
    RECALL_AND_RSA("VIN Recall Check & 24x7 RSA Vault", "MoRTH Vahan safety recall check, flatbed tow protocol & one-tap OEM RSA", "Ownership"),
    ACCIDENT_HYDROLOCK_RSA("Hydrolock, Accident & RSA Guard", "Flood no-crank rules, flatbed towing limits & 112 dialer", "Running & Tolls"),
    MONSOON_HYDROLOCK_RSA("Monsoon Hydrolock & RSA Guard", "Stop-crank rule, Engine Protect check & RSA towing steps", "Running & Tolls"),
    MONSOON_RSA_EMERGENCY("Monsoon & RSA Emergency Guard", "Hydro-lock prevention, flatbed tow protocol & SOS dialer", "Running & Tolls"),
    TRADE_IN("Trade-In Value & Insurance NCB Transfer", "Showroom exchange + OEM bonus + NCB Retention Letter", "Resale / Exit"),
    RESALE_NCB_RETENTION("Resale Value, Exchange & NCB Guard", "BLR direct sale vs. exchange bonus math & 3-yr NCB retention", "Resale / Exit"),
    SCRAPPAGE_COD("RVSF Scrappage CoD Stacker", "25% KA road-tax rebate, reg waiver & OEM bonus", "Resale / Exit"),
    VEHICLE_SCRAPPAGE_RVSF("Vehicle Scrappage (RVSF) Guard", "RVSF Rules 2021, Certificate of Deposit (CD) & Vahan RC cancellation", "RTO & Vahan"),
    RVSF_SCRAPPAGE_PLANNER("RVSF Scrappage & CoD Tax Rebate", "Scrap metal payout, 25% CoD KA road-tax rebate & CoVS cancellation", "End of Life"),
    RVSF_SCRAPPAGE_CD_GUARD("RVSF Scrappage & CD Guard", "Authorized RVSF deregistration, scrap payout & Certificate of Deposit", "RTO & Vahan"),
    USED_CAR_AUDIT("Used Vehicle & RC Transfer Auditor", "Vahan lien check, odometer history & counter-offer", "Resale / Exit"),
    RESALE_DEPRECIATION("Resale Curve & Sweet-Spot Exit Planner", "Forecast Year 3/5/7 Bengaluru resale value & monthly capital burn", "Resale / Exit"),
    BOOKING_REFUND("Booking Token & Refund SLA Auditor", "Zero-deduction delay refund & formal OEM notice", "Legal"),
    LEGAL_ESCALATION("OEM Escalation & e-Jagriti Legal Kit", "7-day final notice, NCH (1915) & e-Jagriti filing", "Legal"),
    MOTOR_CLAIM_ADVOCATE("Motor Claim & Ombudsman Advocate", "Audit cashless bill cuts, send GRO notice & open IRDAI Bima Bharosa", "Legal"),
    INSURANCE_OMBUDSMAN("Insurance Claim & Ombudsman Guard", "IRDAI Bima Bharosa & Bengaluru Ombudsman (Karnataka) escalation", "Legal"),
    INSURANCE_CLAIM_DISPUTE("Claim Dispute & Ombudsman Guard", "IRDAI 30-day TAT interest, GRO rebuttal & ₹50L Ombudsman path", "Running & Tolls"),
    VAULT_READINESS_ROLLUP("Vault Readiness & Annual Rollup", "100-pt compliance score, Vahan hold check & annual cost reserve", "Vault Summary"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnershipVaultHubBottomSheet(
    vehicleTitle: String = "Bengaluru Vehicle Lifecycle Suite",
    onDismiss: () -> Unit,
) {
    var selectedStage by remember { mutableStateOf("All") }
    var activeTool by remember { mutableStateOf<OwnershipAuditTool?>(null) }

    val stages = listOf("All", "Overview", "Buying", "RTO & Vahan", "Ownership", "Tax & Biz", "Resale / Exit", "Legal", "Running & Tolls", "Vault Summary", "End of Life")
    val filteredTools = remember(selectedStage) {
        if (selectedStage == "All") OwnershipAuditTool.entries else OwnershipAuditTool.entries.filter { it.stageTag == selectedStage }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "I WANT • Ownership & Audit Vault",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Bengaluru regulatory, tax & lifecycle tools:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                stages.take(5).forEach { stage ->
                    FilterChip(
                        selected = selectedStage == stage,
                        onClick = { selectedStage = stage },
                        label = { Text(stage, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                stages.drop(5).forEach { stage ->
                    FilterChip(
                        selected = selectedStage == stage,
                        onClick = { selectedStage = stage },
                        label = { Text(stage, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filteredTools, key = { it.name }) { tool ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeTool = tool },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(tool.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(tool.subtitle, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Gold)
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text("Close Vault", fontWeight = FontWeight.Bold)
            }
        }
    }

    when (activeTool) {
        OwnershipAuditTool.OWNERSHIP_VAULT_SUMMARY -> OwnershipVaultSummaryBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.COMMUTE_TCO -> CommuteCostEstimatorBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.FUEL_VS_EV_TCO -> FuelVsEvTcoBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.AUTO_LOAN -> AutoLoanAuditorBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.AUTO_LOAN_APR_AUDITOR -> AutoLoanAprAuditorBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.AUTO_LOAN_KFS_AUDIT -> AutoLoanKfsAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.AUTO_LOAN_KFS_APR_AUDIT -> AutoLoanKfsAprAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.AUTO_LOAN_FORECLOSURE_AUDIT -> AutoLoanForeclosureAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.DELIVERY_PDI -> DeliveryPdiAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PRE_DELIVERY_INSPECTION -> PreDeliveryInspectionBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PDI_CHECKLIST -> PreDeliveryInspectionBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PRE_DELIVERY_INVOICE_AUDIT -> PreDeliveryInvoiceAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.NEW_VEHICLE_PDI_INVOICE -> NewVehiclePdiInvoiceBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.NEW_VEHICLE_PDI_INVOICE_TCS -> NewVehiclePdiInvoiceTcsBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PRE_DELIVERY_INSPECTION_PDI -> PreDeliveryInspectionPdiBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PRE_DELIVERY_INSPECTION_GUARD -> PreDeliveryInspectionGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.VEHICLE_TRADE_IN_AUDIT -> VehicleTradeInAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INVOICE_AUDITOR -> ShowroomInvoiceAuditorBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INVOICE_ACCESSORY_AUDIT -> InvoiceAndAccessoryAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.QUOTATION_MARKUP_AUDITOR -> QuotationMarkupAuditorBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.USED_VEHICLE_HISTORY_AUDIT -> UsedVehicleHistoryAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.USED_VEHICLE_INSPECTION -> UsedVehicleAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.USED_VEHICLE_VALUATION_VAHAN -> UsedVehicleValuationVahanBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.CORP_LEASE -> CorporateCarLeaseBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.BIZ_TAX -> BusinessTaxBenefitBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RTO_DOCS -> RtoDocumentKitBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.VIP_NUMBER -> FancyNumberAuctionBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.BH_VS_KA_TAX -> BhVsKaRoadTaxBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.KA_VS_BH_TAX -> KarnatakaVsBhTaxBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.KA_VS_BH_TAX_AUDITOR -> KaVsBhTaxAuditorBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.KA_VS_BH_ROAD_TAX -> KaVsBhRoadTaxBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.KA_VS_BH_ROAD_TAX_GUARD -> KaVsBhRoadTaxBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.KA_VS_BH_ROAD_TAX_AUDIT -> KaVsBhRoadTaxAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INTERSTATE_NOC -> InterstateNocAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INTER_STATE_NOC_TAX_REFUND -> InterStateNocAndTaxRefundBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INTERSTATE_NOC_RE_REG -> InterstateNocReRegistrationBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INTERSTATE_RELOCATION_F28 -> InterstateRelocationForm28BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INTERSTATE_RELOCATION_NOC -> InterstateRelocationNocBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INTERSTATE_NOC_FORM_28 -> InterstateNocForm28GuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RC_TRANSFER -> RcOwnershipTransferBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.OWNERSHIP_TRANSFER -> OwnershipTransferForm2930BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.OWNERSHIP_TRANSFER_F29_30 -> OwnershipTransferForm2930BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.OWNERSHIP_TRANSFER_FORM2930 -> OwnershipTransferForm2930BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.OWNERSHIP_TRANSFER_FORM_29_30 -> OwnershipTransferForm2930BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RC_RENEWAL_ELV -> RcRenewalAndElvBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RC_RENEWAL_15YR -> RcRenewalForm25BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RC_RENEWAL_FORM25 -> RcRenewalForm25BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RC_RENEWAL_FORM_25 -> RcRenewalForm25GuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RC_RENEWAL_F25 -> RcRenewalForm25BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RC_RENEWAL_GREEN_TAX -> RcRenewalForm25GreenTaxBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.DUPLICATE_RC -> DuplicateRcBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.DUPLICATE_RC_AND_HSRP -> DuplicateRcAndHsrpBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.DUPLICATE_RC_AND_HSRP_GUARD -> DuplicateRcAndHsrpBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.DUPLICATE_RC_FORM_26 -> DuplicateRcForm26GuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.DUPLICATE_RC_FORM_26_GUARD -> DuplicateRcForm26GuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.LOST_RC_RECOVERY -> LostRcRecoveryBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.LOST_MUTILATED_RC_F26 -> LostMutilatedRcForm26BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.HSRP_COMPLIANCE -> HsrpComplianceBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.HSRP_COMPLIANCE_GUARD -> HsrpComplianceGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.HSRP_STICKER_COMPLIANCE -> HsrpStickerComplianceBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.HSRP_COLOR_STICKER_GUARD -> HsrpColorStickerGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.HSRP_FUEL_STICKER_GUARD -> HsrpComplianceGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RC_ADDRESS_CHANGE -> AddressChangeForm33BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.ADDRESS_CHANGE_FORM33 -> AddressChangeForm33BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RC_ADDRESS_CHANGE_F33 -> RcAddressChangeForm33BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.ADDRESS_CHANGE_FORM_33 -> AddressChangeForm33GuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.DL_AND_IDP_PLANNER -> DrivingLicenceAndIdpBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.DRIVING_LICENCE_SARATHI_GUARD -> DrivingLicenceSarathiGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INHERITANCE_TRANSFER -> InheritanceTransferBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INHERITANCE_TRANSFER_F31 -> InheritanceTransferForm31BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INHERITANCE_FORM31_GUARD -> InheritanceForm31GuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.SUCCESSION_TRANSFER_FORM_31 -> SuccessionTransferForm31BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.COMMERCIAL_FLEET_COMPLIANCE -> CommercialFleetComplianceBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.VEHICLE_CATEGORY_CONVERSION -> VehicleCategoryConversionBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.CATEGORY_CONVERSION_GUARD -> CategoryConversionBoardGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.CATEGORY_CONVERSION_BOARD_GUARD -> CategoryConversionBoardGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.BTP_ECHALLAN_AUDITOR -> BtpEchallanAuditorBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.BTP_ECHALLAN_GUARD -> BtpEchallanGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.BTP_CHALLAN_GUARD -> BtpChallanGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.BTP_CHALLAN_LOK_ADALAT -> BtpChallanLokAdalatBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.BTP_ECHALLAN_LOK_ADALAT_GUARD -> BtpEchallanLokAdalatBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PUC_COMPLIANCE_AUDIT -> PucComplianceAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PUC_COMPLIANCE_GUARD -> PucComplianceGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PUCC_COMPLIANCE_GUARD -> PuccComplianceGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PUCC_VAHAN_SYNC_GUARD -> PuccVahanSyncGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.HP_REMOVAL -> HypothecationRemovalBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.HYPOTHECATION_REMOVAL -> HypothecationRemovalBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.HYPOTHECATION_REMOVAL_F35 -> HypothecationRemovalForm35BottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.HYPOTHECATION_FORM_35 -> HypothecationForm35GuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.WARRANTY_SERVICE -> WarrantyAndServiceBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.SERVICE_ESTIMATE_AUDITOR -> ServiceEstimateAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PERIODIC_SERVICE_AUDITOR -> PeriodicServiceAuditorBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PERIODIC_SERVICE_JOB_CARD -> PeriodicServiceJobCardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.SERVICE_JOB_CARD_AUDIT -> ServiceJobCardAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PERIODIC_SERVICE_WARRANTY -> PeriodicServiceWarrantyBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PUCC_SERVICE_WARRANTY -> PuccServiceWarrantyGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.FUEL_EV_RUNNING_COST -> FuelEvRunningCostBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.ENERGY_RUNNING_COST_AUDIT -> RunningCostEnergyTcoBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RUNNING_COST_ENERGY_TCO -> RunningCostEnergyTcoBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.EV_CHARGER -> EvChargerAndSubsidyBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INSURANCE_RENEWAL -> InsuranceRenewalAuditorBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.MOTOR_INSURANCE_AUDIT -> MotorInsurancePolicyAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INSURANCE_IDV_NCB_AUDIT -> InsuranceIdvNcbAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.MOTOR_INSURANCE_NCB -> MotorInsuranceIdvNcbBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.MOTOR_INSURANCE_IDV_NCB -> MotorInsuranceIdvNcbBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INSURANCE_CLAIM_GUARD -> InsuranceClaimGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.ACCIDENT_CLAIM_SURVEYOR -> AccidentClaimSurveyorBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.ACCIDENT_CLAIM_MACT_GUARD -> AccidentClaimMactGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.PUC_COMPLIANCE -> PucComplianceBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.FASTAG_PASS -> FastagAnnualPassBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.FASTAG_ANNUAL_PASS -> FastagAnnualPassBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.FASTAG_ANNUAL_PASS_PLANNER -> FastagAnnualPassPlannerBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.FASTAG_ANNUAL_PASS_KYC -> FastagAnnualPassKycBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.FASTAG_TOLL_BUDGET -> FastagTollBudgetBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.FASTAG_TOLL_KYC_GUARD -> FastagTollKycGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.FASTAG_TOLL_AUDIT -> FastagAnnualPassKycBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.E_CHALLAN -> EChallanAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RECALL_AND_RSA -> RecallAndRsaProtocolBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.ACCIDENT_HYDROLOCK_RSA -> AccidentHydrolockRsaBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.MONSOON_HYDROLOCK_RSA -> MonsoonHydrolockRsaBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.MONSOON_RSA_EMERGENCY -> MonsoonRsaEmergencyBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.TRADE_IN -> TradeInAndNcbBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RESALE_NCB_RETENTION -> ResaleAndNcbRetentionBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.SCRAPPAGE_COD -> ScrappageCodBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.VEHICLE_SCRAPPAGE_RVSF -> VehicleScrappageRvsfGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RVSF_SCRAPPAGE_PLANNER -> RvsfScrappagePlannerBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RVSF_SCRAPPAGE_CD_GUARD -> RvsfScrappageCdGuardBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.USED_CAR_AUDIT -> PreOwnedVehicleAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.RESALE_DEPRECIATION -> ResaleDepreciationBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.BOOKING_REFUND -> BookingCancellationAuditBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.LEGAL_ESCALATION -> ConsumerEscalationBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.MOTOR_CLAIM_ADVOCATE -> MotorClaimAdvocateBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INSURANCE_OMBUDSMAN -> InsuranceOmbudsmanBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.INSURANCE_CLAIM_DISPUTE -> InsuranceClaimDisputeBottomSheet(onDismiss = { activeTool = null })
        OwnershipAuditTool.VAULT_READINESS_ROLLUP -> OwnershipVaultReadinessBottomSheet(onDismiss = { activeTool = null })
        null -> Unit
    }
}
