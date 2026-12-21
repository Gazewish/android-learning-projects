import math

print("=== MCQ Numerical Checks ===")
# MCQ 14: Shallow depth theory - divide H into 3 layers, keep v and u0 constant
# L' = v * (H/3) / u0 = L / 3 -> shortened by 2/3
print("MCQ 14: L'/L = 1/3, shortened by:", 1 - 1/3)

# MCQ 25: SV = 25% (250 mL/L), MLSS = 2000 mg/L = 2.0 g/L -> SVI = 250 / 2.0 = 125
print("MCQ 25: SVI =", (25 * 10) / (2000 / 1000))

# MCQ 49: Water content from 99% to 96%: V2/V1 = (100-99)/(100-96) = 1/4 -> reduced by 3/4
v_ratio_49 = (100 - 99) / (100 - 96)
print("MCQ 49: V2/V1 =", v_ratio_49, "reduced by =", 1 - v_ratio_49)

print("\n=== Section 5: 14 Calculation Problems ===")

# Calc 1: Lime-Soda softening
HT = 1.60        # mmol/L (Ca2+ + Mg2+)
HCO3 = 2.58      # mmol/L
Mg = 1.00        # mmol/L
Ca = HT - Mg     # 0.60 mmol/L
Na = 0.03        # mmol/L
SO4 = 0.125      # mmol/L
Cl = 0.40        # mmol/L
CO2_mg = 5.8     # mg/L
excess = 0.10    # mmol/L

cat_eq = 2 * HT + Na
an_eq = HCO3 + 2 * SO4 + Cl
assert abs(cat_eq - an_eq) < 1e-9, f"Charge imbalance: {cat_eq} vs {an_eq}"
HC = HCO3 / 2.0
HNC = HT - HC
CO2_mmol = CO2_mg / 44.0
lime_mmol = CO2_mmol + HC + Mg + excess
soda_mmol = HNC + excess
print(f"Calc 1: Charge eq={cat_eq:.2f} meq/L | HC={HC:.2f} mmol/L, HNC={HNC:.2f} mmol/L | CO2={CO2_mmol:.4f} mmol/L | Lime={lime_mmol:.3f} mmol/L, Soda={soda_mmol:.2f} mmol/L")
# Also check if CO2 was read as 25.8 mg/L in case of no-space reading:
print(f"  (Alt if CO2=25.8 mg/L: CO2={25.8/44:.4f} mmol/L -> Lime={25.8/44 + HC + Mg + excess:.3f} mmol/L)")

# Calc 2: Radial-flow sedimentation tank
Q2 = 1800.0  # m3/h
C1, C2 = 250.0, 80.0
t2 = 1.5     # h
h2 = 3.3     # m
E2 = (C1 - C2) / C1 * 100
V2 = Q2 * t2
A2 = V2 / h2
D2_single = math.sqrt(4 * A2 / math.pi)
D2_two = math.sqrt(4 * (A2 / 2) / math.pi)
q2 = Q2 / A2
print(f"Calc 2: E={E2:.1f}%, V={V2:.1f} m3, A={A2:.2f} m2, q={q2:.2f} m3/(m2.h), D(1 tank)={D2_single:.2f} m, D(2 tanks)={D2_two:.2f} m")

# Calc 3: SVI and moisture content
MLSS3 = 2.5  # g/L
SV3_pct = 30.0  # % (30 mL / 100 mL)
SVI3 = (SV3_pct * 10) / MLSS3  # 300 / 2.5 = 120 mL/g
dry_g3 = 0.1 * MLSS3           # 0.25 g in 100 mL
wet_g3 = 30.0 * 1.0            # 30 g
P3 = (wet_g3 - dry_g3) / wet_g3 * 100
print(f"Calc 3: SVI={SVI3:.1f} mL/g, Moisture={P3:.2f}%")

# Calc 4: SV, SVI, Return ratio R, Return sludge conc Xr
MLSS4 = 3.0   # g/L
SV4 = 200.0 / 1000.0  # 0.20 (20%)
SVI4 = 200.0 / MLSS4  # 66.67 mL/g
Xr4 = 1000.0 / SVI4   # 15.0 g/L
R4 = MLSS4 / (Xr4 - MLSS4)  # 0.25 (25%)
print(f"Calc 4: SV={SV4*100:.1f}%, SVI={SVI4:.2f} mL/g, Xr={Xr4:.1f} g/L (15000 mg/L), R={R4*100:.1f}%")

# Calc 5: Activated sludge
Q5 = 25000.0  # m3/d
V5 = 8000.0   # m3
S0_5 = 0.30   # kg/m3 (300 mg/L)
eta5 = 0.90
Se_5 = S0_5 * (1 - eta5)  # 0.03 kg/m3
X5 = 3.0      # kg/m3 (3000 mg/L MLSS)
Xv5 = X5 * 0.75  # 2.25 kg/m3 MLVSS
a5, b5, A5, B5 = 0.60, 0.07, 0.45, 0.14
Fw5_mlss = (Q5 * S0_5) / (V5 * X5)
Fw5_mlvss = (Q5 * S0_5) / (V5 * Xv5)
dXv5 = a5 * Q5 * (S0_5 - Se_5) - b5 * V5 * Xv5
dX5 = dXv5 / 0.75
theta_c5 = (V5 * Xv5) / dXv5
O2_5 = A5 * Q5 * (S0_5 - Se_5) + B5 * V5 * Xv5
print(f"Calc 5: Fw(MLSS)={Fw5_mlss:.4f}, Fw(MLVSS)={Fw5_mlvss:.4f}, theta_c={theta_c5:.2f} d, dXv={dXv5:.1f} kgVSS/d, dX={dX5:.1f} kgSS/d, O2={O2_5:.1f} kgO2/d")

# Calc 6: Sludge dewatering 99.5% -> 98.5% (1 percentage point) vs 1% of water
ratio6_pct_pt = (100 - 98.5) / (100 - 99.5)  # V1 / V2 = 3.0
print(f"Calc 6: V1:V2 (99.5% -> 98.5%) = {ratio6_pct_pt:.1f} : 1")

# Calc 7: Activated sludge V and dX
Q7 = 20000.0
S_raw7 = 300.0
S0_7 = S_raw7 * (1 - 0.30)  # 210 mg/L = 0.21 kg/m3
Se_7 = 20.0                 # 0.02 kg/m3
a7, b7, tc7, Xv7 = 0.5, 0.06, 10.0, 3.5  # kg/m3
# 1/tc = a * Q*(S0-Se)/(V*Xv) - b  => V*Xv = a*Q*(S0-Se) / (1/tc + b)
BOD_rem7 = Q7 * (S0_7 - Se_7) / 1000.0  # 3800 kg/d
VXv7 = a7 * BOD_rem7 / (1.0 / tc7 + b7)
V7 = VXv7 / Xv7
dXv7 = VXv7 / tc7
print(f"Calc 7: S0={S0_7} mg/L, BOD_rem={BOD_rem7} kg/d, V={V7:.2f} m3, dXv={dXv7:.2f} kgVSS/d")

# Calc 8: High-rate trickling filter
Q8 = 5200.0
Sa8 = 300.0 * (1 - 0.30)  # 210 mg/L
S0_8 = 150.0
Se_8 = 30.0
Fw8 = 1.2  # kgBOD5/(m3.d)
R8 = (Sa8 - S0_8) / (S0_8 - Se_8)  # 0.5
V8_no_rec = (Q8 * Sa8 / 1000.0) / Fw8       # 910 m3
V8_with_rec = (Q8 * (1 + R8) * S0_8 / 1000.0) / Fw8  # 975 m3
qv8_with = Q8 * (1 + R8) / V8_with_rec      # 8.0 m3/(m3.d)
qv8_no = Q8 * (1 + R8) / V8_no_rec          # 8.57 m3/(m3.d)
print(f"Calc 8: R={R8:.2f}, V(with rec BOD)={V8_with_rec:.1f} m3 (qv={qv8_with:.2f}, qA@H=2m={qv8_with*2:.2f}), V(no rec BOD)={V8_no_rec:.1f} m3 (qv={qv8_no:.2f}, qA@H=2m={qv8_no*2:.2f})")

# Calc 9: Excess sludge dX and total oxygen demand R
Q9 = 2400.0
S0_9, Se_9 = 180.0, 40.0
Xv9 = 1.8  # kg/m3
V9 = 500.0
a9, b9 = 0.65, 0.096
BOD_rem9 = Q9 * (S0_9 - Se_9) / 1000.0  # 336 kg/d
dXv9 = a9 * BOD_rem9 - b9 * V9 * Xv9    # 132 kg/d
R9_068 = BOD_rem9 / 0.68 - 1.42 * dXv9
R9_147 = 1.47 * BOD_rem9 - 1.42 * dXv9
print(f"Calc 9: BOD_rem={BOD_rem9:.1f} kg/d, dXv={dXv9:.1f} kg/d, R(1/0.68)={R9_068:.2f} kgO2/d, R(1.47)={R9_147:.2f} kgO2/d")

# Calc 10: Lab RBC
D10 = 0.5
n10 = 10
A10 = 2 * n10 * (math.pi * D10**2 / 4.0)  # 3.927 m2
Q10_m3d = 40.0 * 24 / 1000.0              # 0.96 m3/d
q10 = Q10_m3d / A10                       # 0.2445 m3/(m2.d)
FA10_in = (Q10_m3d * 200.0) / A10         # 48.89 gBOD5/(m2.d)
FA10_rem = (Q10_m3d * (200.0 - 50.0)) / A10  # 36.67 gBOD5/(m2.d)
print(f"Calc 10: A={A10:.4f} m2, q={q10:.4f} m3/(m2.d) ({q10*1000:.1f} L/(m2.d)), FA_in={FA10_in:.2f} g/(m2.d), FA_rem={FA10_rem:.2f} g/(m2.d)")

# Calc 11: Anaerobic digester volume
Ws11 = 2268.0  # kg/d dry solids
P11 = 0.965
V_sludge11 = (Ws11 / 1000.0) / (1 - P11)  # 64.8 m3/d
V_dig11 = V_sludge11 / 0.05               # 1296 m3
print(f"Calc 11: Wet sludge={V_sludge11:.2f} m3/d, Digester V={V_dig11:.1f} m3")

# Calc 12: DAF sludge thickening
Q12 = 3000.0  # m3/d
C12 = 1000.0 * (1 - 0.993)  # 7 kg/m3
S12 = Q12 * C12             # 21000 kg/d
AS12 = 0.025
Cs12 = 0.029                # kg/m3 (29 mg/L)
f12 = 0.5
P12_abs = (0.3 + 0.1) / 0.1 # 4.0 atm
air_mass12 = AS12 * S12     # 525 kg/d
dC12 = Cs12 * (f12 * P12_abs - 1.0)  # 0.029 kg/m3
Qr12 = air_mass12 / dC12    # 18103.45 m3/d
air_vol_std = air_mass12 / 1.293
air_vol_20C = air_mass12 / 1.205
print(f"Calc 12: S={S12:.0f} kg/d, Air mass={air_mass12:.1f} kg/d ({air_vol_std:.1f} Nm3/d or {air_vol_20C:.1f} m3/d @20C), Qr={Qr12:.2f} m3/d")

# Calc 13: HCl neutralization with limestone (40% active CaCO3)
Q13 = 1000.0  # m3/d
C_HCl = 7.0   # kg/m3 (7 g/L)
m_HCl = Q13 * C_HCl  # 7000 kg/d
# CaCO3 + 2HCl -> CaCl2 + H2O + CO2 (100 : 73)
m_CaCO3_pure = m_HCl * 100.0 / 73.0
m_limestone_CaCO3 = m_CaCO3_pure / 0.40
# Also check if 40% means CaO equivalent (MW=56 -> 56 : 73):
m_limestone_CaO = (m_HCl * 56.0 / 73.0) / 0.40
print(f"Calc 13: HCl={m_HCl:.0f} kg/d, Pure CaCO3={m_CaCO3_pure:.2f} kg/d, Limestone(40% CaCO3)={m_limestone_CaCO3:.2f} kg/d ({m_limestone_CaCO3/1000:.2f} t/d) [Alt 40% CaO: {m_limestone_CaO:.2f} kg/d]")

# Calc 14: Cd2+ precipitation with Ca(OH)2
Cd_res_mol = (0.1e-3) / 112.0  # mol/L
Ksp_Cd = 2.2e-14
OH_mol = math.sqrt(Ksp_Cd / Cd_res_mol)
pOH = -math.log10(OH_mol)
pH14 = 14.0 - pOH
Ca_mol = 0.5 * OH_mol
Ca_mg = Ca_mol * 40.0 * 1000.0
print(f"Calc 14: [Cd2+]={Cd_res_mol:.4e} mol/L, [OH-]={OH_mol:.4e} mol/L, pH={pH14:.2f}, [Ca2+]={Ca_mol:.4e} mol/L ({Ca_mg:.2f} mg/L)")
