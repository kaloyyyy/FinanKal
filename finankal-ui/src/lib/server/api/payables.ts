import { api } from "./client";
import type { Payable } from "$lib/utils/payables";

/** GET /api/me/payables: unpaid loan and card installments, soonest first. */
export async function getPayables(): Promise<Payable[]> {
    const payables = await api<Payable[]>(`/api/me/payables`);
    return payables.map((p) => ({ ...p, amount: Number(p.amount) }));
}

/** PUT /api/me/paikot/{accountId}: the card that can pay this account's dues; a null cardId removes the link. */
export async function setPaikotLink(accountId: string, cardId: string | null, feePercent = 0): Promise<void> {
    await api(`/api/me/paikot/${accountId}`, { method: "PUT", body: JSON.stringify({ cardId, feePercent }) });
}

export interface NewInstallments {
    name: string;
    sourceAccountId: string;
    accountId: string;
    firstInstallmentNumber?: number;
    monthlyRatePercent?: number; // a card plan's monthly interest rate; only read when updating
    installments: { dueDate: string; amount: string }[]; // yyyy-MM-dd, decimal string; in due-date order
}

/** POST /api/me/payables: records a loan's installments. Throws with the API's error body when rejected. */
export async function createInstallments(schedule: NewInstallments): Promise<{ scheduleId: string }> {
    return api(`/api/me/payables`, { method: "POST", body: JSON.stringify(schedule) });
}

export async function updateInstallments(scheduleId: string, schedule: NewInstallments): Promise<void> {
    await api(`/api/me/payables/${scheduleId}`, { method: "PUT", body: JSON.stringify(schedule) });
}
export async function deleteInstallments(scheduleId: string): Promise<void> {
    await api(`/api/me/payables/${scheduleId}`, { method: "DELETE" });
}
export async function payCardInstallment(occurrenceId: string, transactionId?: string): Promise<void> {
    const query = transactionId ? `?transactionId=${encodeURIComponent(transactionId)}` : "";
    await api(`/api/me/payables/occurrences/${occurrenceId}/pay${query}`, { method: "POST" });
}
