// Chakrir Bazar Web Admin Panel
// Security: Bearer JWT token is held strictly in JS memory (never localStorage/sessionStorage).
// DOM safety: All dynamic content uses textContent and createElement (never raw innerHTML).

const session = {
  apiBaseUrl: "",
  accessToken: null,
  user: null,
  activeSection: "dashboard",
};

const el = (id) => document.getElementById(id);

function makeNode(tag, attrs = {}, text = "") {
  const node = document.createElement(tag);
  Object.entries(attrs).forEach(([k, v]) => {
    if (k === "className") node.className = v;
    else node.setAttribute(k, v);
  });
  if (text !== "") node.textContent = String(text);
  return node;
}

function showToast(msg, isError = false) {
  const toast = el("status-toast");
  toast.textContent = msg;
  toast.style.background = isError ? "#fee2e2" : "#dcfce7";
  toast.style.color = isError ? "#b91c1c" : "#166534";
  toast.classList.remove("hidden");
  setTimeout(() => toast.classList.add("hidden"), 4000);
}

async function apiFetch(path, options = {}) {
  const headers = { ...(options.headers || {}) };
  if (session.accessToken) headers["Authorization"] = `Bearer ${session.accessToken}`;
  const res = await fetch(`${session.apiBaseUrl}${path}`, { ...options, headers });
  if (!res.ok) {
    let detail = `HTTP ${res.status}`;
    try {
      const body = await res.json();
      if (body.detail) detail = body.detail;
    } catch (_) {}
    throw new Error(detail);
  }
  return res.json();
}

el("login-form").addEventListener("submit", async (evt) => {
  evt.preventDefault();
  const errBox = el("login-error");
  errBox.classList.add("hidden");
  const baseUrl = el("api-url").value.trim().replace(/\/$/, "");
  const email = el("login-email").value.trim();
  const password = el("login-password").value;

  try {
    const parsed = new URL(baseUrl);
    if (parsed.protocol !== "https:" && !["localhost", "127.0.0.1"].includes(parsed.hostname)) {
      throw new Error("Use an HTTPS URL for your deployed Render backend.");
    }
    session.apiBaseUrl = baseUrl;
    const data = await apiFetch("/api/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password }),
    });
    const allowed = ["super_admin", "admin", "moderator", "editor"];
    if (!allowed.includes(data.user.role)) {
      throw new Error("This account does not have admin privileges.");
    }
    session.accessToken = data.access_token;
    session.user = data.user;
    el("login-view").classList.add("hidden");
    el("app-shell").classList.remove("hidden");
    el("admin-badge").textContent = `${data.user.full_name} (${data.user.role})`;
    renderSection("dashboard");
  } catch (err) {
    errBox.textContent = err.message;
    errBox.classList.remove("hidden");
  }
});

el("logout-btn").addEventListener("click", () => {
  session.accessToken = null;
  session.user = null;
  el("app-shell").classList.add("hidden");
  el("login-view").classList.remove("hidden");
});

document.querySelectorAll("#sidebar-nav button").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll("#sidebar-nav button").forEach((b) => b.classList.remove("active"));
    btn.classList.add("active");
    renderSection(btn.dataset.section);
  });
});

async function renderSection(section) {
  session.activeSection = section;
  const root = el("section-root");
  root.replaceChildren();
  const titleMap = {
    dashboard: "Dashboard",
    books: "Books Management",
    "bulk-upload": "Multiple PDF Upload",
    jobs: "Job Circular Management",
    news: "News Source Review",
    users: "User Management",
    categories: "Categories",
    notifications: "Push Notifications (FCM)",
    analytics: "Analytics",
    roles: "Admin Roles",
    audit: "Audit Logs",
    storage: "Storage Settings (Cloudflare R2)",
    settings: "Application Settings",
  };
  el("section-title").textContent = titleMap[section] || section;

  try {
    if (section === "dashboard") {
      const stats = await apiFetch("/api/admin/dashboard");
      const grid = makeNode("div", { className: "kpi-grid" });
      [
        ["Total Users", stats.total_users],
        ["Total PDF Books", stats.total_books],
        ["Job Circulars", stats.total_jobs],
        ["Total Downloads", stats.total_downloads],
        ["PDF Views", stats.total_pdf_views],
        ["Pending News", stats.pending_news],
        ["Storage Used", `${(stats.storage_used_bytes / 1048576).toFixed(2)} MB`],
        ["Cloudflare R2", stats.r2_configured ? "Connected" : "Needs Env Keys"],
      ].forEach(([label, val]) => {
        const card = makeNode("div", { className: "card" });
        card.append(makeNode("div", { className: "muted tiny" }, label));
        card.append(makeNode("div", { className: "kpi-value" }, val));
        grid.append(card);
      });
      root.append(grid);
    } else if (section === "books") {
      const res = await apiFetch("/api/books?size=100");
      const card = makeNode("div", { className: "card table-wrap" });
      const table = makeNode("table");
      const head = makeNode("tr");
      ["Title", "Author", "Category", "Pages", "Size", "Actions"].forEach((h) => head.append(makeNode("th", {}, h)));
      table.append(head);
      res.items.forEach((b) => {
        const tr = makeNode("tr");
        tr.append(makeNode("td", {}, b.title));
        tr.append(makeNode("td", {}, b.author));
        tr.append(makeNode("td", {}, b.category_slug));
        tr.append(makeNode("td", {}, b.page_count));
        tr.append(makeNode("td", {}, `${Math.round(b.file_size_bytes / 1024)} KB`));
        const act = makeNode("td");
        const del = makeNode("button", { className: "btn-danger" }, "Delete");
        del.onclick = async () => {
          await apiFetch(`/api/admin/books/${b.id}`, { method: "DELETE" });
          showToast("Book deleted.");
          renderSection("books");
        };
        act.append(del);
        tr.append(act);
        table.append(tr);
      });
      card.append(table);
      root.append(card);
    } else if (section === "bulk-upload") {
      const card = makeNode("div", { className: "card" });
      card.append(makeNode("p", { className: "muted" }, "Uploads validate .pdf extension, MIME type, %PDF- magic header, max size, and SHA-256 directly before sending to private Cloudflare R2 storage."));
      const form = makeNode("form");
      form.append(makeNode("label", {}, "Category Slug"));
      const cat = makeNode("input", { value: "govt_prep", required: "true" });
      form.append(cat);
      form.append(makeNode("label", {}, "Author / Editorial"));
      const author = makeNode("input", { value: "Chakrir Bazar Editorial", required: "true" });
      form.append(author);
      form.append(makeNode("label", {}, "Select One or Multiple PDFs"));
      const fileInput = makeNode("input", { type: "file", accept: ".pdf,application/pdf", multiple: "true", required: "true" });
      form.append(fileInput);
      const submit = makeNode("button", { type: "submit", className: "btn-primary" }, "Upload PDF Batch to R2");
      form.append(submit);
      form.onsubmit = async (e) => {
        e.preventDefault();
        const fd = new FormData();
        fd.append("category_slug", cat.value.trim());
        fd.append("author", author.value.trim());
        Array.from(fileInput.files).forEach((f) => fd.append("files", f));
        const res = await apiFetch("/api/admin/books/bulk-upload", { method: "POST", body: fd });
        showToast(`Uploaded ${res.uploaded_count} PDF(s) successfully.`);
        form.reset();
      };
      card.append(form);
      root.append(card);
    } else if (section === "jobs") {
      const formCard = makeNode("div", { className: "card" });
      formCard.append(makeNode("h3", {}, "Publish New Job Circular"));
      const form = makeNode("form");
      const fields = [
        ["title", "Job Title", "text"],
        ["organization", "Organization", "text"],
        ["category_slug", "Category (government/bank/ngo/private/defence/education/healthcare/other)", "text"],
        ["published_date", "Published Date (YYYY-MM-DD)", "text"],
        ["deadline", "Application Deadline (YYYY-MM-DD)", "text"],
        ["official_url", "Official Application URL (HTTPS)", "url"],
        ["source_reference", "Source Reference", "text"],
        ["description", "Description", "text"],
        ["qualifications", "Qualifications", "text"],
        ["apply_instructions", "Apply Instructions", "text"],
      ];
      const inputs = {};
      fields.forEach(([k, label, type]) => {
        form.append(makeNode("label", {}, label));
        const i = makeNode("input", { type, required: "true" });
        inputs[k] = i;
        form.append(i);
      });
      form.append(makeNode("button", { type: "submit", className: "btn-primary" }, "Publish Circular"));
      form.onsubmit = async (e) => {
        e.preventDefault();
        const payload = {};
        Object.entries(inputs).forEach(([k, inp]) => (payload[k] = inp.value.trim()));
        await apiFetch("/api/admin/jobs", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload),
        });
        showToast("Job circular published.");
        renderSection("jobs");
      };
      formCard.append(form);
      root.append(formCard);

      const list = await apiFetch("/api/jobs?size=100");
      const listCard = makeNode("div", { className: "card table-wrap" });
      const table = makeNode("table");
      const head = makeNode("tr");
      ["Title", "Organization", "Category", "Deadline", "Actions"].forEach((h) => head.append(makeNode("th", {}, h)));
      table.append(head);
      list.items.forEach((j) => {
        const tr = makeNode("tr");
        tr.append(makeNode("td", {}, j.title));
        tr.append(makeNode("td", {}, j.organization));
        tr.append(makeNode("td", {}, j.category_slug));
        tr.append(makeNode("td", {}, j.deadline));
        const act = makeNode("td");
        const del = makeNode("button", { className: "btn-danger" }, "Delete");
        del.onclick = async () => {
          await apiFetch(`/api/admin/jobs/${j.id}`, { method: "DELETE" });
          showToast("Job circular deleted.");
          renderSection("jobs");
        };
        act.append(del);
        tr.append(act);
        table.append(tr);
      });
      listCard.append(table);
      root.append(listCard);
    } else if (section === "news") {
      const items = await apiFetch("/api/admin/news");
      const card = makeNode("div", { className: "card" });
      card.append(makeNode("h3", {}, "Manual Source URL Submission (bdgovtjob.net / bdgovt.info)"));
      const form = makeNode("form");
      const urlIn = makeNode("input", { type: "url", placeholder: "https://bdgovtjob.net/...", required: "true" });
      const headIn = makeNode("input", { placeholder: "Headline", required: "true" });
      const sumIn = makeNode("input", { placeholder: "Short attribution summary" });
      form.append(urlIn, headIn, sumIn, makeNode("button", { type: "submit", className: "btn-primary" }, "Submit for Review"));
      form.onsubmit = async (e) => {
        e.preventDefault();
        await apiFetch("/api/admin/news/manual", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ source_url: urlIn.value, headline: headIn.value, summary: sumIn.value }),
        });
        showToast("Submitted to review queue.");
        renderSection("news");
      };
      card.append(form);
      root.append(card);

      const listCard = makeNode("div", { className: "card table-wrap" });
      items.forEach((n) => {
        const row = makeNode("div", { style: "padding:10px 0;border-bottom:1px solid #e2e8f0;" });
        row.append(makeNode("strong", {}, `${n.headline} [${n.status}]`));
        row.append(makeNode("div", { className: "tiny muted" }, n.source_url));
        const actions = makeNode("div", { style: "display:flex;gap:8px;margin-top:6px;" });
        const appBtn = makeNode("button", { className: "btn-navy" }, "Approve");
        appBtn.onclick = async () => {
          await apiFetch(`/api/admin/news/${n.id}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ status: "approved" }),
          });
          showToast("Approved.");
          renderSection("news");
        };
        const rejBtn = makeNode("button", { className: "btn-danger" }, "Reject");
        rejBtn.onclick = async () => {
          await apiFetch(`/api/admin/news/${n.id}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ status: "rejected" }),
          });
          showToast("Rejected.");
          renderSection("news");
        };
        actions.append(appBtn, rejBtn);
        row.append(actions);
        listCard.append(row);
      });
      root.append(listCard);
    } else if (section === "users") {
      const users = await apiFetch("/api/admin/users");
      const card = makeNode("div", { className: "card table-wrap" });
      const table = makeNode("table");
      const head = makeNode("tr");
      ["Name", "Email", "Role", "Status", "Action"].forEach((h) => head.append(makeNode("th", {}, h)));
      table.append(head);
      users.forEach((u) => {
        const tr = makeNode("tr");
        tr.append(makeNode("td", {}, u.full_name));
        tr.append(makeNode("td", {}, u.email));
        tr.append(makeNode("td", {}, u.role));
        tr.append(makeNode("td", {}, u.is_active ? "Active" : "Suspended"));
        const td = makeNode("td");
        const toggle = makeNode("button", { className: u.is_active ? "btn-danger" : "btn-navy" }, u.is_active ? "Suspend" : "Activate");
        toggle.onclick = async () => {
          await apiFetch(`/api/admin/users/${u.id}/status`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ is_active: !u.is_active }),
          });
          showToast("User status updated.");
          renderSection("users");
        };
        td.append(toggle);
        tr.append(td);
        table.append(tr);
      });
      card.append(table);
      root.append(card);
    } else if (section === "analytics") {
      const data = await apiFetch("/api/admin/analytics");
      const c1 = makeNode("div", { className: "card" });
      c1.append(makeNode("h3", {}, "Popular PDFs"));
      data.popular_books.forEach((b) => c1.append(makeNode("div", { style: "padding:6px 0;" }, `${b.title} — ${b.views} views, ${b.downloads} downloads`)));
      const c2 = makeNode("div", { className: "card" });
      c2.append(makeNode("h3", {}, "Most Viewed Jobs"));
      data.most_viewed_jobs.forEach((j) => c2.append(makeNode("div", { style: "padding:6px 0;" }, `${j.title} — ${j.views} views`)));
      root.append(c1, c2);
    } else if (section === "audit") {
      const logs = await apiFetch("/api/admin/audit-logs");
      const card = makeNode("div", { className: "card table-wrap" });
      const table = makeNode("table");
      const head = makeNode("tr");
      ["Action", "Target", "IP", "Timestamp"].forEach((h) => head.append(makeNode("th", {}, h)));
      table.append(head);
      logs.forEach((l) => {
        const tr = makeNode("tr");
        tr.append(makeNode("td", {}, l.action));
        tr.append(makeNode("td", {}, `${l.target_type} ${l.target_id || ""}`));
        tr.append(makeNode("td", {}, l.ip_address || "-"));
        tr.append(makeNode("td", {}, l.created_at));
        table.append(tr);
      });
      card.append(table);
      root.append(card);
    } else if (section === "notifications") {
      const card = makeNode("div", { className: "card" });
      const form = makeNode("form");
      const title = makeNode("input", { placeholder: "Announcement Title", required: "true" });
      const body = makeNode("input", { placeholder: "Notification message", required: "true" });
      const topic = makeNode("select");
      ["government", "bank", "ngo", "pdfs", "deadlines", "announcements"].forEach((t) => topic.append(makeNode("option", { value: t }, t)));
      form.append(title, body, topic, makeNode("button", { type: "submit", className: "btn-primary" }, "Queue FCM Notification"));
      form.onsubmit = async (e) => {
        e.preventDefault();
        await apiFetch("/api/admin/notifications", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ title: title.value, body: body.value, topic: topic.value }),
        });
        showToast("Notification queued.");
        form.reset();
      };
      card.append(form);
      root.append(card);
    } else {
      const card = makeNode("div", { className: "card" });
      card.append(makeNode("h3", {}, titleMap[section] || section));
      card.append(makeNode("p", { className: "muted" }, "Managed via server environment variables and database seed tables (supabase/schema.sql). Secrets such as R2 keys, JWT_SECRET_KEY, and DATABASE_URL are never exposed in client UI."));
      root.append(card);
    }
  } catch (err) {
    showToast(err.message, true);
    const card = makeNode("div", { className: "card" });
    card.append(makeNode("p", { style: "color:#b91c1c;" }, `Unable to load section: ${err.message}`));
    root.append(card);
  }
}
