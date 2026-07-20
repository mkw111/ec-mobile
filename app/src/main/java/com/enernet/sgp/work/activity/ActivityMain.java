package com.enernet.sgp.work.activity;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.TextView;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.DialogYn;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.data.CaInfo;
import android.content.pm.PackageManager.NameNotFoundException;

public class ActivityMain extends Activity_ {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i("Main", "onCreate called");

        setContentView(R.layout.activity_main);

        TextView tvVersion=findViewById(R.id.tvVersion);
        tvVersion.setText(getVersion());

        if (PreferenceManager.getDefaultSharedPreferences(this)
                .getBoolean("request_permissions", true) &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            startActivity(new Intent(this, ActivityPermission.class));
            finish();
            return;
        }

        if (CaApplication.m_Info.m_nSeqSiteCurr==0) {
            Intent nextIntent = new Intent(getApplicationContext(), ActivitySelectSite.class);
            startActivity(nextIntent);
        }
    }

    private String getVersion()
    {
        String version = "";
        try {
            PackageInfo packageInfo = this.getPackageManager().getPackageInfo(this.getPackageName(), 0);
            version = packageInfo.versionName;
            version += " ";
        }
        catch (NameNotFoundException e) {
            e.printStackTrace();
        }

        System.out.println("version : " + version);
        return version;
    }

    @Override
    public void onStart() {
        super.onStart();

        Log.i("Main", "onStart called");
    }

    @Override
    public void onBackPressed() {
        Log.i("Main", "onBackPressed called...");
      //  super.onBackPressed();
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

    @Override
    public void onResume() {
        super.onResume();

        Log.i("Main", "onResume called");

        TextView tvSiteName=findViewById(R.id.tvMainSiteName);
        TextView tvSiteCode=findViewById(R.id.tvMainSiteInfo1);
        TextView tvSitePhone=findViewById(R.id.tvMainSiteInfo2);
        TextView tvSiteDongHo=findViewById(R.id.tvMainSiteInfo3);
        TextView tvSiteAddress=findViewById(R.id.tvMainSiteInfo4);

        tvSiteName.setText(CaApplication.m_Info.m_strSiteName);
        tvSiteCode.setText("단지코드 : " + CaApplication.m_Info.m_strSiteCode);

        String strSitePhone=CaInfo.getDecoPhoneNumber(CaApplication.m_Info.m_strSitePhone);
        tvSitePhone.setText("관리실 : " + strSitePhone);

        tvSiteDongHo.setText("동 : " + CaApplication.m_Info.m_nCountSiteDong + " 개      호 : " + CaApplication.m_Info.m_nCountSiteHo + " 개");
        tvSiteAddress.setText("주소 : " + CaApplication.m_Info.m_strSiteAddress);

    }

    @Override
    public void onRestart() {
        super.onRestart();

        Log.i("Main", "onRestart called...");
    }

    @Override
    public void onPause() {
        super.onPause();

        Log.i("Main", "onPause called...");
    }

    @Override
    public void onStop() {
        super.onStop();

        Log.i("Main", "onStop called...");
    }

    public void onClickLoTop(View v) {
        Intent it = new Intent(this, ActivitySelectSite.class);
        startActivity(it);
    }

    public void onClickLo1Left(View v) {
        Intent it = new Intent(this, ActivityInstallMeterList.class);
        startActivity(it);
    }

    public void onClickLo1Right(View v) {
        Intent it = new Intent(this, ActivityInstallDcuList.class);
        startActivity(it);
    }

    public void onClickLo2Left(View v) {
        Intent it = new Intent(this, ActivityInstallPlcList.class);
        startActivity(it);
    }

    public void onClickLo2Right(View v) {
        Intent it = new Intent(this, ActivityHistory.class);
        startActivity(it);
    }

    public void onClickLo3Left(View v) {
        Intent it = new Intent(this, ActivityNoticeList.class);
        startActivity(it);
    }

    public void onClickLo3Right(View v) {
        Intent it = new Intent(this, ActivitySetting.class);
        startActivity(it);
    }

}