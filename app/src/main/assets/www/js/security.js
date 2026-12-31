/* TL Incoterms Pro v19 — Module Sécurité & Validation */
(function (global) {
  'use strict';

  function escHtml(value) {
    return String(value ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function safeUrl(raw, fallback) {
    const fb = fallback || '#';
    if (!raw) return fb;
    try {
      const u = new URL(String(raw), global.location ? global.location.href : 'https://flexg78.github.io');
      return (u.protocol === 'https:' || u.protocol === 'http:') ? u.href : fb;
    } catch (e) {
      return fb;
    }
  }

  function safeStripHtml(htmlStr) {
    const s = String(htmlStr ?? '');
    try {
      if (typeof DOMParser !== 'undefined') {
        const doc = new DOMParser().parseFromString(s, 'text/html');
        return (doc.body && doc.body.textContent) ? doc.body.textContent : '';
      }
    } catch (e) {}
    return s.replace(/<[^>]*>/g, '');
  }

  function safeJsonParse(raw, fallback) {
    try {
      const parsed = JSON.parse(raw);
      return (parsed === null || parsed === undefined) ? fallback : parsed;
    } catch (e) {
      return fallback;
    }
  }

  function validatePlanningData(data) {
    if (!data || typeof data !== 'object' || !data.days || typeof data.days !== 'object' || Array.isArray(data.days)) {
      return null;
    }
    const dayKeys = Object.keys(data.days);
    if (dayKeys.length === 0 || dayKeys.length > 7) return null;
    const cleanDays = {};
    for (const dayName of dayKeys) {
      const slots = data.days[dayName];
      if (!Array.isArray(slots)) return null;
      cleanDays[String(dayName).slice(0, 30)] = slots.slice(0, 20)
        .filter(s => s && typeof s === 'object')
        .map(s => ({
          start: String(s.start ?? '').slice(0, 12),
          end: String(s.end ?? '').slice(0, 12),
          subject: String(s.subject ?? '').slice(0, 120),
          teacher: String(s.teacher ?? '').slice(0, 80),
          ...(s.highlight ? { highlight: true } : {})
        }));
    }
    return {
      className: String(data.className ?? 'BTS 1 Transport Logistique').slice(0, 100),
      room: String(data.room ?? '').slice(0, 40),
      year: String(data.year ?? '').slice(0, 20),
      updatedNote: String(data.updatedNote ?? '').slice(0, 300),
      days: cleanDays
    };
  }

  global.TLSecurity = { escHtml, safeUrl, safeStripHtml, safeJsonParse, validatePlanningData };
})(typeof window !== 'undefined' ? window : globalThis);
