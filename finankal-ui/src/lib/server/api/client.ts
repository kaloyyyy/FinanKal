import { redirect } from "@sveltejs/kit";
import { getRequestEvent } from "$app/server";
import { env } from "$env/dynamic/private";

export class ApiError extends Error {
    constructor(public status: number, public body: unknown) {
        super(typeof body === "string" ? body : (body as { message?: string } | null)?.message ?? `API returned ${status}`);
    }
}

export async function api<T>(url: string, options?: RequestInit): Promise<T> {
    const headers = new Headers(options?.headers);
    headers.set("Authorization", `Bearer ${getRequestEvent().locals.accessToken}`);
    if (!(options?.body instanceof FormData) && !headers.has("Content-Type")) headers.set("Content-Type", "application/json");

    const response = await fetch(`${env.API_URL ?? "http://localhost:8080"}${url}`, { ...options, headers });

    if (!response.ok) {
        const text = await response.text();
        let body: unknown = text;
        try { body = JSON.parse(text); } catch { /* not JSON */ }
        if (response.status === 401) redirect(303, "/auth/login");
        if (response.status === 403 && (body as { error?: string } | null)?.error === "email_not_verified") redirect(303, "/auth/verify-email");
        throw new ApiError(response.status, body);
    }

    if (response.status === 204) return undefined as T;

    return response.json();
}
