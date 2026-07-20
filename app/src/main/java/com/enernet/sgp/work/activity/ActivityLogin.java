package com.enernet.sgp.work.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.CaPref;
import com.enernet.sgp.work.DialogConfirm;
import com.enernet.sgp.work.DialogYn;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;
import com.enernet.sgp.work.api.StringUtil;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ActivityLogin extends Activity_ implements IaResultHandler {

    private EditText m_etWorkerId;
    private EditText m_etPassword;

    //private Context m_Context;
    private CaPref m_Pref;

    public String m_strWorkerId;
    public String m_strPassword;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        //m_Context=getApplicationContext();
       m_Pref=new CaPref(this);

       m_etWorkerId=findViewById(R.id.etWorkerId);
       m_etPassword=findViewById(R.id.etPassword);

       String strWorkIdSaved=m_Pref.getValue(CaPref.PREF_WORKER_ID, "");
       if (!strWorkIdSaved.equals("")) m_etWorkerId.setText(strWorkIdSaved);

        String strPasswordSaved=m_Pref.getValue(CaPref.PREF_PASSWORD, "" );
        if (!strPasswordSaved.equals("")) m_etPassword.setText(strPasswordSaved);

        getPushId();
    }

    @Override
    public void onBackPressed() {
        Log.i("Login", "onBackPressed called...");
        super.onBackPressed();

    }

    public void onClickBtnLogin(View v) {
        m_strWorkerId=m_etWorkerId.getText().toString();
        m_strPassword=m_etPassword.getText().toString();

        //String strPwdEnc= CaAes256.encrypt(m_strPassword);
        //String strPwdDec= CaAes256.decrypt(strPwdEnc);

        //Log.i("AES256", "enc="+strPwdEnc);
        //Log.i("AES256", "dec="+strPwdDec);

        if (m_strWorkerId.isEmpty() || m_strPassword.isEmpty()) {
            DialogConfirm dlg = new DialogConfirm(this, R.layout.dialog_confirm, "아이디와 비밀번호를 입력해 주세요");

            dlg.m_ClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();
                }
            };
            dlg.show();
        }
        else {
            CaApplication.m_Engine.CheckLogin(m_strWorkerId, m_strPassword, this, this);
        }

    }

    public void onClickBtnSubscribe(View v) {
        Intent it = new Intent(this, ActivityAuth.class);
        startActivity(it);
    }

    public void getPushId() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                if (task.isSuccessful()) {
                    String strToken = task.getResult();
                    CaApplication.m_Info.m_strDeviceId=strToken;
                }

            }
        });

    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object == null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_CHECK_LOGIN:
                onResultCheckLogin(Result);
                break;

            case CaEngine.CB_GET_WORKER_INFO:
                onResultGetWorkerInfo(Result);
                break;

            default:
                Log.i("Login", "Unknown type result received");
                break;
        }

    }

    public void onResultCheckLogin(CaResult Result) {
        try {
            JSONObject jo=Result.object;
            boolean bIdPasswordOk=jo.getBoolean("is_id_password_ok");

            if (bIdPasswordOk) {
                m_Pref.setValue(CaPref.PREF_WORKER_ID, m_strWorkerId);
                m_Pref.setValue(CaPref.PREF_PASSWORD, m_strPassword);

                boolean bNewVersionAvailable=jo.getBoolean("is_new_version_available");

                CaApplication.m_Info.m_strWorkerId = m_strWorkerId;
                CaApplication.m_Info.m_nSeqWorker=jo.getInt("seq_worker_found");
                CaApplication.m_Info.m_strPassword = m_strPassword;

                CaApplication.m_Engine.GetWorkerInfo(CaApplication.m_Info.m_nSeqWorker, this, this);

            }
            else {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "아이디와 비밀번호를 확인해 주세요.");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();
                    }
                };
                dlg.show();
            }

        }
        catch (JSONException e) {
            e.printStackTrace();
        }

    }

    public void onResultGetWorkerInfo(CaResult Result) {
        try {
            JSONObject jo=Result.object;
            JSONObject joWorkerInfo=jo.getJSONObject("worker_info");
            CaApplication.m_Info.m_strWorkerId=joWorkerInfo.getString("worker_id");
            CaApplication.m_Info.m_strWokerName=joWorkerInfo.getString("worker_name");
            CaApplication.m_Info.m_strWorkerPhone=joWorkerInfo.getString("worker_phone");
            CaApplication.m_Info.m_strWorkerMail=joWorkerInfo.getString("worker_mail");
            CaApplication.m_Info.m_bDirector=(joWorkerInfo.getInt("is_director")==1);
            CaApplication.m_Info.m_strCompanyName=joWorkerInfo.getString("company_name");
            CaApplication.m_Info.m_strCompanyPhone=joWorkerInfo.getString("company_phone");
            CaApplication.m_Info.m_nSeqSiteCurr=joWorkerInfo.getInt("seq_site_curr");
            CaApplication.m_Info.m_strSiteName=joWorkerInfo.getString("site_name");
            CaApplication.m_Info.m_strSiteCode=joWorkerInfo.getString("site_code");
            CaApplication.m_Info.m_strSiteAddress=joWorkerInfo.getString("site_address");
            CaApplication.m_Info.m_strSitePhone=joWorkerInfo.getString("site_phone");
            CaApplication.m_Info.m_strSiteUrlTerms=joWorkerInfo.getString("site_url_terms");
            CaApplication.m_Info.m_dxSite=joWorkerInfo.getDouble("site_dx");
            CaApplication.m_Info.m_dySite=joWorkerInfo.getDouble("site_dy");
            CaApplication.m_Info.m_nSiteReadDay=joWorkerInfo.getInt("site_read_day");
            CaApplication.m_Info.m_nSiteBuiltYear=joWorkerInfo.getInt("site_built_year");
            CaApplication.m_Info.m_nSiteBuiltMonth=joWorkerInfo.getInt("site_built_month");
            CaApplication.m_Info.m_nCountSiteDong=joWorkerInfo.getInt("count_site_dong");
            CaApplication.m_Info.m_nCountSiteHo=joWorkerInfo.getInt("count_site_ho");

            String strTimeLastLogin=joWorkerInfo.getString("time_last_login");
            CaApplication.m_Info.m_dtLasLogin=parseDate(strTimeLastLogin);
            String strTimeLastLogout=joWorkerInfo.getString("time_last_logout");
            CaApplication.m_Info.m_dtLasLogout=parseDate(strTimeLastLogout);

            Context ctx=this.getApplicationContext();

            Intent it = new Intent(this, ActivityMain.class);
            startActivity(it);

        }
        catch (JSONException e) {
            e.printStackTrace();
        }
    }


}