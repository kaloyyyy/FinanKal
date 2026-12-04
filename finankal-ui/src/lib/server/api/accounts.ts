import { api } from './client';
import type {LedgerEntryDto} from "$lib/types/ledger";

export interface LoanDetails {
    accountId: string;
    name: string;
    bookedOn: string;
    dailyRate: number;
    principalOn: string;
    principal: number;
    principalLeft?: number; // read only
    scheduledLeft?: number; // read only
}

export interface Account {
    id: string;
    name: string;
    type: string;
    balance: number;
    creditLimit?: number;
    billingDay?: number;
    statementShift?: string;
    paymentDueDays?: number;
    dueRule?: string;
    createdAt: string;
}

export interface CardTerms {
    creditLimit: number;
    billingDay: number;
    paymentDueDays: number;
    dueRule: string;
    statementShift: string;
}

export async function updateCreditCard(accountId: string, terms: CardTerms): Promise<void> {
    await api<void>(`/api/me/credit-cards/${accountId}`, { method: "PUT", body: JSON.stringify(terms) });
}

/**
 * GET /api/accounts/{id}
 */
export async function getAccount(id: string): Promise<Account> {
    return api<Account>(`/api/accounts/${id}`);
}

/**
 * GET /api/accounts/{id}/balance
 */
export async function getAccountBalance(id: string): Promise<number> {
    return api<number>(`/api/accounts/${id}/balance`);
}

export function getLedgerEntries(id: string) {

    return api<LedgerEntryDto[]>(
        `/api/ledger-entries/${id}`
    );
}

/**
 * GET /api/me/accounts
 */
export async function getUserAccounts(): Promise<Account[]> {
    return api<Account[]>(`/api/me/accounts`);
}

export async function getLoanDetails(accountId: string): Promise<LoanDetails> {
    return api<LoanDetails>(`/api/me/loans/${accountId}`);
}
export async function updateLoanDetails(details: LoanDetails): Promise<void> {
    await api<void>(`/api/me/loans/${details.accountId}`, { method: "PUT", body: JSON.stringify(details) });
}
export async function deleteLoan(accountId: string): Promise<void> {
    await api<void>(`/api/me/loans/${accountId}`, { method: "DELETE" });
}
