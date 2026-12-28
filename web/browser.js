(function(){
'use strict';
if(window.top!==window.self||!/^(www\.)?instagram\.com$/.test(location.hostname))return;
const R=globalThis.QuietgramRules,Q=globalThis.QuietgramQuota,KEY='quietgram.settings.v1',BUDGET='quietgram.quota.v1';
let storageOK=true,panel,style,scheduled=false,lastAt=null,lastMetered=false,lastSection='',lastPath=location.pathname;
function read(){
 try{const legacy=R.normalize(JSON.parse(localStorage.getItem(KEY)||'null'));const raw=JSON.parse(localStorage.getItem(BUDGET)||'null');const q=Q.normalize(raw,legacy);const rolled=Q.roll(q,Q.day());if(rolled){lastMetered=false;lastAt=null;}if(!raw||rolled)localStorage.setItem(BUDGET,JSON.stringify(q));storageOK=true;return q;}
 catch(_){storageOK=false;const q=Q.create();Q.roll(q,Q.day());return q;}
}
let q=read();
function persist(){try{localStorage.setItem(BUDGET,JSON.stringify(q));const value=JSON.stringify(q.filters);if(localStorage.getItem(KEY)!==value)localStorage.setItem(KEY,value);storageOK=true;return true;}catch(_){storageOK=false;q=Q.create();Q.roll(q,Q.day());lastMetered=false;return false;}}
function own(el){return el.closest&&el.closest('#quietgram-control');}
function parsed(href){try{const u=new URL(href,location.href);return /^(www\.)?instagram\.com$/.test(u.hostname)?u:null;}catch(_){return null;}}
function deniedPath(path){if(!R.blocked(path,q.filters))return false;const section=R.section(path);return !storageOK||!Q.canUse(q,section);}
function forbidden(href){const u=parsed(href);return !!u&&deniedPath(u.pathname);}
function time(ms){const s=Math.ceil(Math.max(0,ms)/1000);return Math.floor(s/60)+':'+String(s%60).padStart(2,'0');}
function settle(){
 q=read();const now=performance.now();
 if(lastMetered&&lastAt!==null){const delta=now-lastAt;if(delta>=0&&delta<=2000){Q.charge(q,lastSection,Math.min(1000,delta));persist();}}
 lastAt=now;lastSection=R.section(location.pathname);
 lastMetered=!document.hidden&&document.hasFocus()&&R.blocked(location.pathname,q.filters)&&Q.canUse(q,lastSection)&&storageOK;
}
function message(text){if(panel?.shadowRoot)panel.shadowRoot.getElementById('feedback').textContent=text;}
function change(fn){q=read();try{const result=fn(q);if(!persist()){message('Website storage is unavailable. Allowance changes and extra access cannot be saved.');return;}message(result||'Saved. Increases and weaker restrictions take effect tomorrow.');}catch(e){message(e.message);}apply();}
function makePanel(){
 if(document.getElementById('quietgram-control'))return;
 panel=document.createElement('div');panel.id='quietgram-control';const shadow=panel.attachShadow({mode:'open'});
 shadow.innerHTML=`<style>
 :host{all:initial;position:fixed;bottom:calc(76px + env(safe-area-inset-bottom,0px));right:12px;z-index:2147483647;font-family:system-ui,sans-serif;color:#eef7f3}
 button,input,select{font:inherit}button{cursor:pointer}#open{background:#173e35;color:white;border:1px solid #a4c7b6;border-radius:24px;padding:10px 14px;font-size:13px;box-shadow:0 2px 12px #0003}
 section{background:#102a25;border:1px solid #789c8c;border-radius:18px;padding:18px;width:min(310px,calc(100vw - 64px));box-shadow:0 8px 32px #0005;margin-bottom:8px;max-height:65vh;overflow:auto;font-size:14px}section[hidden],div[hidden]{display:none}
 h2{font-size:22px;margin:0 0 6px}h3{font-size:16px;margin:18px 0 8px}p{line-height:1.5;color:#c0d5cc;font-size:12px}label{display:flex;align-items:center;justify-content:space-between;gap:12px;padding:10px 0;border-bottom:1px solid #ffffff20}input[type=checkbox]{width:21px;height:21px;accent-color:#85d2b4}input[type=number]{width:72px}input:not([type=checkbox]),select{box-sizing:border-box;background:#f1f6f2;color:#123329;border:1px solid #89aa99;border-radius:8px;padding:8px}#answer{width:100%;margin:10px 0}a{color:#ade6cc}#close{background:transparent;border:0;color:#eef7f3;float:right;font-size:20px;padding:4px}.action{display:block;width:100%;border:0;border-radius:10px;background:#b9e6cb;color:#102a25;padding:11px;margin:8px 0}.action:disabled{opacity:.5;cursor:default}#phrase{user-select:none;line-height:1.7}#feedback{color:#ffdf9d}#status{margin-bottom:0}
 </style><section hidden aria-label="Quietgram settings"><button id="close" aria-label="Close settings">×</button><h2>Quietgram</h2><p>Keep the conversation. Skip the scroll.</p><div id="options"></div>
 <h3>Your daily allowance</h3><p id="usage"></p><label>Daily minutes (0–1440)<input id="minutes" aria-label="Daily minutes" type="number" min="0" max="1440"></label><label>Extra breaks per day (0–12)<input id="cap" aria-label="Extra breaks per day" type="number" min="0" max="12"></label><button class="action" id="save-budget">Save allowance</button><p id="pending"></p><button class="action" id="cancel-pending">Cancel tomorrow's changes</button>
 <h3>Earn five extra minutes</h3><select id="scope" aria-label="Break section"><option value="reels">Reels</option><option value="stories">Stories</option><option value="explore">Explore</option><option value="feed">Home feed</option></select><button class="action" id="request">Request / continue break</button>
 <div id="challenge" hidden><p id="wait"></p><div id="phrase"></div><input id="answer" aria-label="Typing challenge" placeholder="Type the sentence exactly" autocomplete="off" autocapitalize="off" spellcheck="false"><button class="action" id="grant">Unlock 5 minutes</button></div><button class="action" id="cancel-request">Cancel current break request</button><p id="feedback" role="status"></p>
 <p>DMs do not count. First allowance setup applies now. Later increases and weaker restrictions apply tomorrow. Each extra break requires a five-minute wait and the typing challenge. Only the chosen section gets extra time.</p><a href="https://www.instagram.com/direct/inbox/">Open messages</a><p id="status"></p></section><button id="open" aria-expanded="false">Quietgram · Settings</button>`;
 const names={enabled:'Enable filtering',messagesOnly:'Messages only',reels:'Restrict Reels',stories:'Restrict Stories',explore:'Restrict Explore',feed:'Restrict home feed'};
 for(const key of Object.keys(names)){const label=document.createElement('label');label.textContent=names[key];const input=document.createElement('input');input.type='checkbox';input.dataset.key=key;input.checked=q.filters[key];input.addEventListener('change',()=>{settle();change(s=>Q.setFilter(s,key,input.checked)?'Restriction updated.':'This weaker restriction is scheduled for tomorrow.');});label.append(input);shadow.getElementById('options').append(label);}
 shadow.getElementById('minutes').value=String(q.pendingMinutes>=0?q.pendingMinutes:q.minutes);shadow.getElementById('cap').value=String(q.pendingCap>=0?q.pendingCap:q.cap);
 const section=shadow.querySelector('section'),open=shadow.getElementById('open');function toggle(show){section.hidden=!show;open.setAttribute('aria-expanded',String(show));}
 open.addEventListener('click',()=>toggle(section.hidden));shadow.getElementById('close').addEventListener('click',()=>toggle(false));
 shadow.getElementById('save-budget').addEventListener('click',()=>{settle();change(s=>{const m=shadow.getElementById('minutes').value,c=shadow.getElementById('cap').value;if(m===''||c==='')throw Error('Enter both numbers.');Q.configure(s,Number(m),Number(c));});});
 shadow.getElementById('request').addEventListener('click',()=>{settle();change(s=>{const words=['willow','maple','river','quiet','garden','silver','window','cloud','forest','stone','meadow','morning','copper','lantern','ocean','paper','gentle','planet','yellow','winter'];const bytes=new Uint32Array(8);crypto.getRandomValues(bytes);const phrase=Array.from(bytes.slice(0,7),n=>words[n%words.length]).join(' ')+' '+(100+bytes[7]%900);const e=Q.request(s,shadow.getElementById('scope').value,Date.now(),phrase);return e||'Request saved. You can use DMs while you wait.';});});
 shadow.getElementById('grant').addEventListener('click',()=>{settle();change(s=>{const e=Q.grant(s,shadow.getElementById('answer').value,Date.now());if(!e)shadow.getElementById('answer').value='';return e||'Five minutes earned for the chosen section.';});});
 shadow.getElementById('cancel-request').addEventListener('click',()=>change(s=>{Q.cancel(s);return 'Request cancelled. A new request starts a fresh five-minute wait.';}));
 shadow.getElementById('cancel-pending').addEventListener('click',()=>change(s=>{Q.cancelPending(s);return 'Queued changes cancelled. Current restrictions stay in place.';}));
 document.documentElement.append(panel);
}
function render(){
 const root=panel.shadowRoot;
 root.querySelectorAll('input[data-key]').forEach(input=>{input.checked=q.filters[input.dataset.key];input.disabled=input.dataset.key!=='enabled'&&input.dataset.key!=='messagesOnly'&&q.filters.messagesOnly;});
 root.getElementById('usage').textContent='Today: '+time(Q.remaining(q))+' left of '+q.minutes+' min · extra breaks '+q.extrasUsed+'/'+q.cap+(q.bonusMs>0?' · '+q.bonusSection+' extra '+time(q.bonusMs):'');
 root.getElementById('pending').textContent=q.pendingDay?'Changes scheduled for '+q.pendingDay+'. Increases: '+(q.pendingMinutes>=0?q.pendingMinutes+' daily minutes; ':'')+(q.pendingCap>=0?q.pendingCap+' extra breaks; ':'')+Object.keys(q.pendingFilters).join(', '):'No changes queued.';
 const pending=!!q.requestSection,left=Math.max(0,q.readyAt-Date.now());root.getElementById('challenge').hidden=!pending;
 root.getElementById('wait').textContent=pending?'For '+q.requestSection+' · '+(left>0?time(left)+' to wait':'Ready for your challenge'):'';
 root.getElementById('phrase').textContent=pending&&left===0?q.phrase:'The typing challenge appears when the five-minute wait ends.';
 root.getElementById('answer').disabled=!pending||left>0;root.getElementById('grant').disabled=!storageOK||!pending||left>0;
 if(pending)root.getElementById('scope').value=q.requestSection;
 root.getElementById('status').textContent=storageOK?'Settings, daily totals and the current request stay in this browser.':'Storage unavailable. Restricted access remains blocked until settings can be saved.';
}
function apply(){
 scheduled=false;if(!document.documentElement)return;
 if(lastPath!==location.pathname){settle();lastPath=location.pathname;}else q=read();
 if(!style||!style.isConnected){style=document.createElement('style');style.textContent='html[data-quietgram-blocked] body{visibility:hidden!important}[data-quietgram-hidden]{display:none!important}';document.documentElement.append(style);}
 makePanel();render();
 if(deniedPath(location.pathname)){lastMetered=false;document.documentElement.setAttribute('data-quietgram-blocked','');location.replace('https://www.instagram.com/direct/inbox/');return;}
 document.documentElement.removeAttribute('data-quietgram-blocked');
 document.querySelectorAll('[data-quietgram-hidden]').forEach(el=>el.removeAttribute('data-quietgram-hidden'));
 document.querySelectorAll('a[href]').forEach(a=>{if(!own(a)&&forbidden(a.getAttribute('href')))a.setAttribute('data-quietgram-hidden','');});
 if(R.blocked('/stories/example/',q.filters)&&(!storageOK||!Q.canUse(q,'stories')))document.querySelectorAll('[aria-label="Stories"],[aria-label="Story tray"]').forEach(el=>{if(!own(el)&&!el.querySelector('textarea,[contenteditable="true"]'))el.setAttribute('data-quietgram-hidden','');});
}
function schedule(){if(!scheduled){scheduled=true;setTimeout(apply,120);}}
document.addEventListener('click',event=>{const a=event.target.closest&&event.target.closest('a[href]');if(a&&!own(a)&&forbidden(a.getAttribute('href'))){event.preventDefault();event.stopImmediatePropagation();if(location.pathname!=='/direct/inbox/')location.assign('https://www.instagram.com/direct/inbox/');}},true);
new MutationObserver(records=>{if(records.some(r=>!own(r.target)&&(r.type==='childList'||r.attributeName==='href')))schedule();}).observe(document,{subtree:true,childList:true,attributes:true,attributeFilter:['href']});
window.addEventListener('popstate',schedule);window.addEventListener('storage',event=>{if(event.key===KEY||event.key===BUDGET)schedule();});
document.addEventListener('visibilitychange',()=>{settle();schedule();});window.addEventListener('blur',()=>{settle();lastMetered=false;});window.addEventListener('focus',()=>{lastAt=null;settle();schedule();});window.addEventListener('pagehide',()=>{settle();lastMetered=false;});
setInterval(()=>{settle();if(!document.hidden)apply();},500);
apply();
})();
