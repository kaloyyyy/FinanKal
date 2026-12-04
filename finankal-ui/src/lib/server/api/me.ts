import { api } from "./client";

export type Profile = { userId: string; name: string; email: string; statementName: string };

/** GET /api/me: the signed-in user's profile; the dashboard also keys browser-side plans by userId. */
export const getProfile = () => api<Profile>(`/api/me`);

export const setStatementName = (statementName: string) =>
    api<void>(`/api/me/statement-name`, { method: "PUT", body: JSON.stringify({ statementName }) });

export const exportData = () => api<unknown>(`/api/me/export`);

export const deleteAccount = () => api<void>(`/api/me`, { method: "DELETE" });
