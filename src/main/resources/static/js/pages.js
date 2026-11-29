// MediMap pages. Each page renders itself into #app and talks to the REST API.
const pages = {};

// ---------- artwork ----------
const heroArt = () => `<svg viewBox="0 0 420 340" role="img" aria-label="Pharmacy with location pin">
  <ellipse cx="210" cy="300" rx="170" ry="26" fill="#0b5a5c"/>
  <rect x="90" y="150" width="190" height="140" rx="8" fill="#e9f7f5"/><rect x="90" y="150" width="190" height="14" fill="#cfe9e5"/>
  <path d="M80 150h210l-14-44H94z" fill="#17b8a2"/>
  ${[0, 1, 2, 3, 4, 5].map((i) => `<path d="M${94 + i * 31} 106h16l-6 44h-16z" fill="${i % 2 ? "#fff" : "#0f9684"}" transform="translate(${i * 0} 0)"/>`).join("")}
  <rect x="115" y="180" width="60" height="110" rx="5" fill="#0b4a50"/><rect x="195" y="180" width="64" height="52" rx="5" fill="#9fd8d2"/>
  <text x="185" y="132" font-size="15" font-weight="800" fill="#04302b" text-anchor="middle" transform="rotate(-4 185 132)">PHARMACY</text>
  <g transform="translate(300 40)"><path d="M0 130S-52 84-52 38a52 52 0 0 1 104 0c0 46-52 92-52 92z" fill="#22c55e"/><circle cy="38" r="30" fill="#fff"/><path d="M0 22v32M-16 38h32" stroke="#16a34a" stroke-width="10" stroke-linecap="round"/></g>
  <g fill="#fff" opacity=".9"><rect x="40" y="250" width="46" height="18" rx="9" transform="rotate(-20 63 259)"/><rect x="330" y="262" width="40" height="16" rx="8" transform="rotate(15 350 270)"/></g></svg>`;
const pinArt = () => `<svg viewBox="0 0 300 300" role="img" aria-label="Location pin with plus"><circle cx="150" cy="160" r="120" fill="#0b5a5c" opacity=".55"/>
  <g transform="translate(150 40)"><path d="M0 200S-84 128-84 66a84 84 0 0 1 168 0c0 62-84 134-84 134z" fill="#22c55e"/><circle cy="66" r="48" fill="#fff"/><path d="M0 40v52M-26 66h52" stroke="#16a34a" stroke-width="14" stroke-linecap="round"/></g>
  <rect x="30" y="248" width="70" height="26" rx="13" fill="#fff" transform="rotate(-18 65 261)"/><rect x="210" y="256" width="60" height="22" rx="11" fill="#d3f3ee" transform="rotate(12 240 267)"/></svg>`;
const packArt = (name) => `<svg viewBox="0 0 200 170" width="190" role="img" aria-label="${esc(name)} pack"><rect x="30" y="20" width="110" height="120" rx="6" fill="#3b82f6"/><rect x="30" y="20" width="110" height="26" fill="#1d4ed8"/>
  <text x="85" y="86" font-size="12" font-weight="800" fill="#fff" text-anchor="middle">${esc(name.split(" ")[0])}</text><text x="85" y="102" font-size="9" fill="#dbeafe" text-anchor="middle">${esc(name.split(" ").slice(1).join(" ")) || "Tablets"}</text>
  <rect x="70" y="110" width="110" height="46" rx="6" fill="#e2e8f0"/>${[0, 1, 2, 3, 4].map((i) => `<ellipse cx="${88 + i * 20}" cy="133" rx="8" ry="11" fill="#fff" stroke="#cbd5e1"/>`).join("")}</svg>`;

// ---------- public pages ----------
pages.home = async () => {
  publicShell(`<section class="hero"><div><h1>Find Medicines &amp; Pharmacies Nearby</h1>
    <p>Locate nearby pharmacies, check medicine availability and get real-time updates.</p>
    <form id="hs" class="searchbar" role="search"><input id="hq" placeholder="Search for a medicine (e.g., Paracetamol)" aria-label="Search for a medicine"><button class="btn" aria-label="Search">${ic("search")}</button></form></div>
    <div class="art">${heroArt()}</div></section>
    <section class="features">${[["pin", "Nearby Pharmacies"], ["pill", "Medicine Availability"], ["bell", "Real-time Notifications"], ["bookmark", "Save & Track"]]
      .map(([i, t]) => `<div><span>${ic(i)}</span>${t}</div>`).join("")}</section>`);
  $("hs").onsubmit = (e) => { e.preventDefault(); const q = $("hq").value.trim(); go("search", q ? "q=" + enc(q) : ""); };
};

const authPage = (title, sub, fields, btn, foot, onSubmit) => {
  publicShell(`<div class="auth"><div class="art">${pinArt()}</div><div class="card"><h2>${title}</h2><p class="sub">${sub}</p>
    <form id="af" novalidate>${fields}<p class="err" id="err" role="alert"></p><button class="btn wide">${btn}</button></form>${foot}</div></div>`);
  $("af").onsubmit = async (e) => {
    e.preventDefault(); $("err").textContent = "";
    try { await onSubmit(Object.fromEntries(new FormData(e.target))); } catch (err) { $("err").textContent = err.message; }
  };
};
const field = (icon, name, ph, type = "text", extra = "") =>
  `<label class="field">${ic(icon)}<input name="${name}" type="${type}" placeholder="${ph}" aria-label="${ph}" autocomplete="${name === "email" ? "email" : type === "password" ? "current-password" : "name"}" ${extra}>${type === "password" && name === "password" ? `<button type="button" class="eye" aria-label="Show password">${ic("eye")}</button>` : ""}</label>`;
const afterAuth = (s) => {
  startSession(s);
  const next = Q().get("next");
  go(next && ACCESS[next] ? next : HOME[s.user.role], next && Q().get("q") ? "q=" + enc(Q().get("q")) : "");
};

pages.login = async () => {
  authPage("Welcome Back 👋", "Login to your MediMap account", field("mail", "email", "Enter email", "email") + field("lock", "password", "Enter password", "password"), "Login",
    `<p class="center">Don’t have an account? <a ${lnk("register")}>Register</a></p>
     <div class="hint"><b>Demo accounts</b><br>User: user@medimap.com / User@123<br>Pharmacy: owner@medimap.com / Owner@123<br>Admin: admin@medimap.com / Admin@123</div>`,
    async (d) => { if (!d.email || !d.password) throw new Error("Enter your email and password."); afterAuth(await post("/auth/login", d)); });
  document.querySelector(".eye").onclick = () => { const i = document.querySelector("[name=password]"); i.type = i.type === "password" ? "text" : "password"; };
};

pages.register = async () => {
  authPage("Create Your Account", "Join MediMap to find medicines nearby", "", "Register",
    `<p class="center">Already have an account? <a ${lnk("login")}>Login</a></p>`, async () => {});
  $("af").innerHTML = field("user", "fullName", "Full Name") + field("mail", "email", "Email Address", "email") +
    `<label class="field">${ic("lock")}<input name="password" type="password" placeholder="Password (min 6 characters)" aria-label="Password" autocomplete="new-password"></label>
     <label class="field">${ic("lock")}<input name="confirm" type="password" placeholder="Confirm Password" aria-label="Confirm Password" autocomplete="new-password"></label>
     <p class="err" id="err" role="alert"></p><button class="btn wide">Register</button>`;
  $("af").onsubmit = async (e) => {
    e.preventDefault(); $("err").textContent = "";
    const d = Object.fromEntries(new FormData(e.target));
    try {
      if (!d.fullName.trim() || !d.email.trim()) throw new Error("Enter your name and email.");
      if (d.password.length < 6) throw new Error("Password must be at least 6 characters.");
      if (d.password !== d.confirm) throw new Error("Passwords don’t match.");
      afterAuth(await post("/auth/register", { fullName: d.fullName, email: d.email, password: d.password }));
    } catch (err) { $("err").textContent = err.message; }
  };
};

// ---------- user pages ----------
pages.dashboard = async () => {
  const l = getLoc();
  const [d, near] = await Promise.all([api("/me/dashboard"), api(`/pharmacies/nearby?lat=${l.lat}&lng=${l.lng}&radiusKm=5`)]);
  shell("dashboard", `<h2>Welcome, ${esc(d.fullName)} 👋</h2><p class="sub">Find medicines, check availability and explore nearby pharmacies.</p>
    <div class="stats">${stat("pill", d.searches, "Medicine Searches")}${stat("pin", near.length, "Nearby Pharmacies")}${stat("bell", d.unread, "New Notifications", "amber")}</div>
    <h3>Quick Actions</h3><div class="quick">
      <a ${lnk("search")}>${ic("search")}Search Medicine</a><a ${lnk("nearby")}>${ic("pin")}Find Nearby</a><a ${lnk("notifications")}>${ic("bell")}View Notifications</a></div>`);
};

pages.search = async () => {
  const q = (Q().get("q") || "").trim();
  const rows = await api("/medicines/search?name=" + enc(q));
  shell("search", `<h2>Search Medicine</h2><p class="sub">Find any medicine and check its availability across nearby pharmacies.</p>
    <form id="sf" class="searchbar" role="search" style="max-width:none">${ic("search")}<input id="q" value="${esc(q)}" placeholder="Search for a medicine (e.g., Paracetamol)" aria-label="Search for a medicine"><button class="btn">Search</button></form>
    <h3>Search Results (${rows.length})</h3>
    ${rows.length ? `<ul class="rows">${rows.map((m) => `<li><span class="ico">${ic("pill")}</span>
      <div class="grow"><b>${esc(m.name)}</b><small>${esc(m.uses || m.category || "")}</small></div>
      <span class="badge ${m.available ? "" : "bad"}">${m.available ? "Available" : "Out of Stock"}</span>
      <span class="price">${money(m.minPrice)}</span><a class="btn sm" ${lnk("medicine-details", "id=" + m.id)}>View Details</a></li>`).join("")}</ul>`
      : emptyBox("No medicines match “" + q + "”", "Check the spelling or try a shorter name, such as “para”.")}`);
  $("sf").onsubmit = (e) => { e.preventDefault(); go("search", "q=" + enc($("q").value.trim())); };
};

pages["medicine-details"] = async () => {
  const id = Q().get("id");
  if (!id) return go("search");
  const [m, saved] = await Promise.all([api("/medicines/" + id), api("/me/saved")]);
  let isSaved = saved.includes(m.id);
  const fact = (i, t, v) => v ? `<div>${ic(i)}<span><small>${t}</small>${esc(v)}</span></div>` : "";
  shell("search", `<a class="back" ${lnk("search")}>← Back to Search</a>
    <div class="detail"><div class="pack">${packArt(m.name)}</div><div><h2>${esc(m.name)}</h2><p class="sub" style="margin-bottom:.6rem">${esc(m.category || "")}</p>
      <div><span class="badge ${m.available ? "" : "bad"}">${m.available ? "Available" : "Out of Stock"}</span>
        <b style="font-size:1.4rem;margin-left:.6rem">${m.available ? "from " + money(m.minPrice) : "₹ --"}</b>${m.available ? ` <small class="sub">at ${m.pharmacyCount} pharmac${m.pharmacyCount === 1 ? "y" : "ies"}</small>` : ""}</div>
      <div class="facts">${fact("flask", "Composition", m.composition)}${fact("info", "Uses", m.uses)}${fact("clock", "Dosage", m.dosage)}</div>
      <div class="actions"><a class="btn" ${lnk("nearby", "medicine=" + enc(m.name))}>${ic("pin")}Check Nearby Pharmacies</a><button class="btn ghost" id="sv"></button></div></div></div>`);
  const paint = () => { $("sv").innerHTML = ic("bookmark") + (isSaved ? "Saved to My List" : "Add to My List"); };
  paint();
  $("sv").onclick = async () => {
    try { await api("/me/saved/" + m.id, { method: isSaved ? "DELETE" : "POST" }); isSaved = !isSaved; paint(); toast(isSaved ? "Added to your list" : "Removed from your list"); }
    catch (e) { toast(e.message); }
  };
};

const mapSvg = (rows, loc, radius) => {
  const W = 400, H = 360, cx = W / 2, cy = H / 2, R = 150, kx = 111.32 * Math.cos(loc.lat * Math.PI / 180), ky = 110.57;
  const pts = rows.map((r) => {
    const dx = ((r.longitude - loc.lng) * kx) / radius * R, dy = -((r.latitude - loc.lat) * ky) / radius * R;
    return `<g transform="translate(${Math.max(18, Math.min(W - 18, cx + dx)).toFixed(1)} ${Math.max(34, Math.min(H - 12, cy + dy)).toFixed(1)})"><title>${esc(r.pharmacyName || r.name)}</title>
      <path d="M0 0c-9-10-12-15-12-21a12 12 0 0 1 24 0c0 6-3 11-12 21z" fill="#16a34a" stroke="#fff" stroke-width="1.5"/><path d="M-4-21h8M0-25v8" stroke="#fff" stroke-width="2.5" stroke-linecap="round"/></g>`;
  }).join("");
  return `<svg viewBox="0 0 ${W} ${H}" role="img" aria-label="Map of pharmacies around your location"><rect width="${W}" height="${H}" fill="#e3f0e6"/>
    <g stroke="#fff" stroke-width="9" fill="none" stroke-linecap="round"><path d="M0 90L400 60M0 250l400 36M110 0l40 360M290 0l-30 360"/></g>
    <g stroke="#f4d58a" stroke-width="5" fill="none"><path d="M0 170l400-20M40 0l300 360"/></g>
    <circle cx="${cx}" cy="${cy}" r="${R}" fill="rgba(59,130,246,.07)" stroke="#3b82f6" stroke-dasharray="5 5"/><circle cx="${cx}" cy="${cy}" r="${R / 2}" fill="none" stroke="#3b82f6" stroke-opacity=".3" stroke-dasharray="3 5"/>
    ${pts}<circle cx="${cx}" cy="${cy}" r="14" fill="#3b82f6" opacity=".25"/><circle cx="${cx}" cy="${cy}" r="7" fill="#2563eb" stroke="#fff" stroke-width="3"/>
    <rect x="${cx - 44}" y="${cy + 16}" width="88" height="20" rx="10" fill="#fff"/><text x="${cx}" y="${cy + 30}" font-size="11" font-weight="700" fill="#0c2a2f" text-anchor="middle">Your Location</text>
    <text x="${W - 8}" y="${H - 8}" font-size="10" fill="#4b6b6e" text-anchor="end">Circle = ${radius} km</text></svg>`;
};

pages.nearby = async () => {
  const med = Q().get("medicine") || "";
  let loc = getLoc(), radius = 5;
  shell("nearby", `<h2>${med ? "Pharmacies with " + esc(med) : "Nearby Pharmacies"}</h2><p class="sub">${med ? "In stock near you, nearest first." : "Find pharmacies near your current location."}</p>
    <div class="controls"><select id="rad" aria-label="Search radius">${[2, 5, 10, 25].map((k) => `<option value="${k}" ${k === 5 ? "selected" : ""}>${k} km</option>`).join("")}</select>
      <button class="btn ghost sm" id="loc">${ic("pin")}Use my location</button><span class="sub" id="ll" style="margin:0"></span></div>
    <div class="split"><ul class="rows" id="pl"></ul><div class="map" id="map"></div></div>`);
  const draw = async () => {
    $("ll").textContent = loc.label;
    const q = `lat=${loc.lat}&lng=${loc.lng}&radiusKm=${radius}`;
    const rows = med ? await api(`/medicines/availability?name=${enc(med)}&${q}`) : await api(`/pharmacies/nearby?${q}`);
    $("pl").innerHTML = rows.length ? rows.map((r) => `<li><a class="pl" target="_blank" rel="noopener" href="https://www.google.com/maps/dir/?api=1&destination=${r.latitude},${r.longitude}">
      <span class="ico">${ic("pin")}</span><span class="grow"><b>${esc(r.pharmacyName || r.name)}</b><small>${r.distanceKm} km • ${esc(r.openHours || "Hours not listed")}${r.quantity != null ? " • " + r.quantity + " units, " + money(r.price) : ""}</small></span>${ic("chev")}</a></li>`).join("")
      : `<li style="display:block">${emptyBox("No pharmacies within " + radius + " km", "Try a wider radius.")}</li>`;
    $("map").innerHTML = mapSvg(rows, loc, radius);
  };
  $("rad").onchange = (e) => { radius = +e.target.value; draw().catch((x) => toast(x.message)); };
  $("loc").onclick = () => {
    if (!navigator.geolocation) return toast("Your browser doesn’t support location.");
    navigator.geolocation.getCurrentPosition((p) => {
      loc = { lat: p.coords.latitude, lng: p.coords.longitude, label: `Your device: ${p.coords.latitude.toFixed(4)}, ${p.coords.longitude.toFixed(4)}` };
      setLoc(loc); draw().catch((x) => toast(x.message));
    }, () => toast("Location blocked. Allow location access to search near you."), { timeout: 8000 });
  };
  await draw();
};

pages.notifications = async () => {
  const list = await api("/notifications");
  const icons = { SUCCESS: "check", WARN: "bell", PROMO: "tag" };
  shell("notifications", `<h2>Notifications</h2><p class="sub">Stay updated about medicines, availability and offers.</p>
    ${list.length ? `<ul class="rows">${list.map((n) => `<li class="note ${esc(n.type)} ${n.seen ? "" : "new"}"><span class="ico">${ic(icons[n.type] || "bell")}</span><span>${esc(n.message)}</span><time>${ago(n.createdAt)}</time></li>`).join("")}</ul>`
      : emptyBox("You’re all caught up", "Save a medicine to get told the moment a pharmacy has it.")}`);
  api("/notifications/read-all", { method: "POST" }).catch(() => {});
};

// ---------- pharmacy owner ----------
pages["pharmacy-dashboard"] = async () => {
  const d = await api("/owner/dashboard");
  const chip = (q) => `<span class="badge ${q === 0 ? "bad" : q < LOW ? "warn" : ""}">${q === 0 ? "Out" : q}</span>`;
  shell("pharmacy-dashboard", `<div class="head"><div style="display:flex;gap:.8rem;align-items:center"><span class="ico stat"><i>${ic("store")}</i></span>
      <div><h2>${esc(d.pharmacy.name)}</h2><small class="sub">${esc(d.pharmacy.address)}</small></div></div><span class="badge">${esc(d.pharmacy.openHours || "Open")}</span></div>
    <div class="stats">${stat("pill", d.total, "Total Medicines")}${stat("check", d.inStock, "In Stock")}${stat("warn", d.lowStock, "Low Stock", "amber")}${stat("box", d.outOfStock, "Out of Stock", "red")}</div>
    <div class="head" style="margin-top:1.5rem"><h3 style="margin:0">Recent Inventory</h3><button class="btn sm" id="add">${ic("plus")}Add Medicine</button></div>
    <div class="scroll"><table class="tbl"><thead><tr><th>Medicine</th><th>Stock</th><th>Price</th><th></th></tr></thead><tbody>
    ${d.inventory.map((r) => `<tr><td>${esc(r.name)}</td><td>${chip(r.quantity)}</td><td>${money(r.price)}</td><td><button class="btn sm ghost" style="color:var(--accent-d)" data-edit="${r.medicineId}">Update</button></td></tr>`).join("")}</tbody></table></div>`);
  const form = (r) => modal(`<h3>${r ? "Update stock" : "Add medicine"}</h3>
    <label class="field"><input name="name" placeholder="Medicine name" aria-label="Medicine name" required value="${esc(r?.name)}" ${r ? "readonly" : ""}></label>
    <label class="field"><input name="quantity" type="number" min="0" placeholder="Units in stock" aria-label="Units in stock" required value="${r ? r.quantity : ""}"></label>
    <label class="field"><input name="price" type="number" min="0" step="0.01" placeholder="Price (₹)" aria-label="Price" required value="${r ? r.price : ""}"></label>
    ${r ? "" : `<label class="field"><input name="uses" placeholder="What it treats (optional)" aria-label="Uses"></label>`}
    <div class="actions"><button type="button" class="btn ghost" data-close="1">Cancel</button><button class="btn">${r ? "Save changes" : "Add medicine"}</button></div>`,
    async (v, close) => {
      try { await post("/owner/inventory", { name: v.name, quantity: +v.quantity, price: +v.price, uses: v.uses }); close(); toast("Inventory saved"); pages["pharmacy-dashboard"](); }
      catch (e) { toast(e.message); }
    });
  $("add").onclick = () => form(null);
  document.querySelectorAll("[data-edit]").forEach((b) => (b.onclick = () => form(d.inventory.find((x) => x.medicineId == b.dataset.edit))));
};

// ---------- admin ----------
pages["admin-dashboard"] = async () => {
  const [s, pending] = await Promise.all([api("/admin/stats"), api("/admin/pending")]);
  const g = s.growth, max = Math.max(4, Math.ceil((Math.max(...g.map((x) => x.users)) * 1.1) / 4) * 4);
  const X = (i) => 36 + (i * 300) / (g.length - 1), Y = (v) => 150 - (v / max) * 130;
  const line = g.map((x, i) => `${i ? "L" : "M"}${X(i).toFixed(1)} ${Y(x.users).toFixed(1)}`).join("");
  const chart = `<svg class="chart" viewBox="0 0 360 180" role="img" aria-label="User growth over the last six months">
    ${[0, 1, 2, 3, 4].map((k) => { const v = (max * k) / 4; return `<line x1="30" x2="350" y1="${Y(v)}" y2="${Y(v)}" stroke="var(--line)"/><text x="26" y="${Y(v) + 3}" text-anchor="end">${v}</text>`; }).join("")}
    <path d="${line}L${X(g.length - 1)} 150L${X(0)} 150Z" fill="rgba(23,184,162,.2)"/><path d="${line}" fill="none" stroke="#17b8a2" stroke-width="2.5"/>
    ${g.map((x, i) => `<circle cx="${X(i)}" cy="${Y(x.users)}" r="3" fill="#17b8a2"/><text x="${X(i)}" y="168" text-anchor="middle">${x.month}</text>`).join("")}</svg>`;
  const a = s.availability, tot = a.inStock + a.low + a.out || 1, pc = (n) => Math.round((n * 100) / tot);
  const p1 = (a.inStock / tot) * 100, p2 = p1 + (a.low / tot) * 100;
  shell("admin-dashboard", `<h2>Admin Dashboard</h2><p class="sub">Platform activity at a glance.</p>
    <div class="stats">${stat("users", s.users.toLocaleString(), "Total Users")}${stat("store", s.pharmacies, "Pharmacies")}${stat("pill", s.medicines, "Medicines")}${stat("clock", s.pending, "Pending Approvals", "amber")}</div>
    <div class="cols"><div class="panelbox"><h3>User Growth</h3>${chart}</div>
      <div class="panelbox"><h3>Medicine Availability</h3><div class="donut"><div class="ring" style="background:conic-gradient(#22c55e 0 ${p1}%,#f59e0b ${p1}% ${p2}%,#ef4444 ${p2}% 100%)"><div><span>${tot.toLocaleString()}<small>Total</small></span></div></div>
      <div class="legend"><span><i style="background:#22c55e"></i>In Stock (${pc(a.inStock)}%)</span><span><i style="background:#f59e0b"></i>Low Stock (${pc(a.low)}%)</span><span><i style="background:#ef4444"></i>Out of Stock (${pc(a.out)}%)</span></div></div></div></div>
    <h3>Pending pharmacy approvals</h3>
    ${pending.length ? `<ul class="rows">${pending.map((p) => `<li><span class="ico">${ic("store")}</span><div class="grow"><b>${esc(p.name)}</b><small>${esc(p.address)}</small></div><button class="btn sm" data-ap="${p.id}">Approve</button></li>`).join("")}</ul>`
      : emptyBox("No pharmacies waiting", "New pharmacy requests will appear here.")}`);
  document.querySelectorAll("[data-ap]").forEach((b) => (b.onclick = async () => {
    try { await post("/admin/pharmacies/" + b.dataset.ap + "/approve"); toast("Pharmacy approved"); pages["admin-dashboard"](); } catch (e) { toast(e.message); }
  }));
};
