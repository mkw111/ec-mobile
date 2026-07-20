package com.enernet.sgp.work.activity;

import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.DialogLogout;
import com.enernet.sgp.work.DialogYn;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.StringUtil;
import com.mikepenz.materialdrawer.Drawer;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class Activity_  extends AppCompatActivity {

    public Drawer m_Drawer;

    private DialogLogout m_dlgLogout;
    private static Typeface mTypeface = null;

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);

        if (mTypeface == null) {
            // font_open_sans_regular or font_nanumgothic
        //    mTypeface = Typeface.createFromAsset(this.getAssets(), StringUtil.getString(this, R.string.font_open_sans_regular)); // 외부폰트 사용

            //mTypeface = Typeface.MONOSPACE; // 내장 폰트 사용
        }
       // setGlobalFont(getWindow().getDecorView());
        // 또는
        // View view = findViewById(android.R.id.content);
        // setGlobalFont(view);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.teal_700));
        }
    }

    @Override
    public void onBackPressed() {
        Log.i("Login", "onBackPressed called...");

        DialogYn dlg=new DialogYn(this, R.layout.dialog_yn,"앱을 종료하시겠습니까?");
        dlg.m_ClickListenerYes=new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i("Login", "Yes button clicked...");
                dlg.dismiss();

                // kill app
                finishAffinity();
                System.runFinalization();
                System.exit(0);
            }
        };

        dlg.m_ClickListenerNo=new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i("Login", "No button clicked...");
                dlg.dismiss();
            }
        };

        dlg.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode==KeyEvent.KEYCODE_BACK) {
                    dialog.dismiss();
                    return true;
                }
                return false;
            }
        });

        dlg.show();;
    }

    private void setGlobalFont(View view) {
        if (view != null) {
            if(view instanceof ViewGroup){
                ViewGroup vg = (ViewGroup)view;
                int vgCnt = vg.getChildCount();
                for(int i=0; i < vgCnt; i++){
                    View v = vg.getChildAt(i);
                    if(v instanceof TextView){
                        ((TextView) v).setTypeface(mTypeface);
                    }
                    setGlobalFont(v);
                }
            }
        }
    }

    public Date parseDate(String str) {
        Calendar cal=new GregorianCalendar(1970, 1, 1, 0, 0, 0);

        Date dt;

        try {
            dt = CaApplication.m_Info.m_dfStd.parse(str);
        }
        catch (ParseException e) {
            // e.printStackTrace();
            dt=cal.getTime();
        }

        return dt;
    }
}
