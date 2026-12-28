package dev.quietgram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

final class AllowanceUi {
    private AllowanceUi() {}
    static String time(long ms) { long s=(ms+999)/1000; return (s/60)+":"+String.format(java.util.Locale.ROOT,"%02d",s%60); }
    static String status(Context c) {
        QuotaPolicy p=QuotaStore.get(c).state();
        String s="Today: "+time(p.remaining())+" left of "+p.minutes+" min · extra breaks "+p.extrasUsed+"/"+p.cap;
        if(p.bonusMs>0)s+="\nEarned "+p.bonusSection+" time: "+time(p.bonusMs);
        if(!p.requestSection.isEmpty())s+="\n"+p.requestSection+" request: "+time(Math.max(0,p.readyAt-System.currentTimeMillis()))+" to wait";
        if(!p.pendingDay.isEmpty())s+="\nChanges queued for "+p.pendingDay;
        return s;
    }
    static LinearLayout card(Activity a) {
        QuotaStore store=QuotaStore.get(a); QuotaPolicy p=store.state();
        LinearLayout card=Ui.card(a,android.graphics.Color.WHITE);
        card.addView(Ui.text(a,"Your daily allowance",20,Ui.INK,true));
        Ui.gap(card,8);TextView status=Ui.text(a,status(a),13,Ui.MUTED,false);card.addView(status);card.setTag(status);
        Ui.gap(card,10);card.addView(Ui.text(a,"Combined minutes for restricted sections (0–1440)",12,Ui.MUTED,false));
        EditText minutes=number(a,p.pendingMinutes>=0?p.pendingMinutes:p.minutes);card.addView(minutes);
        card.addView(Ui.text(a,"Maximum earned breaks per day (0–12)",12,Ui.MUTED,false));
        EditText cap=number(a,p.pendingCap>=0?p.pendingCap:p.cap);card.addView(cap);
        card.addView(Ui.button(a,"Save allowance",true,v->{
            try{store.configure(Integer.parseInt(minutes.getText().toString()),Integer.parseInt(cap.getText().toString()));
                BlockerService.budgetChanged();refresh(card);
                Toast.makeText(a,"Saved. Increases after first setup apply tomorrow; reductions apply now.",Toast.LENGTH_LONG).show();
            }catch(IllegalArgumentException ex){Toast.makeText(a,"Enter 0–1440 minutes and 0–12 breaks.",Toast.LENGTH_LONG).show();}
        }));
        card.addView(Ui.button(a,"Request or continue an extra break",false,v->chooseBreak(a)));
        card.addView(Ui.button(a,"Cancel current break request",false,v->{store.cancelRequest();refresh(card);}));
        card.addView(Ui.button(a,"Cancel tomorrow's changes",false,v->{store.cancelPending();refresh(card);}));
        Ui.gap(card,8);card.addView(Ui.text(a,"DMs do not count. Extra breaks require a five-minute wait and a typing challenge, and unlock only the chosen section. Loosening a restriction takes effect tomorrow.",12,Ui.MUTED,false));
        return card;
    }
    static void refresh(LinearLayout card){if(card!=null)((TextView)card.getTag()).setText(status(card.getContext()));}
    private static EditText number(Activity a,int value){EditText e=new EditText(a);e.setInputType(InputType.TYPE_CLASS_NUMBER);e.setText(String.valueOf(value));e.setSingleLine(true);return e;}
    static void chooseBreak(Activity a){
        QuotaPolicy p=QuotaStore.get(a).state();
        if(!p.requestSection.isEmpty()){request(a,p.requestSection);return;}
        String[] sections={"reels","stories","explore","feed"};
        new AlertDialog.Builder(a).setTitle("Which section?").setItems(new String[]{"Reels","Stories","Explore","Home feed"},(d,n)->request(a,sections[n])).setNegativeButton("Cancel",null).show();
    }
    static void request(Activity a,String target){
        QuotaStore store=QuotaStore.get(a);
        String error=store.request(target);
        if(!error.isEmpty()){new AlertDialog.Builder(a).setTitle("Extra break").setMessage(error).setPositiveButton("OK",null).show();return;}
        LinearLayout content=Ui.column(a);content.setPadding(Ui.dp(a,22),Ui.dp(a,14),Ui.dp(a,22),Ui.dp(a,8));
        TextView countdown=Ui.text(a,"",16,Ui.INK,true);content.addView(countdown);Ui.gap(content,12);
        TextView phrase=Ui.text(a,"",15,Ui.INK,false);content.addView(phrase);Ui.gap(content,10);
        EditText input=new EditText(a);input.setHint("Type the sentence exactly");input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);input.setSaveEnabled(false);content.addView(input);
        TextView feedback=Ui.text(a,"",13,Ui.MUTED,false);content.addView(feedback);
        AlertDialog dialog=new AlertDialog.Builder(a).setTitle("Earn five more minutes").setView(content).setPositiveButton("Unlock 5 minutes",null).setNegativeButton("Keep waiting in background",null).create();
        Handler handler=new Handler(Looper.getMainLooper());
        Runnable ticker=new Runnable(){public void run(){
            QuotaPolicy p=store.state();long left=Math.max(0,p.readyAt-System.currentTimeMillis());
            boolean ready=!p.requestSection.isEmpty()&&left==0;
            countdown.setText(p.requestSection.isEmpty()?"Request expired at the daily reset.":"For "+p.requestSection+" · "+(ready?"Ready for your challenge":time(left)+" remaining"));
            phrase.setText(ready?p.phrase:"You can close this window and use DMs while you wait.");input.setEnabled(ready);dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(ready);
            handler.postDelayed(this,1000);
        }};
        dialog.setOnShowListener(d->{handler.post(ticker);dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String e=store.grant(input.getText().toString());
            if(e.isEmpty()){input.setText("");BlockerService.budgetChanged();dialog.dismiss();Toast.makeText(a,"Five minutes earned for the chosen section. Return to Instagram.",Toast.LENGTH_LONG).show();}
            else feedback.setText(e);
        });});
        dialog.setOnDismissListener(d->{handler.removeCallbacksAndMessages(null);input.setText("");});dialog.show();
    }
}
