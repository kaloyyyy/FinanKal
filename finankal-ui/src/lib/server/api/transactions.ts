import { ApiError, api } from "./client";

/**
 * Create a new double-entry transaction.
 */
export async function createTransaction(userId: string, payload: {
    description: string;
    /** yyyy-MM-dd; omitted = now */
    date?: string;
    entries: {
        accountId: string;
        amount: number;
        type: "DEBIT" | "CREDIT";
    }[];
}): Promise<{ id: string }> {
    return api<{ id: string }>(`/api/transactions?userId=${encodeURIComponent(userId)}`, { method: "POST", body: JSON.stringify(payload) });
}


/**
 * Recent transaction returned by:
 *
 * GET /api/users/{userId}/transactions/recent
 */
export type RecentTransaction = {
    id: string;
    description: string;
    amount: number;
    direction: "IN" | "OUT" | "TRANSFER";
    accountName: string;
    createdAt: string;
};


/**
 * Get the most recent transactions for a user.
 */
export async function getRecentTransactions(
    userId: string,
    limit = 5
): Promise<RecentTransaction[]> {

    const safeLimit = Math.min(Math.max(limit, 1), 20);

    return api<RecentTransaction[]>(`/api/users/${userId}/transactions/recent?limit=${safeLimit}`);
}


/**
 * Ledger entry belonging to a transaction.
 */
export type TransactionEntry = {
    id?: string;
    accountId: string;
    accountName?: string;
    amount: number;
    type: "DEBIT" | "CREDIT";
    description?: string | null;
    transactionId?: string | null;
    createdAt?: string | null;
};


/**
 * Transaction returned by:
 *
 * GET /api/users/{userId}/transactions
 */
export interface Transaction {
    id: string;
    description: string;
    createdAt: string;
    entries: TransactionEntry[];
}


export interface TransactionsResponse {
    transactions: Transaction[];
    total: number;
    limit: number;
    offset: number;
}
/**
 * Get all transactions for a user.
 */
export async function getUserTransactions(
    userId: string,
    limit = 50,
    offset = 0
): Promise<TransactionsResponse> {

    return api<TransactionsResponse>(`/api/users/${userId}/transactions?limit=${limit}&offset=${offset}`);
}


/**
 * Delete all of a user's transactions. Accounts are kept.
 *
 * DELETE /api/users/{userId}/transactions
 */
export async function clearUserTransactions(
    userId: string
): Promise<{ deletedTransactions: number }> {

    return api<{ deletedTransactions: number }>(`/api/users/${userId}/transactions`, { method: "DELETE" });
}


/**
 * Edit a transaction: its description, day and every entry (by id) with its account and amount.
 *
 * PUT /api/transactions/{id}?userId=...
 */
export async function updateTransaction(
    userId: string,
    transactionId: string,
    payload: {
        description: string;
        /** yyyy-MM-dd */
        date: string;
        entries: { id: string; accountId: string; amount: number; type: "DEBIT" | "CREDIT" }[];
    }
): Promise<void> {
    await api<void>(`/api/transactions/${transactionId}?userId=${encodeURIComponent(userId)}`, { method: "PUT", body: JSON.stringify(payload) })
        .catch((e) => rejection(e, "Couldn't save the transaction."));
}



/**
 * Delete a transaction.
 *
 * DELETE /api/transactions/{id}?userId=...
 */
export async function deleteTransaction(userId: string, transactionId: string): Promise<void> {
    await api<void>(`/api/transactions/${transactionId}?userId=${encodeURIComponent(userId)}`, { method: "DELETE" })
        .catch((e) => rejection(e, "Couldn't delete the transaction."));
}


/** Spring's GlobalExceptionHandler answers 400s with { message }: a reason the user can read. Other errors (a sign-in redirect) pass through. */
function rejection(e: unknown, fallback: string): never {
    if (!(e instanceof ApiError)) throw e;
    const message = (e.body as { message?: string } | null)?.message;
    throw new Error(e.status === 400 && message ? message.replace(/^invalid transaction: /, "") : fallback);
}


/**
 * Get a specific transaction.
 *
 * GET /api/transactions/{id}?userId=...
 */
export async function getTransaction(
    userId: string,
    transactionId: string
): Promise<Transaction> {

    return api<Transaction>(`/api/transactions/${transactionId}?userId=${encodeURIComponent(userId)}`);
}
