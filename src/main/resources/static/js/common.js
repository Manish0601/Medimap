// MediMap frontend core: API client, session, navigation, shared UI helpers
const DEMO = !!window.MEDIMAP_DEMO;
const API = "/api";
const LOW = 20;                                   // under this many units = low stock
const ROOT = () => document.getElementById("app");
const $ = (id) => document.getElementById(id);
const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
const enc = encodeURIComponent;

// ---- storage (falls back to memory if the browser blocks it) ----
const mem = {};
const store = {
  get(k) { try { return localStorage.getItem(k); } catch (e) { return mem[k] ?? null; } },
  set(k, v) { try { localStorage.setItem(k, v); } catch (e) { mem[k] = v; } },
  del(k) { try { localStorage.removeItem(k); } catch (e) { delete mem[k]; } },
};
const user = () => { try { return JSON.parse(store.get("mm_user")); } catch (e) { return null; } };
const HOME = { USER: "dashboard", PHARMACY: "pharmacy-dashboard", ADMIN: "admin-dashboard" };
const FILES = { home: "index" };

// ---- location (default: MG Road, Bengaluru) ----
const DEFAULT_LOC = { lat: 12.9756, lng: 77.6068, label: "MG Road, Bengaluru (default)" };
const getLoc = () => { try { return JSON.parse(store.get("mm_loc")) || DEFAULT_LOC; } catch (e) { return DEFAULT_LOC; } };
const setLoc = (l) => store.set("mm_loc", JSON.stringify(l));

// ---- navigation: real pages in the app, hash routes in the single-file demo ----
let PARAMS = new URLSearchParams(DEMO ? "" : location.search);
const Q = () => PARAMS;
const href = (page, qs) => DEMO ? "#" + page : (FILES[page] || page) + ".html" + (qs ? "?" + qs : "");
const lnk = (page, qs) => `href="${href(page, qs)}" data-go="${page}" data-q="${esc(qs || "")}"`;
function go(page, qs) {
  if (!DEMO) { location.href = href(page, qs); return; }
  PARAMS = new URLSearchParams(qs || "");
  if (location.hash === "#" + page) boot(page); else location.hash = page;
}
if (DEMO) document.addEventListener("click", (e) => {
  const a = e.target.closest("[data-go]");
  if (a) { e.preventDefault(); go(a.dataset.go, a.dataset.q); }
});

// ---- API ----
async function api(path, opt = {}) {
  const headers = { "Content-Type": "application/json" };
  const t = store.get("mm_token");
  if (t) headers.Authorization = "Bearer " + t;
  const res = await fetch(API + path, { ...opt, headers });
  if (!res.ok) {
    let msg = "Request failed (" + res.status + ")";
    try { msg = (await res.json()).message || msg; } catch (e) { /* keep default */ }
    if (res.status === 401 && t && !path.startsWith("/auth/")) { logout(); }
    throw new Error(msg);
  }
  return res.status === 204 ? null : res.json();
}
const post = (path, body) => api(path, { method: "POST", body: JSON.stringify(body || {}) });
function startSession(s) { store.set("mm_token", s.token); store.set("mm_user", JSON.stringify(s.user)); }
function logout() { store.del("mm_token"); store.del("mm_user"); go("home"); }

function toast(text) {
  let t = $("toast");
  if (!t) { t = document.createElement("div"); t.id = "toast"; t.setAttribute("role", "status"); document.body.appendChild(t); }
  t.textContent = text; t.classList.add("show");
  clearTimeout(toast.timer); toast.timer = setTimeout(() => t.classList.remove("show"), 3200);
}

// ---- icons ----
const PATHS = {
  home: '<path d="M3 11l9-8 9 8v10a1 1 0 0 1-1 1h-5v-7H9v7H4a1 1 0 0 1-1-1z"/>',
  search: '<circle cx="11" cy="11" r="7"/><path d="M21 21l-4.3-4.3"/>',
  pin: '<path d="M12 22s7-6.2 7-12a7 7 0 1 0-14 0c0 5.8 7 12 7 12z"/><circle cx="12" cy="10" r="2.5"/>',
  bell: '<path d="M18 8a6 6 0 1 0-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 0 1-3.4 0"/>',
  user: '<circle cx="12" cy="8" r="4"/><path d="M4 21a8 8 0 0 1 16 0"/>',
  users: '<circle cx="9" cy="8" r="3.5"/><path d="M2 21a7 7 0 0 1 14 0"/><circle cx="17" cy="9" r="2.5"/><path d="M18 14a6 6 0 0 1 4 6"/>',
  logout: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><path d="M16 17l5-5-5-5M21 12H9"/>',
  pill: '<path d="M10.5 20.5a5 5 0 0 1-7-7l10-10a5 5 0 0 1 7 7z"/><path d="M8.5 8.5l7 7"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  box: '<path d="M21 8l-9-5-9 5v8l9 5 9-5z"/><path d="M3 8l9 5 9-5M12 13v8"/>',
  store: '<path d="M4 9l1-5h14l1 5"/><path d="M4 9a2.5 2.5 0 0 0 5 0 2.5 2.5 0 0 0 5 0 2.5 2.5 0 0 0 5 0M5 12v9h14v-9"/>',
  check: '<path d="M5 13l4 4L19 7"/>',
  warn: '<path d="M12 3L2 21h20z"/><path d="M12 10v5M12 18h.01"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
  tag: '<path d="M20 12l-8 8-9-9V3h8z"/><circle cx="7.5" cy="7.5" r="1.5"/>',
  bookmark: '<path d="M6 3h12v18l-6-4-6 4z"/>',
  eye: '<path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>',
  mail: '<rect x="3" y="5" width="18" height="14" rx="2"/><path d="M3 7l9 6 9-6"/>',
  lock: '<rect x="5" y="11" width="14" height="10" rx="2"/><path d="M8 11V8a4 4 0 0 1 8 0v3"/>',
  chev: '<path d="M9 6l6 6-6 6"/>',
  flask: '<path d="M9 3h6M10 3v6L4 20a1 1 0 0 0 1 1h14a1 1 0 0 0 1-1l-6-11V3"/>',
  info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v5M12 8h.01"/>',
};
const ic = (n) => `<svg class="ic" viewBox="0 0 24 24" aria-hidden="true">${PATHS[n] || ""}</svg>`;
const logo = (to) => `<a class="logo" ${lnk(to || "home")}><svg viewBox="0 0 32 32" aria-hidden="true"><path d="M16 31S4 21 4 12a12 12 0 0 1 24 0c0 9-12 19-12 19z"/><path d="M16 7v10M11 12h10" stroke="#04302b" stroke-width="3.2" stroke-linecap="round"/></svg><span>medi<b>map</b></span></a>`;

// ---- layout shells ----
const NAV = {
  USER: [["dashboard", "Dashboard", "home"], ["search", "Search Medicine", "search"], ["nearby", "Nearby Pharmacies", "pin"], ["notifications", "Notifications", "bell"]],
  PHARMACY: [["pharmacy-dashboard", "Pharmacy Dashboard", "home"], ["notifications", "Notifications", "bell"]],
  ADMIN: [["admin-dashboard", "Admin Dashboard", "home"], ["notifications", "Notifications", "bell"]],
};
function shell(active, inner) {
  const u = user();
  ROOT().innerHTML = `<div class="frame"><aside class="side">${logo(HOME[u.role])}<nav>${NAV[u.role].map(([p, l, i]) =>
    `<a class="item ${p === active ? "on" : ""}" ${lnk(p)}>${ic(i)}<span>${l}</span></a>`).join("")}</nav>
    <button class="item out" id="logout">${ic("logout")}<span>Logout</span></button></aside><main class="main">${inner}</main></div>`;
  $("logout").onclick = logout;
}
function publicShell(inner) {
  const u = user();
  ROOT().innerHTML = `<div class="wrap"><header class="top">${logo()}<nav>
    <a ${lnk("home")}>Home</a><a ${lnk("search")}>Search</a><a ${lnk("nearby")}>Nearby</a>
    ${u ? `<a class="btn" ${lnk(HOME[u.role])}>Dashboard</a>` : `<a class="btn ghost sm" ${lnk("login")}>Login</a><a class="btn sm" ${lnk("register")}>Register</a>`}
    </nav></header>${inner}</div>`;
}
function modal(html, onSubmit) {
  const m = document.createElement("div");
  m.className = "modal";
  m.innerHTML = `<form>${html}</form>`;
  document.body.appendChild(m);
  const close = () => m.remove();
  m.addEventListener("click", (e) => { if (e.target === m || e.target.dataset.close) close(); });
  m.querySelector("form").addEventListener("submit", async (e) => { e.preventDefault(); await onSubmit(Object.fromEntries(new FormData(e.target)), close); });
  const first = m.querySelector("input:not([readonly])"); if (first) first.focus();
  return m;
}
const stat = (icon, value, label, tone) => `<div class="stat ${tone || ""}"><i>${ic(icon)}</i><div><b>${esc(value)}</b><small>${esc(label)}</small></div></div>`;
const emptyBox = (title, text) => `<div class="empty"><b>${esc(title)}</b>${esc(text)}</div>`;
const money = (p) => (p == null ? "₹ --" : "₹ " + +p);
function ago(iso) {
  const s = Math.max(0, (Date.now() - new Date(iso).getTime()) / 1000);
  if (s < 3600) return Math.max(1, Math.round(s / 60)) + " min ago";
  if (s < 86400) return Math.round(s / 3600) + " hours ago";
  return Math.round(s / 86400) + " day" + (s >= 172800 ? "s" : "") + " ago";
}

// ---- page lifecycle ----
const ACCESS = { dashboard: "USER", search: "USER", nearby: "USER", "medicine-details": "USER", "pharmacy-dashboard": "PHARMACY", "admin-dashboard": "ADMIN", notifications: "*" };
async function boot(name) {
  const need = ACCESS[name], u = user();
  if (need) {
    if (!u) return go("login", "next=" + name + (Q().get("q") ? "&q=" + enc(Q().get("q")) : ""));
    if (need !== "*" && u.role !== need) return go(HOME[u.role]);
  } else if ((name === "login" || name === "register") && u) return go(HOME[u.role]);
  window.scrollTo(0, 0);
  try { await pages[name](); }
  catch (e) {
    const box = emptyBox("Couldn’t load this page", e.message + ". Check that the MediMap server is running, then reload.");
    if (u && ACCESS[name]) shell(name, box); else publicShell(box);
  }
}
