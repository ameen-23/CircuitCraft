# CircuitCraft API (Cloudflare Workers + D1)

## Included endpoints
- GET /api/health — confirms the Worker is running and whether D1 is bound.
- GET /api/projects — lists published projects. Optional query parameters: category, q, limit (1–100).

## Setup
1. In Cloudflare, create a D1 database named circuitcraft-db.
2. Copy wrangler.toml.example to wrangler.toml and replace the database ID with your actual D1 ID. Do not commit secrets.
3. Apply schema.sql to the D1 database using the Cloudflare dashboard SQL console or Wrangler.
4. Deploy this folder as a Worker using Wrangler, or connect the repository in Cloudflare Workers Builds.
5. Test /api/health, then /api/projects.

This is a safe read-only starter. Admin writes, login, price collection, scheduled refresh, and video validation are not enabled yet. Do not store API keys in website JavaScript or commit secrets. Prices remain unverified until sourced from a permitted retailer feed/API and checked.
