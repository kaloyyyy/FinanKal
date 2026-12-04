import { exportData } from "$lib/server/api/me";
import type { RequestHandler } from "./$types";

export const GET: RequestHandler = async () =>
    new Response(JSON.stringify(await exportData()), {
        headers: { "Content-Type": "application/json", "Content-Disposition": 'attachment; filename="finankal-export.json"' }
    });
