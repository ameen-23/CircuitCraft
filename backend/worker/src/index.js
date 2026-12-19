const cors = {
  "access-control-allow-origin": "*",
  "access-control-allow-methods": "GET,POST,OPTIONS",
  "access-control-allow-headers": "Content-Type",
};
const json = (data, status = 200) => new Response(JSON.stringify(data), {
  status, headers: { ...cors, "content-type": "application/json; charset=utf-8" }
});

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") return new Response(null, { headers: cors });
    if (url.pathname === "/api/health") return json({ ok: true, service: "CircuitCraft API", database: Boolean(env.DB), geminiConfigured: Boolean(env.GEMINI_API_KEY), time: new Date().toISOString() });

    if (url.pathname === "/api/price-check" && request.method === "POST") {
      if (!env.GEMINI_API_KEY) return json({ ok: false, error: "Gemini server secret is not configured." }, 503);
      let body;
      try { body = await request.json(); } catch { return json({ ok: false, error: "Send valid JSON." }, 400); }
      const title = String(body.projectTitle || "").trim().slice(0, 120);
      const components = Array.isArray(body.components) ? body.components.slice(0, 15).map(x => String(x).slice(0, 100)) : [];
      if (!title || components.length === 0) return json({ ok: false, error: "projectTitle and a components array are required." }, 400);

      const prompt = [
        "Find current online component prices in India for this electronics project.",
        "Project: " + title,
        "Components: " + components.join("; "),
        "Search the web and report only prices and availability supported by sources you found.",
        "For each item include component, seller, listed INR price, product/source URL, and whether the exact part match is certain.",
        "Do not invent prices, seller names, stock status, or links. If no reliable result is found, say price not verified.",
        "State that shipping, taxes, and checkout price can differ. Keep the answer concise and use a table."
      ].join("\n");

      let upstream;
      try {
        upstream = await fetch("https://generativelanguage.googleapis.com/v1beta/interactions", {
          method: "POST",
          headers: { "content-type": "application/json", "x-goog-api-key": env.GEMINI_API_KEY },
          body: JSON.stringify({
            model: env.GEMINI_MODEL || "gemini-3.8-flash",
            input: prompt,
            tools: [{ type: "google_search" }]
          })
        });
      } catch {
        return json({ ok: false, error: "Could not reach Gemini. Try again later." }, 502);
      }
      const result = await upstream.json().catch(() => ({}));
      if (!upstream.ok) return json({ ok: false, error: result.error?.message || "Gemini request failed." }, upstream.status);
      const textParts = [];
      const citations = [];
      for (const step of (result.steps || [])) {
        if (step.type !== "model_output") continue;
        for (const block of (step.content || [])) {
          if (block.type === "text" && block.text) textParts.push(block.text);
          for (const annotation of (block.annotations || [])) {
            if (annotation.type === "url_citation" && annotation.url) citations.push({ title: annotation.title || "", url: annotation.url });
          }
        }
      }
      return json({ ok: true, projectTitle: title, answer: textParts.join("\n"), citations, checkedAt: new Date().toISOString() });
    }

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
