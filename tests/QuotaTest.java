import dev.quietgram.QuotaPolicy;
public class QuotaTest {
 static int checks;
 static void eq(Object a,Object b){checks++;if(!a.equals(b))throw new AssertionError(a+" != "+b);}
 static void ok(boolean b){eq(b,true);}
 static QuotaPolicy fresh(){QuotaPolicy q=new QuotaPolicy();q.roll("2026-12-27");return q;}
 public static void main(String[]args){
  String phrase="willow river garden stone cloud paper maple 417";
  QuotaPolicy q=fresh();q.configure(1,2);q.charge("reels",30000);q.charge("stories",30000);eq(q.remaining(),0L);q.charge("messages",99999);eq(q.usedMs,60000L);
  eq(q.request("reels",1000,phrase),"");eq(q.readyAt,301000L);q.request("stories",5000,"different");eq(q.readyAt,301000L);eq(q.requestSection,"reels");ok(!q.grant(phrase,300999).isEmpty());ok(!q.grant("wrong",301000).isEmpty());eq(q.grant(phrase,301000),"");eq(q.extrasUsed,1);eq(q.bonusMs,300000L);ok(q.canUse("reels"));ok(!q.canUse("stories"));ok(!q.request("stories",400000,phrase).isEmpty());q.charge("reels",300000);eq(q.bonusMs,0L);
  q.request("stories",500000,phrase);eq(q.grant(phrase,800000),"");q.charge("stories",300000);ok(!q.request("reels",900000,phrase).isEmpty());
  q=fresh();q.configure(10,2);q.charge("feed",120000);q.configure(20,3);eq(q.minutes,10);eq(q.cap,2);eq(q.pendingDay,"2026-12-28");eq(q.setFilter("reels",false),false);q.roll("2026-12-27");eq(q.filters.get("reels"),true);q.roll("2026-12-28");eq(q.minutes,20);eq(q.cap,3);eq(q.filters.get("reels"),false);eq(q.usedMs,0L);
  q=fresh();q.configure(10,2);q.charge("reels",120000);q.configure(1,0);eq(q.remaining(),0L);eq(q.cap,0);q.setFilter("enabled",false);q.setFilter("enabled",true);eq(q.pendingFilters.size(),0);eq(q.pendingDay,"");
  q=fresh();q.configure(1,2);q.charge("reels",60000);q.request("stories",0,phrase);q.roll("2026-12-26");eq(q.usedMs,60000L);q.roll("2026-12-28");eq(q.requestSection,"");eq(q.usedMs,0L);eq(q.extrasUsed,0);
  for(int m:new int[]{-1,1441}){boolean threw=false;try{q.configure(m,0);}catch(IllegalArgumentException e){threw=true;}ok(threw);}
  q=fresh();q.configure(1,2);q.charge("reels",1000);q.configure(10,3);q.setFilter("reels",false);q.cancelPending();eq(q.pendingDay,"");eq(q.pendingFilters.size(),0);eq(q.minutes,1);eq(q.usedMs,1000L);
  q.configure(0,2);eq(q.request("reels",1000,phrase),"");eq(q.readyAt,301000L);q.cancel();eq(q.readyAt,0L);eq(q.extrasUsed,0);eq(q.request("stories",10000,phrase),"");eq(q.readyAt,310000L);
  System.out.println(checks+" allowance/wait/configuration assertions passed.");
 }
}
