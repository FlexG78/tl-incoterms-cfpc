/* TL Incoterms Pro v19 — Service Worker double cache (Core + CDN hors-ligne) */
const CORE_CACHE = 'tl-incoterms-core-v19';
const CDN_CACHE = 'tl-incoterms-cdn-v19';
const KEEP_CACHES = [CORE_CACHE, CDN_CACHE];

const CORE_ASSETS = [
  './',
  './index.html',
  './manifest.json',
  './planning.json',
  './js/security.js',
  './js/incoterms-meta.js',
  './assets/cfpc-logo.png',
  './assets/cfpc-logo-192.png'
];

const ALLOWLISTED_CDN_ORIGINS = [
  'https://cdn.tailwindcss.com',
  'https://unpkg.com',
  'https://cdn.jsdelivr.net',
  'https://cdnjs.cloudflare.com',
  'https://fonts.googleapis.com',
  'https://fonts.gstatic.com'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CORE_CACHE)
      .then((cache) => cache.addAll(CORE_ASSETS))
      .then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys()
      .then((keys) => Promise.all(keys.filter((k) => !KEEP_CACHES.includes(k)).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (event) => {
  if (event.request.method !== 'GET') return;
  const url = new URL(event.request.url);

  // 1. Ressources locales (App Shell) : Network-First avec repli hors-ligne
  if (url.origin === self.location.origin) {
    event.respondWith(
      fetch(event.request)
        .then((res) => {
          if (res && res.status === 200 && res.type === 'basic') {
            const clone = res.clone();
            caches.open(CORE_CACHE).then((cache) => cache.put(event.request, clone));
          }
          return res;
        })
        .catch(() => caches.match(event.request).then((hit) => hit || (event.request.mode === 'navigate' ? caches.match('./index.html') : undefined)))
    );
    return;
  }

  // 2. CDN autorisés (Tailwind, Lucide, Chart.js, jsPDF, Leaflet, QR, Polices) : Stale-While-Revalidate
  if (ALLOWLISTED_CDN_ORIGINS.includes(url.origin)) {
    event.respondWith(
      caches.open(CDN_CACHE).then((cache) =>
        cache.match(event.request).then((cached) => {
          const netFetch = fetch(event.request)
            .then((res) => {
              if (res && (res.status === 200 || res.type === 'opaque')) {
                cache.put(event.request, res.clone());
              }
              return res;
            })
            .catch(() => cached);
          return cached || netFetch;
        })
      )
    );
  }
});
