// ==UserScript==
// @name         Quietgram — Instagram without the scroll
// @namespace    dev.quietgram
// @version      0.1.0
// @description  Messages-only mode and configurable Instagram web filters. Local only.
// @match        https://www.instagram.com/*
// @match        https://instagram.com/*
// @run-at       document-start
// @grant        none
// @noframes
// ==/UserScript==
/* Quietgram routing rules. No network calls or account data. */
(function(root, factory) {
  const api = factory();
  if (typeof module === 'object' && module.exports) module.exports = api;
  else root.QuietgramRules = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function() {
  'use strict';
  const defaults = Object.freeze({enabled:true,messagesOnly:true,reels:true,stories:true,explore:true,feed:true});
  function normalize(value) {
    const out = {...defaults};
    for (const key of Object.keys(defaults)) if (value && typeof value[key] === 'boolean') out[key] = value[key];
    return out;
  }
  function section(path) {
    const p = path.split(/[?#]/)[0].replace(/\/{2,}/g, '/');
    if (/^\/(accounts|challenge|checkpoint|oauth|consent|privacy|terms)(\/|$)/i.test(p)) return 'account';
    if (/^\/direct(\/|$)/i.test(p)) return 'messages';
    if (/^\/(reel|reels)(\/|$)/i.test(p)) return 'reels';
    if (/^\/stories(\/|$)/i.test(p)) return 'stories';
    if (/^\/explore(\/|$)/i.test(p)) return 'explore';
    if (p === '/' || p === '') return 'feed';
    return 'other';
  }
  function blocked(path, settings) {
    const s = normalize(settings), part = section(path);
    if (!s.enabled || part === 'account' || part === 'messages') return false;
    if (s.messagesOnly) return true;
    return s[part] === true;
  }
  return {defaults,normalize,section,blocked};
});

(function() {
  'use strict';
  if (window.top !== window.self || !/(^|\.)instagram\.com$/.test(location.hostname)) return;
  const rules = globalThis.QuietgramRules;
  const KEY = 'quietgram.settings.v1';
  let settings, persistent = true;
  try { settings = rules.normalize(JSON.parse(localStorage.getItem(KEY) || 'null')); }
  catch (_) { settings = rules.normalize(); persistent = false; }
  let panel, style, scheduled = false;
  function own(el) { return el.closest && el.closest('#quietgram-control'); }
  function parsed(href) {
    try { const u = new URL(href, location.href); return /^(www\.)?instagram\.com$/.test(u.hostname) ? u : null; }
    catch (_) { return null; }
  }
  function forbidden(href) { const u = parsed(href); return !!u && rules.blocked(u.pathname,settings); }
  function redirect() {
    if (rules.blocked(location.pathname, settings)) {
      document.documentElement.setAttribute('data-quietgram-blocked','');
      location.replace('https://www.instagram.com/direct/inbox/');
      return true;
    }
    document.documentElement.removeAttribute('data-quietgram-blocked');
    return false;
  }
  function save() {
    try { localStorage.setItem(KEY, JSON.stringify(settings)); }
    catch (_) { persistent = false; }
    apply();
  }
  function makePanel() {
    if (document.getElementById('quietgram-control')) return;
    panel = document.createElement('div'); panel.id = 'quietgram-control';
    const shadow = panel.attachShadow({mode:'open'});
    shadow.innerHTML = `<style>
      :host{all:initial;position:fixed;bottom:calc(76px + env(safe-area-inset-bottom,0px));right:12px;z-index:2147483647;font-family:system-ui,sans-serif;color:#eef7f3}
      button{font:inherit;cursor:pointer} #open{background:#173e35;color:white;border:1px solid #a4c7b6;border-radius:24px;padding:10px 14px;font-size:13px;box-shadow:0 2px 12px #0003}
      section{background:#102a25;border:1px solid #789c8c;border-radius:18px;padding:18px;width:min(290px,calc(100vw - 64px));box-shadow:0 8px 32px #0005;margin-bottom:8px;max-height:60vh;overflow:auto;font-size:14px}
      section[hidden]{display:none} h2{font-size:20px;margin:0 0 6px}p{line-height:1.5;color:#c0d5cc;font-size:12px}label{display:flex;align-items:center;justify-content:space-between;gap:16px;padding:11px 0;border-bottom:1px solid #ffffff20}input{width:21px;height:21px;accent-color:#85d2b4}a{color:#ade6cc}#close{background:transparent;border:0;color:#eef7f3;float:right;font-size:20px;padding:4px}#status{margin-bottom:0}
    </style><section hidden aria-label="Quietgram settings"><button id="close" aria-label="Close settings">×</button><h2>Quietgram</h2><p>Keep the conversation. Skip the scroll.</p><div id="options"></div><p>Messages-only overrides individual choices. Reels shared in chats also stay blocked. Account and login pages remain accessible.</p><a href="https://www.instagram.com/direct/inbox/">Open messages</a><p id="status"></p></section><button id="open" aria-expanded="false">Quietgram · Settings</button>`;
    const names = {enabled:'Enable filtering',messagesOnly:'Messages only',reels:'Block Reels',stories:'Block Stories',explore:'Block Explore',feed:'Block home feed'};
    for (const key of Object.keys(names)) {
      const label = document.createElement('label'); label.textContent = names[key];
      const input = document.createElement('input'); input.type = 'checkbox'; input.checked = settings[key];
      input.addEventListener('change',()=> {settings[key]=input.checked;save();});
      label.append(input); shadow.getElementById('options').append(label);
    }
    const section = shadow.querySelector('section'), open = shadow.getElementById('open');
    function toggle(show) {section.hidden=!show;open.setAttribute('aria-expanded',String(show));}
    open.addEventListener('click',()=>toggle(section.hidden)); shadow.getElementById('close').addEventListener('click',()=>toggle(false));
    document.documentElement.append(panel);
  }
  function apply() {
    scheduled=false;
    if (!document.documentElement) return;
    if (!style || !style.isConnected) {
      style=document.createElement('style');style.textContent='html[data-quietgram-blocked] body{visibility:hidden!important}[data-quietgram-hidden]{display:none!important}';
      document.documentElement.append(style);
    }
    if (redirect()) return;
    makePanel();
    // First restore our own changes so turning filters off is reversible.
    document.querySelectorAll('[data-quietgram-hidden]').forEach(el=>el.removeAttribute('data-quietgram-hidden'));
    document.querySelectorAll('a[href]').forEach(a=>{
      if (!own(a) && forbidden(a.getAttribute('href'))) a.setAttribute('data-quietgram-hidden','');
    });
    if (settings.enabled && (settings.messagesOnly || settings.stories)) {
      document.querySelectorAll('[aria-label="Stories"], [aria-label="Story tray"]').forEach(el=>{
        // Never hide a generic ancestor containing the messaging interface.
        if (!own(el) && !el.querySelector('textarea,[contenteditable="true"]')) el.setAttribute('data-quietgram-hidden','');
      });
    }
    panel.shadowRoot.getElementById('status').textContent = (settings.enabled?'Filtering enabled':'Filtering paused') + (persistent?' · saved on this browser.':' · storage unavailable; settings may reset.');
  }
  function schedule() { if (!scheduled) {scheduled=true;setTimeout(apply,120);} }
  document.addEventListener('click',event=>{
    const a = event.target.closest && event.target.closest('a[href]');
    if (a && !own(a) && forbidden(a.getAttribute('href'))) {
      event.preventDefault();event.stopImmediatePropagation();
      if (location.pathname !== '/direct/inbox/') location.assign('https://www.instagram.com/direct/inbox/');
    }
  },true);
  new MutationObserver(records=> {
    if (records.some(r=>!own(r.target) && (r.type==='childList' || r.attributeName==='href'))) schedule();
  }).observe(document,{subtree:true,childList:true,attributes:true,attributeFilter:['href']});
  window.addEventListener('popstate',schedule);
  window.addEventListener('storage',event=>{if(event.key===KEY){try{settings=rules.normalize(JSON.parse(event.newValue));}catch(_){}schedule();}});
  setInterval(()=>{ if (!document.hidden) schedule(); },750);
  apply();
})();
