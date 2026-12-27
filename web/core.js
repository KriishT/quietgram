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
