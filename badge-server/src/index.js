const ADMIN_TELEGRAM_ID = "7491528121";
const JSON_HEADERS = { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" };

function response(data, status = 200) {
  return new Response(JSON.stringify(data), { status, headers: JSON_HEADERS });
}

function constantTimeEqual(a, b) {
  if (typeof a !== "string" || typeof b !== "string" || a.length !== b.length) return false;
  let mismatch = 0;
  for (let i = 0; i < a.length; i++) mismatch |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return mismatch === 0;
}

function authorized(request, env) {
  const header = request.headers.get("authorization") || "";
  const token = header.startsWith("Bearer ") ? header.slice(7) : "";
  return Boolean(env.ADMIN_TOKEN) && constantTimeEqual(token, env.ADMIN_TOKEN);
}

async function readJson(request) {
  try { return await request.json(); } catch (_) { return null; }
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: {
        "access-control-allow-origin": "*",
        "access-control-allow-methods": "GET, POST, DELETE, OPTIONS",
        "access-control-allow-headers": "authorization, content-type",
        "access-control-max-age": "86400"
      }});
    }

    if (url.pathname === "/v1/health" && request.method === "GET") {
      return response({ ok: true, service: "novagram-badges", version: 1 });
    }

    if (url.pathname === "/v1/badges" && request.method === "GET") {
      const { results } = await env.DB.prepare(
        "SELECT user_id AS userId, document_id AS documentId, text, updated_at AS updatedAt FROM badges ORDER BY updated_at DESC"
      ).all();
      return response({ badges: results || [] });
    }

    const match = url.pathname.match(/^\/v1\/badges\/(\d+)$/);
    if (match && request.method === "GET") {
      const row = await env.DB.prepare(
        "SELECT user_id AS userId, document_id AS documentId, text, updated_at AS updatedAt FROM badges WHERE user_id = ?"
      ).bind(match[1]).first();
      return row ? response(row) : response({ badge: null }, 404);
    }

    if (!url.pathname.startsWith("/v1/admin/")) return response({ error: "not_found" }, 404);
    if (!authorized(request, env)) return response({ error: "unauthorized" }, 401);

    if (url.pathname === "/v1/admin/badges" && request.method === "POST") {
      const body = await readJson(request);
      const userId = String(body?.userId ?? "");
      const documentId = Number(body?.documentId);
      const text = body?.text == null || body.text === "" ? null : String(body.text).trim();
      if (!/^\d{1,20}$/.test(userId) || !Number.isSafeInteger(documentId) || documentId <= 0 ||
          (text !== null && (text.length > 120 || /[\u0000-\u001f]/.test(text)))) {
        return response({ error: "invalid_payload" }, 400);
      }
      const now = new Date().toISOString();
      await env.DB.prepare(
        "INSERT INTO badges (user_id, document_id, text, updated_at, updated_by) VALUES (?, ?, ?, ?, ?) " +
        "ON CONFLICT(user_id) DO UPDATE SET document_id=excluded.document_id, text=excluded.text, updated_at=excluded.updated_at, updated_by=excluded.updated_by"
      ).bind(userId, documentId, text, now, ADMIN_TELEGRAM_ID).run();
      await env.DB.prepare(
        "INSERT INTO badge_audit (user_id, action, document_id, text, actor_id, created_at) VALUES (?, 'grant_or_update', ?, ?, ?, ?)"
      ).bind(userId, documentId, text, ADMIN_TELEGRAM_ID, now).run();
      return response({ ok: true, userId, documentId, text, updatedAt: now });
    }

    const revoke = url.pathname.match(/^\/v1\/admin\/badges\/(\d+)$/);
    if (revoke && request.method === "DELETE") {
      const userId = revoke[1];
      const current = await env.DB.prepare("SELECT document_id, text FROM badges WHERE user_id = ?").bind(userId).first();
      if (!current) return response({ error: "badge_not_found" }, 404);
      const now = new Date().toISOString();
      await env.DB.prepare("DELETE FROM badges WHERE user_id = ?").bind(userId).run();
      await env.DB.prepare(
        "INSERT INTO badge_audit (user_id, action, document_id, text, actor_id, created_at) VALUES (?, 'revoke', ?, ?, ?, ?)"
      ).bind(userId, current.document_id, current.text, ADMIN_TELEGRAM_ID, now).run();
      return response({ ok: true, userId, revokedAt: now });
    }

    return response({ error: "not_found" }, 404);
  }
};