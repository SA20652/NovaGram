# NovaGram Badge API

Small Cloudflare Worker + D1 service for NovaGram custom profile badges.

## API

- `GET /v1/health` — health check.
- `GET /v1/badges` — public list for client synchronization.
- `GET /v1/badges/{telegramUserId}` — one badge.
- `POST /v1/admin/badges` — grant/update; JSON: `{"userId":"123","documentId":123456789,"text":"{name} • NovaGram supporter"}`.
- `DELETE /v1/admin/badges/{telegramUserId}` — revoke.

Admin writes require `Authorization: Bearer <ADMIN_TOKEN>`. The token is a server secret and must never be embedded in the APK or committed to git. The server records admin actor ID `7491528121` in its audit log; possession of the secret is what authorizes the operation.

## Deploy

1. Install Wrangler and authenticate: `npm install -g wrangler && wrangler login`.
2. From this directory create the D1 database: `wrangler d1 create novagram-badges`.
3. Put the returned database ID into `wrangler.toml`.
4. Apply schema: `wrangler d1 execute novagram-badges --remote --file=schema.sql`.
5. Generate a long random secret and set it: `wrangler secret put ADMIN_TOKEN`.
6. Deploy: `wrangler deploy`.

Keep the admin token in a password manager. Rotate it with `wrangler secret put ADMIN_TOKEN` if exposed.

## Security notes

Public endpoints expose only badge metadata needed for rendering. All mutation routes require the server-side secret, validate IDs and payloads, and write an audit record. HTTPS is provided by Cloudflare. The API does not trust a Telegram ID supplied by an Android client as proof of identity; the admin token is the authorization credential. Restrict access to the token and do not put it in source code, build configs, or APK resources.