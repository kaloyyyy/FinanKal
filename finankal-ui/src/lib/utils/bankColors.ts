/**
 * Brand colours for account slices, matched on the account's name.
 *
 * Fills are solid or gradient. Owed fades to dark, predicted fades to light. MariBank and UnionBank
 * are both orange, so MariBank runs into blue; Mari Loan runs blue, orange, red.
 * shortcut: matched by name; move to a per-account colour once accounts can be edited in the app.
 */
interface Brand {
    match: RegExp;
    base: string; // a colour or a gradient
    marksDebt?: boolean;
    mark: string; // short letters shown on the account badge
    ink: string; // text colour that reads on `base`
    wallet?: boolean; // an e-wallet rather than a bank
}

const WHITE = "#ffffff";
const BRANDS: Brand[] = [
    // Mari Loan: the red end already says "owed", so no dark fade on top.
    {
        match: /mari\s*loan|maribank\s*loan/i,
        base: "linear-gradient(135deg, #2563eb, #f26b21 50%, #dc2626)",
        marksDebt: true,
        mark: "MB",
        ink: WHITE
    },
    { match: /maribank|maricard/i, base: "linear-gradient(135deg, #f26b21 40%, #2563eb)", mark: "MB", ink: WHITE },
    { match: /unionbank/i, base: "#f7941d", mark: "UB", ink: WHITE },
    { match: /maya\s*savings/i, base: "#00c853", mark: "MY", ink: WHITE }, // Maya Bank, not the wallet
    { match: /maya/i, base: "#00c853", mark: "MY", ink: WHITE, wallet: true },
    { match: /gcash/i, base: "#007dfe", mark: "GC", ink: WHITE, wallet: true },
    { match: /\bbpi\b/i, base: "#b5121b", mark: "BPI", ink: WHITE },
    { match: /\bbdo\b/i, base: "#0033a0", mark: "BDO", ink: WHITE },
    { match: /gotyme/i, base: "#00a6a0", mark: "GT", ink: WHITE },
    { match: /atome/i, base: "#f5e100", mark: "AT", ink: "#1c1917" },
    { match: /spaylater|shopee/i, base: "#ee4d2d", mark: "SP", ink: WHITE }
];

/** What an account's badge shows: its bank's colour, letters and ink, or null when the bank isn't known. */
export function bankBadge(name: string): { background: string; mark: string; ink: string; wallet: boolean } | null {
    const brand = BRANDS.find((b) => b.match.test(name));
    if (!brand) return null;
    return { background: bankBackground(name)!, mark: brand.mark, ink: brand.ink, wallet: !!brand.wallet };
}

// Laid over the brand fill, left to right along a bar.
const OWED_FADE = "linear-gradient(90deg, transparent, rgba(2, 6, 23, 0.65))";
const PREDICTED_FADE = "linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.65))";

/**
 * CSS background for an account's slice, or null when the bank isn't known (use the default colours).
 * "owed" adds the dark fade (unless the brand already marks debt); "predicted" adds the light one.
 */
export function bankBackground(name: string, mode: "held" | "owed" | "predicted" = "held"): string | null {
    const brand = BRANDS.find((b) => b.match.test(name));
    if (!brand) return null;
    const overlay = mode === "predicted" ? PREDICTED_FADE : mode === "owed" && !brand.marksDebt ? OWED_FADE : null;
    return overlay ? `${overlay}, ${brand.base}` : brand.base;
}
