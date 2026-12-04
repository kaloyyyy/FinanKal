import { error, fail, redirect, isRedirect } from "@sveltejs/kit";
import { ApiError } from "$lib/server/api/client";
import { deleteLoan, getAccount, getLedgerEntries, getLoanDetails, getUserAccounts, updateCreditCard, updateLoanDetails } from "$lib/server/api/accounts";
import { createInstallments, deleteInstallments, getPayables, payCardInstallment, updateInstallments } from "$lib/server/api/payables";
import { createTransaction, deleteTransaction, getTransaction, getUserTransactions } from "$lib/server/api/transactions";
import type { Actions, PageServerLoad } from "./$types";


/** For optional extras: a failed call is null, but a sign-in redirect still goes through. */
const orNull = (e: unknown) => { if (isRedirect(e)) throw e; return null; };

const isDisbursementFor = (description: string | undefined, accountName: string) => {
    const text = description?.trim().toLowerCase() ?? "";
    return text.startsWith(`${accountName.trim().toLowerCase()} `) && text.endsWith(" disbursement");
};

// shortcut: reads every transaction, 100 (the engine's cap) at a time; put the other accounts on the ledger entries API if this gets slow.
async function allTransactions() {
    const first = await getUserTransactions(100);
    const rest = await Promise.all(Array.from({ length: Math.max(0, Math.ceil(first.total / 100) - 1) },
        (_, i) => getUserTransactions(100, (i + 1) * 100)));
    return [first, ...rest].flatMap((page) => page.transactions);
}

export const load: PageServerLoad = async ({ params }) => {
    try {
        const [account, entries, payables, accounts, transactions] = await Promise.all([
            getAccount(params.id),
            getLedgerEntries(params.id),
            // The page still loads without deadlines if they can't be fetched.
            getPayables().catch((e) => {
                if (isRedirect(e)) throw e;
                console.error("Payables failed to load:", e);
                return [];
            }),
            // Only needed to pick where installments are paid from.
            getUserAccounts().catch((e) => {
                if (isRedirect(e)) throw e;
                console.error("Accounts failed to load:", e);
                return [];
            }),
            // Only needed to filter the ledger by the other account.
            allTransactions().catch((e) => {
                if (isRedirect(e)) throw e;
                console.error("Transactions failed to load:", e);
                return [];
            })
        ]);
        // Each ledger transaction's other accounts.
        const inLedger = new Set(entries.map((entry) => entry.transactionId));
        const otherNames = new Map<string, string>();
        const counterparts: Record<string, string[]> = {};
        for (const transaction of transactions) {
            if (!inLedger.has(transaction.id)) continue;
            for (const entry of transaction.entries) {
                if (entry.accountId === params.id) continue;
                otherNames.set(entry.accountId, entry.accountName ?? "Unknown account");
                (counterparts[transaction.id] ??= []).push(entry.accountId);
            }
        }
        const loan = account.type === "LIABILITY" ? await getLoanDetails(params.id).catch(orNull) : null;
        const assets = accounts.filter((a) => a.type === "ASSET");
        const linkedEntry = (matches: (description: string | undefined) => boolean) => entries.find((entry) => matches(entry.description) && entry.transactionId);
        const disbursementEntry = account.type === "LIABILITY" ? linkedEntry((description) => isDisbursementFor(description, account.name)) : undefined;
        const repaymentEntry = account.type === "LIABILITY" ? linkedEntry((description) => description?.toLowerCase().includes("loan installment payment") ?? false) : undefined;
        const [disbursementTransaction, repaymentTransaction] = await Promise.all([
            disbursementEntry?.transactionId ? getTransaction(disbursementEntry.transactionId).catch(orNull) : null,
            repaymentEntry?.transactionId ? getTransaction(repaymentEntry.transactionId).catch(orNull) : null
        ]);
        const assetCounterpart = (transaction: typeof disbursementTransaction) =>
            transaction?.entries.find((entry) => assets.some((asset) => asset.id === entry.accountId))?.accountId;
        const scheduledRepaymentAccount = payables.find((payable) => payable.accountId === params.id && payable.sourceAccountId && assets.some((asset) => asset.id === payable.sourceAccountId))?.sourceAccountId;
        const commonRepaymentAccount = payables.find((payable) => payable.sourceAccountId && assets.some((asset) => asset.id === payable.sourceAccountId))?.sourceAccountId;
        const soleAssetAccount = assets.length === 1 ? assets[0].id : "";
        const accountKey = account.name.toLowerCase().replace(/[^a-z0-9]/g, "");
        const equivalentName = account.type === "CREDIT_CARD" && accountKey.includes("unionbank") ? "unionbankpayroll"
            : accountKey.includes("maya") ? "mayabank"
            : accountKey.includes("uno") ? "gcash"
            : accountKey.includes("maribank") || accountKey.includes("mariloan") ? "maribank"
            : "";
        const equivalentAccountId = equivalentName ? assets.find((asset) => asset.name.toLowerCase().replace(/[^a-z0-9]/g, "").includes(equivalentName))?.id : undefined;
        const defaultPayFromId = equivalentAccountId ?? scheduledRepaymentAccount ?? assetCounterpart(repaymentTransaction) ?? commonRepaymentAccount ?? soleAssetAccount;
        const defaultDisbursedAccountId = equivalentAccountId ?? assetCounterpart(disbursementTransaction) ?? assetCounterpart(repaymentTransaction) ?? defaultPayFromId;
        const installmentKind: "MAYA" | "UNIONBANK" | "FIXED" = account.type === "CREDIT_CARD" && accountKey.includes("unionbank") ? "UNIONBANK"
            : account.type === "LIABILITY" && accountKey.includes("maya") ? "MAYA"
            : "FIXED";
        const card = accounts.find((account) => account.id === params.id && account.type === "CREDIT_CARD");

        return {
            account: card ? { ...account, creditLimit: card.creditLimit, billingDay: card.billingDay, statementShift: card.statementShift, paymentDueDays: card.paymentDueDays, dueRule: card.dueRule } : account,
            entries,
            counterparts,
            otherAccounts: [...otherNames].map(([id, name]) => ({ id, name })).sort((a, b) => a.name.localeCompare(b.name)),
            loan,
            disbursementAlreadyRecorded: account.type === "LIABILITY" && entries.some((entry) => isDisbursementFor(entry.description, account.name)),
            // This account's own deadlines (a loan's installments, a card's bills), soonest first.
            deadlines: payables.filter((p) => p.accountId === params.id && !p.onBill),
            // A card's installments already on one of those bills: shown in their plans only.
            billedInstallments: payables.filter((p) => p.accountId === params.id && p.onBill),
            // A card installment can be linked to a payment into the card that's already recorded (newest first).
            linkablePayments: account.type === "CREDIT_CARD"
                ? entries.filter((e) => e.type === "DEBIT" && e.transactionId).slice(0, 25)
                    .map((e) => ({ transactionId: e.transactionId as string, label: `${(e.createdAt ?? "").slice(0, 10)} · ${e.description ?? "Payment"} · ₱${e.amount.toFixed(2)}` }))
                : [],
            // Installments are paid from a bank or wallet.
            payFrom: accounts.filter((a) => a.type === "ASSET").map(({ id, name }) => ({ id, name })),
            feeAccounts: accounts.filter((a) => a.type === "EXPENSE").map(({ id, name }) => ({ id, name })),
            defaultPayFromId,
            defaultDisbursedAccountId,
            installmentKind
        };
    } catch (e) { if (isRedirect(e)) throw e;
        console.error(e);
        throw error(404, "Account not found");
    }
};

export const actions: Actions = {
    payInstallment: async ({ request, params }) => {
        const fields = await request.formData();
        const name = fields.get("name");
        const dueDate = fields.get("dueDate");
        const installmentNumber = fields.get("installmentNumber");
        const sourceAccountId = fields.get("sourceAccountId");
        const scheduleId = fields.get("scheduleId");
        const occurrenceId = fields.get("occurrenceId");
        const paymentAmount = fields.get("paymentAmount");
        const linkTransactionId = fields.get("linkTransactionId"); // a card payment already in the ledger
        if (typeof name !== "string" || typeof dueDate !== "string" ||
            typeof installmentNumber !== "string" || typeof sourceAccountId !== "string" || typeof scheduleId !== "string" || typeof occurrenceId !== "string") {
            return fail(400, { payError: "This installment is missing payment details. Refresh and try again." });
        }

        try {
            // Refresh Maya's accrued interest before using its ledger balance as the overpayment cap.
            const payables = await getPayables();
            const account = await getAccount(params.id);
            if (account.type !== "LIABILITY" && account.type !== "CREDIT_CARD") return fail(400, { payError: "Only loan or card installments can be paid here." });
            const oldest = payables.find((payable) => payable.accountId === params.id && payable.scheduleId === scheduleId);
            if (!oldest || oldest.name !== name || oldest.dueDate !== dueDate ||
                String(oldest.installmentNumber ?? "") !== installmentNumber ||
                oldest.sourceAccountId !== sourceAccountId || oldest.occurrenceId !== occurrenceId || !oldest.sourceAccountId || !oldest.occurrenceId) {
                return fail(409, { payError: "This is no longer the next unpaid installment in this plan. Refresh and try again." });
            }

            let amount = Number(oldest.amount);
            if (!(amount > 0 && Number.isFinite(amount))) return fail(400, { payError: "This installment has an invalid amount." });
            // Only a registered loan has details; its installments settle from the ledger. Others are marked paid by the engine.
            const registeredLoan = account.type === "LIABILITY" ? await getLoanDetails(params.id).catch(orNull) : null;
            if (paymentAmount !== null) {
                if (typeof paymentAmount !== "string" || !Number.isFinite(Number(paymentAmount))) return fail(400, { payError: "Enter a valid payment amount." });
                const requestedCents = Math.round(Number(paymentAmount) * 100);
                const dueCents = Math.round(amount * 100);
                if (registeredLoan && account.name.toLowerCase().includes("maya")) {
                    const outstandingCents = Math.round(Math.max(0, -account.balance) * 100);
                    if (requestedCents < dueCents) return fail(400, { payError: "Payment must cover at least the next installment." });
                    if (requestedCents > outstandingCents) return fail(400, { payError: "Payment cannot exceed the current outstanding loan balance." });
                    amount = requestedCents / 100;
                } else if (requestedCents !== dueCents) {
                    return fail(400, { payError: "Only a registered Maya Personal Loan can be paid ahead." });
                }
            }
            const number = oldest.installmentNumber ? ` #${oldest.installmentNumber}` : "";
            const today = new Date(Date.now() + 8 * 60 * 60 * 1000).toISOString().slice(0, 10);
            if (!registeredLoan) await payCardInstallment(oldest.occurrenceId, typeof linkTransactionId === "string" && linkTransactionId ? linkTransactionId : undefined);
            else await createTransaction({
                    description: `Loan installment payment${number}${amount > Number(oldest.amount) ? " (advance)" : ""}`, date: today,
                    entries: [{ accountId: oldest.accountId, amount, type: "DEBIT" }, { accountId: oldest.sourceAccountId, amount, type: "CREDIT" }]
                });
            return { paid: true };
        } catch (e) { if (isRedirect(e)) throw e;
            console.error("Paying loan installment failed:", e);
            return fail(400, { payError: reason(e, "Couldn't record the payment. Check that the API and engine are running.") });
        }
    },
    addInstallments: async ({ request, params }) => {
        const raw = (await request.formData()).get("schedule");
        if (typeof raw !== "string") {
            return fail(400, { error: "The schedule didn't reach the server. Try again." });
        }

        let schedule;
        try {
            schedule = JSON.parse(raw);
        } catch {
            return fail(400, { error: "The schedule didn't reach the server. Try again." });
        }

        try {
            const { disbursement, ...installmentSchedule } = schedule;
            const account = await getAccount(params.id);
            let transactionId: string | undefined;
            if (account.type === "LIABILITY") {
                const existingEntries = await getLedgerEntries(params.id);
                const alreadyRecorded = existingEntries.some((entry) => isDisbursementFor(entry.description, account.name));
                if (!alreadyRecorded && disbursement == null) return fail(400, { error: "Enter the loan disbursement details before adding its installments." });
                if (disbursement != null) {
                    const principalInput = Number(disbursement.loanAmount);
                    const receivedInput = Number(disbursement.disbursedAmount);
                    const principalCents = Math.round(principalInput * 100);
                    const receivedCents = Math.round(receivedInput * 100);
                    const principal = principalCents / 100;
                    const received = receivedCents / 100;
                    const fees = (principalCents - receivedCents) / 100;
                    const date = disbursement.date;
                    if (!Number.isFinite(principalInput) || !Number.isFinite(receivedInput) || principal <= 0 || received <= 0 || received > principal ||
                        Math.abs(principalInput * 100 - principalCents) > 0.0001 || Math.abs(receivedInput * 100 - receivedCents) > 0.0001 ||
                        typeof date !== "string" || !/^\d{4}-\d{2}-\d{2}$/.test(date) || typeof disbursement.accountId !== "string") {
                        return fail(400, { error: "Enter valid loan and disbursed amounts, destination account and disbursement date." });
                    }
                    const accounts = await getUserAccounts();
                    if (!accounts.some((a) => a.id === disbursement.accountId && a.type === "ASSET")) {
                        return fail(400, { error: "Choose one of your bank or wallet accounts for the disbursement." });
                    }
                    if (fees > 0 && !accounts.some((a) => a.id === disbursement.feeAccountId && a.type === "EXPENSE")) {
                        return fail(400, { error: "Choose an expense account for the fees deducted from the loan." });
                    }
                    const entries = [
                        { accountId: disbursement.accountId, amount: received, type: "DEBIT" as const },
                        { accountId: params.id, amount: principal, type: "CREDIT" as const },
                        ...(fees > 0 ? [{ accountId: disbursement.feeAccountId, amount: fees, type: "DEBIT" as const }] : [])
                    ];
                    const transaction = await createTransaction({
                        description: `${String(schedule.name).trim()} disbursement`, date, entries
                    });
                    transactionId = transaction.id;
                }
            } else if (disbursement != null) {
                return fail(400, { error: "Only a loan account can have a loan disbursement." });
            }
            try {
                await createInstallments({ ...installmentSchedule, accountId: params.id });
            } catch (e) {
                if (transactionId) {
                    try { await deleteTransaction(transactionId); }
                    catch { return fail(500, { error: "The disbursement transaction was recorded, but the installments could not be saved or rolled back. Remove the disbursement transaction from the ledger before trying again." }); }
                }
                throw e;
            }
            return { added: schedule.installments.length as number };
        } catch (e) { if (isRedirect(e)) throw e;
            console.error("Adding installments failed:", e);
            return fail(400, { error: reason(e) });
        }
    }
    ,updateInstallments: async ({ request, params }) => {
        const fields = await request.formData();
        const scheduleId = fields.get("scheduleId"), name = fields.get("name"), sourceAccountId = fields.get("sourceAccountId"), rows = fields.get("rows");
        if ([scheduleId,name,sourceAccountId,rows].some(v => typeof v !== "string")) return fail(400,{error:"Complete the installment plan details."});
        try {
            const installments = (rows as string).split(/\r?\n/).map((line) => line.trim()).filter(Boolean).map((line) => {
                const [dueDate, amount] = line.split(/[\t,]/).map((v) => v.trim());
                if (!/^\d{4}-\d{2}-\d{2}$/.test(dueDate ?? "") || !amount || !Number.isFinite(Number(amount))) throw new Error("Use one yyyy-mm-dd date and amount per line, separated by a comma.");
                return { dueDate, amount };
            });
            const firstInstallmentNumber=Number(fields.get("firstInstallmentNumber"));
            await updateInstallments(scheduleId as string,{name:name as string,sourceAccountId:sourceAccountId as string,accountId:params.id,firstInstallmentNumber,monthlyRatePercent:Number(fields.get("monthlyRatePercent")) || 0,installments});
            return { updated:true };
        } catch(e) { if (isRedirect(e)) throw e; return fail(400,{error:reason(e,"Couldn't update this installment plan.")}); }
    },
    deleteInstallments: async ({ request }) => {
        const id=(await request.formData()).get("scheduleId");
        if(typeof id!=="string") return fail(400,{error:"Missing installment plan."});
        try { await deleteInstallments(id); return { deleted:true }; }
        catch(e) { if (isRedirect(e)) throw e; return fail(400,{error:reason(e,"Couldn't delete this plan.")}); }
    },
    updateLoan: async ({ request, params }) => {
        const f=await request.formData();
        try {
            const loan = await getLoanDetails(params.id);
            await updateLoanDetails({accountId:params.id,name:String(f.get("name")??""),bookedOn:String(f.get("bookedOn")??""),dailyRate:loan.dailyRate,principalOn:String(f.get("principalOn")??""),principal:Number(f.get("principal"))});
            return { loanUpdated:true };
        } catch(e) { if (isRedirect(e)) throw e; return fail(400,{loanError:reason(e,"Couldn't update loan details.")}); }
    },
    updateCard: async ({ request, params }) => {
        const f = await request.formData();
        try {
            await updateCreditCard(params.id, {
                creditLimit: Number(f.get("creditLimit")), billingDay: Number(f.get("billingDay")), paymentDueDays: Number(f.get("paymentDueDays")),
                dueRule: String(f.get("dueRule") ?? ""), statementShift: String(f.get("statementShift") ?? "")
            });
            return { cardUpdated: true };
        } catch (e) { if (isRedirect(e)) throw e; return fail(400, { cardError: reason(e, "Couldn't update this card's details.") }); }
    },
    deleteLoan: async ({ params }) => {
        try { await deleteLoan(params.id); throw redirect(303,"/accounts"); }
        catch(e) { if (isRedirect(e)) throw e; return fail(400,{loanError:reason(e,"Couldn't delete this loan.")}); }
    }
};

/** The engine's reason for a rejected schedule (the API answers 400 with it), or a generic one. */
function reason(e: unknown, fallback = "Couldn't save the installments. Check that the API and engine are running."): string {
    const body = e instanceof ApiError ? (e.body as { status?: number; message?: string } | null) : null;
    return body?.status === 400 && body.message ? String(body.message).replace(/^invalid (?:schedule|transaction|request): /, "") : fallback;
}
