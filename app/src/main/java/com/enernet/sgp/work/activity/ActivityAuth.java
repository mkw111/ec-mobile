package com.enernet.sgp.work.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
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

public class ActivityAuth extends Activity_ implements IaResultHandler {
    public CountDownTimer m_timer;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

    }

    public void onClickBtnRequestAuthCode(View v) {
        EditText etName=findViewById(R.id.etNameAuth);
        String strName=etName.getText().toString();

        EditText etPhone=findViewById(R.id.etPhoneAuth);
        String strPhone=etPhone.getText().toString();

        if (strName.isEmpty() || strPhone.isEmpty()) {
            String strDlgMessage="이름과 휴대전화 번호를 입력하세요";
            DialogConfirm dlg = new DialogConfirm(this, R.layout.dialog_confirm, strDlgMessage);
            dlg.m_ClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();
                }
            };
            dlg.show();
        }
        else {
            CaApplication.m_Engine.RequestAuthCode(strName, strPhone, this, this);
        }
    }

    public void onClickBtnSubscribe(View v) {
      //  Intent it = new Intent(this, ActivitySubscribe.class);
       // startActivity(it);

        EditText etPhone=findViewById(R.id.etPhoneAuth);
        String strPhone=etPhone.getText().toString();

        EditText etAuthCode=findViewById(R.id.etAuthCode);
        String strAuthCode=etAuthCode.getText().toString();

        if (strPhone.isEmpty() || strAuthCode.isEmpty()) {
            String strDlgMessage="휴대전화 번호와 인증번호를 입력하세요";
            DialogConfirm dlg = new DialogConfirm(this, R.layout.dialog_confirm, strDlgMessage);
            dlg.m_ClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();
                }
            };
            dlg.show();
            return;
        }

        if (strAuthCode.length() !=6) {
            String strDlgMessage="인증번호는 6자리입니다. 문자로 전송된 인증번호를 입력해 주세요.";
            DialogConfirm dlg = new DialogConfirm(this, R.layout.dialog_confirm, strDlgMessage);
            dlg.m_ClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();
                }
            };
            dlg.show();
            return;
        }

        int nAuthCode=Integer.parseInt(strAuthCode);
        CaApplication.m_Engine.CheckAuthCode(strPhone, nAuthCode,this, this);
    }

    public void startAuthCodeTimer() {
        int nSecTotal=180;

        m_timer=new CountDownTimer(nSecTotal*1000, 1000) {
            public void onTick(long millisUntilFinished) {
                long nSecRemained=millisUntilFinished / 1000;
                long nMin=nSecRemained / 60;
                long nSec=nSecRemained % 60;

                String strTime=String.format("%d : %02d", nMin, nSec);
                TextView tvTimer=findViewById(R.id.tvTimer);
                tvTimer.setText("제한시간 " + strTime );
            }

            public void onFinish() {
                TextView tvTimer=findViewById(R.id.tvTimer);
                tvTimer.setText("제한시간 초과");
            }
        };

        m_timer.start();
    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_REQUEST_AUTH_CODE:
                onResultRequestAuthCode(Result);
                break;

            case CaEngine.CB_CHECK_AUTH_CODE:
                onResultCheckAuthCode(Result);
                break;

            default:
                Log.i("Auth", "Unknown type result received");
                break;
        }
    }

    public void onResultRequestAuthCode(CaResult Result) {
        try {
            JSONObject jo=Result.object;
            int nResultCode=jo.getInt("result_code");

            if (nResultCode==-1) {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "등록되지 않은 이름과 휴대전화 번호입니다. 스마트전력 운영팀에 문의하세요.");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();
                    }
                };
                dlg.show();
            }
            else if (nResultCode==-2) {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "동일한 휴대전화 번호로 이미 가입되어 있습니다. 로그인하세요.");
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
            else if (nResultCode==1) {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "문자로 전송된 인증번호 6자리를 입력해 주세요");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();
                        startAuthCodeTimer();
                    }
                };
                dlg.show();
            }
            else {
                Log.i("RequestAuthCode", "unknown result_code received");
            }

        }
        catch (JSONException e) {
            e.printStackTrace();
        }

    }

    public void onResultCheckAuthCode(CaResult Result) {
        try {
            JSONObject jo=Result.object;
            int nResultCode=jo.getInt("result_code");

            String strDlgMessage="";

            if (nResultCode==-1) {
                strDlgMessage = "인증번호가 일치하지 않습니다. 인증번호를 다시 요청하세요.";
            }
            else if (nResultCode==-2) {
                strDlgMessage = "인증번호 요청을 하지 않으셨습니다. 인증번호를 다시 요청하세요.";
            }
            else if (nResultCode==-3) {
                strDlgMessage = "입력 제한 시간을 초과했습니다. 인증번호를 다시 요청하세요.";
            }

            if (strDlgMessage.isEmpty()) {
                EditText etName=findViewById(R.id.etNameAuth);
                CaApplication.m_Info.m_strWokerName=etName.getText().toString();

                EditText etPhone=findViewById(R.id.etPhoneAuth);
                CaApplication.m_Info.m_strWorkerPhone=etPhone.getText().toString();

                Intent it = new Intent(this, ActivitySubscribe.class);
                startActivity(it);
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
        catch (JSONException e) {
            e.printStackTrace();
        }

    }

}