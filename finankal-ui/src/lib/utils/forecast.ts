export const FORECAST_START = "2026-12";
export const FORECAST_MONTHS = 49; // Dec 2026 → Dec 2030

export const SCENARIOS = [
    { key: "A", label: "A: current habits", spend: 66000, color: "#ef4444", dash: [6, 4] },
    { key: "B", label: "B: realistic cuts", spend: 22000, color: "#f59e0b", dash: [2, 3] },
    { key: "C", label: "C: strict", spend: 16500, color: "#10b981", dash: [8, 3, 2, 3] }
] as const;

const SALARY = 36500;

/**
 * Net worth at the debt snapshot, then at the end of each month from FORECAST_START (FORECAST_MONTHS + 1 values), if living costs (rent, food, cash, leisure; not debt payments)
 * stay at `living` a month and salary stays at SALARY. Surplus pays Maya first (≈48%/yr), then card debt (3%/mo);
 * a shortfall is borrowed at 3%/mo.
 * shortcut: the debt snapshot (balances and instalment tables of 19 Nov 2026) is hard-coded, not read from the ledger;
 * re-snapshot it, or read the loan and card schedules, when payments drift from it.
 */
export function forecastNetWorth(living: number): number[] {
    let cash = 10304;
    let uno = 190114.32, mari1 = 37235, mari2 = 2830, ubConvert = 3704, ubBill = 10372;
    let maya = 98194, cards = 34425 + 6900, atome = 22111, borrowed = 0;
    const net = () => Math.round(cash - (uno + mari1 + mari2 + ubConvert + ubBill + maya + cards + atome + borrowed));
    const out = [net()];
    const take = (owed: number, instalment: number) => Math.min(owed, instalment);

    for (let i = 0; i < FORECAST_MONTHS; i++) {
        cash += SALARY - living;
        let pay = 0;
        for (const [owed, instalment, set] of [
            [uno, 7921.43, (v: number) => (uno = v)],
            [mari1, 3723.5, (v: number) => (mari1 = v)],
            [mari2, 943.3, (v: number) => (mari2 = v)],
            [ubConvert, 617, (v: number) => (ubConvert = v)],
            [ubBill, 1482, (v: number) => (ubBill = v)]
        ] as const) {
            const p = take(owed, instalment);
            set(owed - p);
            pay += p;
        }
        maya *= 1.039; // 0.133% a day
        const mayaPay = take(maya, i === 0 ? 5099 : 7862);
        maya -= mayaPay;
        pay += mayaPay + atome;
        atome = 0;
        cash -= pay;
        cards *= 1.03;
        borrowed *= 1.03;

        if (cash < 0) {
            borrowed -= cash;
            cash = 0;
        } else {
            const mayaExtra = Math.min(cash, maya); maya -= mayaExtra; cash -= mayaExtra;
            const repaid = Math.min(cash, borrowed); borrowed -= repaid; cash -= repaid;
            const cardsPaid = Math.min(cash, cards); cards -= cardsPaid; cash -= cardsPaid;
        }
        out.push(net());
    }
    return out;
}
