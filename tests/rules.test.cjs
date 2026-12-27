const {test}=require('node:test'); const assert=require('node:assert/strict');const r=require('../web/core.js');
test('messages-only permits inbox, threads, compose and authentication',()=>{
 for(const p of ['/direct/inbox/','/direct/t/123/','/direct/new/','/accounts/login/','/challenge/123/','/checkpoint/'])assert.equal(r.blocked(p),false,p);
 for(const p of ['/','/reels/','/reel/abc/','/stories/alice/','/explore/','/alice/','/p/abc/'])assert.equal(r.blocked(p),true,p);
});
test('independent filters and pause are reversible',()=>{
 const s={messagesOnly:false,reels:true,stories:false,explore:false,feed:false};
 assert.equal(r.blocked('/reel/123/',s),true); assert.equal(r.blocked('/stories/alice/',s),false);assert.equal(r.blocked('/',s),false);
 assert.equal(r.blocked('/reel/123/',{...s,enabled:false}),false);
});
test('malformed settings cannot silently disable defaults; path boundaries hold',()=>{
 assert.equal(r.normalize({enabled:'false'}).enabled,true);assert.equal(r.section('/directly/'),'other');assert.equal(r.section('/REELS/?x=1'),'reels');
});
