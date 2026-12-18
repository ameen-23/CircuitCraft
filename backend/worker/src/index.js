const json = (data, status = 200) => new Response(JSON.stringify(data), { status, headers: { "content-type": "application/json; charset=utf-8", "access-control-allow-origin": "*", "access-control-allow-methods": "GET,OPTIONS", "access-control-allow-headers": "Content-Type" } });

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") return new Response(null, { headers: { "access-control-allow-origin": "*", "access-control-allow-methods": "GET,OPTIONS", "access-control-allow-headers": "Content-Type" } });
    if (url.pathname === "/api/health") return json({ ok: true, service: "CircuitCraft API", database: Boolean(env.DB), time: new Date().toISOString() });
    if (url.pathname === "/api/projects" && request.method === "GET") {
      if (!env.DB) return json({ ok: false, error: "D1 binding DB is not configured." }, 503);
      const category = url.searchParams.get("category");
      const q = url.searchParams.get("q");
      const limit = Math.min(Math.max(Number(url.searchParams.get("limit") || 50), 1), 100);
      let sql = "SELECT id, title, category, difficulty, summary, estimated_cost_inr, cost_status, updated_at FROM projects WHERE published = 1";
      const args = [];
      if (category) { sql += " AND category = ?"; args.push(category); }
      if (q) { sql += " AND (title LIKE ? OR summary LIKE ?)"; args.push("%" + q + "%", "%" + q + "%"); }
      sql += " ORDER BY title LIMIT ?"; args.push(limit);
      const result = await env.DB.prepare(sql).bind(...args).all();
      return json({ ok: true, count: result.results.length, projects: result.results });
    }
    return json({ ok: false, error: "Not found" }, 404);
  }
};
