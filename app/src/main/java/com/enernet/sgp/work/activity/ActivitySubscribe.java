package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.CaPref;
import com.enernet.sgp.work.DialogConfirm;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;

import org.json.JSONException;
import org.json.JSONObject;

public class ActivitySubscribe extends Activity_ implements IaResultHandler {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscribe);
    }

    public void onClickBtnCreateWorker(View v) {
        EditText etId=findViewById(R.id.etIdSubs);
        EditText etPassword1=findViewById(R.id.etPassword1);
        EditText etPassword2=findViewById(R.id.etPassword2);

        String strId=etId.getText().toString();
        String strPassword1=etPassword1.getText().toString();
        String strPassword2=etPassword2.getText().toString();

        String strDlgMessage="";

        if (strId.isEmpty()) strDlgMessage="아이디를 입력하세요";

        if (strPassword1.isEmpty() || strPassword2.isEmpty()) strDlgMessage="비밀번호와 확인 비밀번호를 모두 입력해 주세요";
        else {
            if (!strPassword1.equals(strPassword2)) {
                strDlgMessage="비밀번호와 확인 비밀번호가 서로 다릅니다. 다시 입력해 주세요";
            }
        }

        if (strPassword1.length()<6) strDlgMessage="비밀번호는 6자리 이상으로 입력하세요.";

        if (strDlgMessage.isEmpty()) {
            CaApplication.m_Engine.CreateWorker(strId, strPassword1, CaApplication.m_Info.m_strWorkerPhone, this, this);
        }
        else {
            DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, strDlgMessage);
            dlg.m_ClickListener=new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();
                }
            };
            dlg.show();
        }

    }


    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_CREATE_WORKER:
                onResultCreateWorker(Result);
                break;

            default:
                Log.i("Auth", "Unknown type result received");
                break;
        }
    }

    public void onResultCreateWorker(CaResult Result) {
        try {
            JSONObject jo=Result.object;
            int nSeqWorker=jo.getInt("seq_worker_created");

            if (nSeqWorker>0) {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "회원 가입에 성공했습니다. 로그인하세요.");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();

                        final Context Ctx=getApplicationContext();
                        CaPref pref = new CaPref(Ctx);

                        pref.setValue(CaPref.PREF_WORKER_ID, "");
                        pref.setValue(CaPref.PREF_PASSWORD, "");

                        Intent it = new Intent(Ctx, ActivityLogin.class);
                        startActivity(it);
                        finish();
                    }
                };
                dlg.show();
            }
            else {
                String strMessage;

                if (nSeqWorker==-1) strMessage="사용중인 아이디이거나 다른 아이디로 등록된 전화번호입니다.";
                else strMessage="보안서약서에 제공한 정보와 일치하지 않습니다.";

                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, strMessage);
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

}