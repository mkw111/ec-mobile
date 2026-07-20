package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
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

public class ActivityChangePassword extends Activity_ implements IaResultHandler {

    public String m_strPasswordNew="";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);
    }

    public void onClickBtnMain(View v) {
        Intent it = new Intent(this, ActivityMain.class);
        startActivity(it);
    }

    public void onClickBtnChangePassword(View v) {
        EditText etPasswordOld=findViewById(R.id.etPasswordOld);
        EditText etPasswordNew=findViewById(R.id.etPasswordNew);
        EditText etPasswordNewConfirm=findViewById(R.id.etPasswordNewConfirm);

        String strPasswordOld=etPasswordOld.getText().toString();
        m_strPasswordNew=etPasswordNew.getText().toString();
        String strPasswordNewConfirm=etPasswordNewConfirm.getText().toString();

        String strDlgMessage="";

        if (strPasswordOld.isEmpty()) strDlgMessage="현재 비밀번호를 입력하세요";
        else if (strPasswordOld.compareTo(CaApplication.m_Info.m_strPassword)!=0)
        {
            strDlgMessage="현재 비밀번호를 정확히 입력해 주세요";
        }

        if (m_strPasswordNew.isEmpty() || strPasswordNewConfirm.isEmpty()) strDlgMessage="새 비밀번호와 확인 비밀번호를 모두 입력해 주세요";
        else {
            if (!m_strPasswordNew.equals(strPasswordNewConfirm)) {
                strDlgMessage="새 비밀번호와 확인 비밀번호가 서로 다릅니다. 다시 입력해 주세요";
            }

        }

        if (strDlgMessage.isEmpty()) {
            CaApplication.m_Engine.ChangePassword(CaApplication.m_Info.m_nSeqWorker, m_strPasswordNew, this, this);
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
            case CaEngine.CB_CHANGE_PASSWORD:
                onResultChangePassword(Result);
            break;

            default:
                Log.i("ChangePassword", "Unknown type result received");
                break;
        }
    }

    public void onResultChangePassword(CaResult Result) {
        try {
            JSONObject jo=Result.object;
            int nSeqWorker=jo.getInt("seq_worker");

            if (nSeqWorker==0) {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "비밀번호 변경에 실패했습니다");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();
                    }
                };
                dlg.show();
            }
            else {
                CaApplication.m_Info.m_strPassword=m_strPasswordNew;

                CaPref pref = new CaPref(getApplicationContext());
                pref.setValue(CaPref.PREF_PASSWORD, m_strPasswordNew);

                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "비밀번호 변경에 성공했습니다");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final Context Ctx=getApplicationContext();
                        CaPref pref = new CaPref(Ctx);

                        pref.setValue(CaPref.PREF_PASSWORD, "");

                        dlg.dismiss();
                        finish();

                    }
                };
                dlg.show();
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

}