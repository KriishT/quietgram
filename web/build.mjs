import {readFileSync,writeFileSync} from 'node:fs';
const base = new URL('.',import.meta.url);
const header = `// ==UserScript==
// @name         Quietgram — Instagram without the scroll
// @namespace    dev.quietgram
// @version      0.3.0
// @description  Messages-only mode and configurable Instagram web filters. Local only.
// @match        https://www.instagram.com/*
// @match        https://instagram.com/*
// @run-at       document-start
// @grant        none
// @noframes
// ==/UserScript==\n`;
writeFileSync(new URL('quietgram.user.js',base),header+readFileSync(new URL('core.js',base),'utf8')+'\n'+readFileSync(new URL('quota.js',base),'utf8')+'\n'+readFileSync(new URL('browser.js',base),'utf8'));
