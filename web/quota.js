(function(root,factory){const api=factory();if(typeof module==='object'&&module.exports)module.exports=api;else root.QuietgramQuota=api;})(typeof globalThis!=='undefined'?globalThis:this,function(){
'use strict';
const WAIT=300000,BREAK=300000,keys=['enabled','messagesOnly','reels','stories','explore','feed'];
const validSection=s=>['reels','stories','explore','feed'].includes(s);
const clamp=(n,lo,hi)=>Math.max(lo,Math.min(hi,Number.isFinite(n)?Math.floor(n):lo));
function day(d=new Date()){return [d.getFullYear(),String(d.getMonth()+1).padStart(2,'0'),String(d.getDate()).padStart(2,'0')].join('-');}
function tomorrow(s){const [y,m,d]=s.split('-').map(Number);return day(new Date(y,m-1,d+1));}
function create(filters={}){return {day:'',configured:false,minutes:0,cap:2,usedMs:0,extrasUsed:0,bonusMs:0,bonusSection:'',requestSection:'',phrase:'',readyAt:0,pendingMinutes:-1,pendingCap:-1,pendingDay:'',filters:Object.fromEntries(keys.map(k=>[k,typeof filters[k]==='boolean'?filters[k]:true])),pendingFilters:{}};}
function normalize(raw,filters={}){const s=create(filters);if(!raw||typeof raw!=='object')return s;
for(const k of ['day','bonusSection','requestSection','phrase','pendingDay'])if(typeof raw[k]==='string')s[k]=raw[k].slice(0,500);
s.configured=raw.configured===true;s.minutes=clamp(raw.minutes,0,1440);s.cap=clamp(raw.cap??2,0,12);s.usedMs=clamp(raw.usedMs,0,86400000);s.extrasUsed=clamp(raw.extrasUsed,0,12);s.bonusMs=clamp(raw.bonusMs,0,BREAK);s.readyAt=clamp(raw.readyAt,0,Number.MAX_SAFE_INTEGER);s.pendingMinutes=clamp(raw.pendingMinutes??-1,-1,1440);s.pendingCap=clamp(raw.pendingCap??-1,-1,12);
for(const k of keys){if(typeof raw.filters?.[k]==='boolean')s.filters[k]=raw.filters[k];if(raw.pendingFilters?.[k]===false)s.pendingFilters[k]=false;}
if(!/^\d{4}-\d{2}-\d{2}$/.test(s.day))s.day='';if(!/^\d{4}-\d{2}-\d{2}$/.test(s.pendingDay))s.pendingDay='';return s;}
function cancelPending(s){s.pendingMinutes=-1;s.pendingCap=-1;s.pendingFilters={};s.pendingDay='';}
function cancel(s){s.requestSection='';s.phrase='';s.readyAt=0;}
function roll(s,today){if(!s.day)s.day=today;if(today<=s.day)return false;s.day=today;s.usedMs=0;s.extrasUsed=0;s.bonusMs=0;s.bonusSection='';cancel(s);
if(s.pendingDay&&today>=s.pendingDay){if(s.pendingMinutes>=0)s.minutes=s.pendingMinutes;if(s.pendingCap>=0)s.cap=s.pendingCap;Object.assign(s.filters,s.pendingFilters);s.pendingMinutes=-1;s.pendingCap=-1;s.pendingFilters={};s.pendingDay='';}return true;}
function pendingDate(s){s.pendingDay=s.pendingMinutes>=0||s.pendingCap>=0||Object.keys(s.pendingFilters).length?tomorrow(s.day):'';}
function configure(s,minutes,cap){if(!Number.isInteger(minutes)||minutes<0||minutes>1440||!Number.isInteger(cap)||cap<0||cap>12)throw Error('Choose 0–1440 minutes and 0–12 extra breaks.');
if(!s.configured){s.minutes=minutes;s.cap=cap;s.configured=true;}else{if(minutes<=s.minutes){s.minutes=minutes;s.pendingMinutes=-1;}else s.pendingMinutes=minutes;if(cap<=s.cap){s.cap=cap;s.pendingCap=-1;}else s.pendingCap=cap;}pendingDate(s);}
function setFilter(s,key,value){if(!keys.includes(key)||typeof value!=='boolean')throw Error('Unknown filter');if(value||!s.filters[key]){s.filters[key]=value;delete s.pendingFilters[key];}else s.pendingFilters[key]=false;pendingDate(s);return s.filters[key]===value;}
const remaining=s=>Math.max(0,s.minutes*60000-s.usedMs);
const canUse=(s,section)=>validSection(section)&&(remaining(s)>0||(s.bonusMs>0&&s.bonusSection===section));
function charge(s,section,ms){if(!validSection(section)||ms<=0)return;const n=Math.min(remaining(s),ms);s.usedMs+=n;if(s.bonusSection===section)s.bonusMs=Math.max(0,s.bonusMs-(ms-n));}
function request(s,section,now,phrase){if(!validSection(section))return 'Choose a restricted section.';if(remaining(s)>0)return 'Your daily allowance is still available.';if(s.bonusMs>0)return 'Use your existing extra break first.';if(s.extrasUsed>=s.cap)return 'No extra breaks remain today.';if(s.requestSection)return '';s.requestSection=section;s.phrase=phrase;s.readyAt=now+WAIT;return '';}
function grant(s,answer,now){if(!s.requestSection)return 'Request a break first.';if(now<s.readyAt)return 'The five-minute wait is not finished.';if(remaining(s)>0||s.bonusMs>0||s.extrasUsed>=s.cap)return 'A break is no longer available under today\'s settings.';if(answer.trim().replace(/\s+/g,' ')!==s.phrase)return 'Type the sentence exactly as shown.';s.bonusSection=s.requestSection;s.bonusMs=BREAK;s.extrasUsed++;cancel(s);return '';}
return {WAIT,BREAK,keys,validSection,day,create,normalize,roll,configure,setFilter,remaining,canUse,charge,request,grant,cancel,cancelPending};
});
