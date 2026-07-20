package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.DialogConfirm;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;
import com.enernet.sgp.work.data.CaDcu;
import com.enernet.sgp.work.data.CaHo;
import com.enernet.sgp.work.data.CaInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ActivitySetting extends Activity_ implements IaResultHandler {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
/*
        TextView tvNameSetting=findViewById(R.id.tvNameSetting);
        TextView tvIdSetting=findViewById(R.id.tvIdSetting);
        TextView tvPhoneSetting=findViewById(R.id.tvPhoneSetting);
        TextView tvMailSetting=findViewById(R.id.tvMailSetting);
        TextView tvCompanySetting=findViewById(R.id.tvCompanySetting);

        tvNameSetting.setText("이름 : " + CaApplication.m_Info.m_strWokerName);
        tvIdSetting.setText("아이디 : " + CaApplication.m_Info.m_strWorkerId);

        String strPhone= CaInfo.getDecoPhoneNumber(CaApplication.m_Info.m_strWorkerPhone);
        tvPhoneSetting.setText("전화 : " + strPhone);

        tvMailSetting.setText("이메일 : " + CaApplication.m_Info.m_strWorkerMail);
        tvCompanySetting.setText("소속회사 : " + CaApplication.m_Info.m_strCompanyName);
*/

        CaApplication.m_Engine.GetWorkerInfo(CaApplication.m_Info.m_nSeqWorker, this, this);
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    public void onClickBtnBack(View v) {
        finish();
    }

    public void onClickBtnMain(View v) {
        Intent it = new Intent(this, ActivityMain.class);
        startActivity(it);
    }

    public void onClickBtnChangePassword(View v) {
        Intent it = new Intent(this, ActivityChangePassword.class);
        startActivity(it);
    }

    public void onClickBtnUrlTerms(View v) {
        Intent it = new Intent(this, ActivityUrlTerms.class);
        startActivity(it);
    }

    public void onClickBtnGetHoInfoByMid(View v) {
        EditText etMid=findViewById(R.id.etMid);
        String strMid=etMid.getText().toString();

        CaApplication.m_Engine.GetHoInfoByMid(strMid, this, this);
    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_WORKER_INFO:
                onResultGetWorkerInfo(Result);
                break;

            case CaEngine.CB_GET_HO_INFO_BY_MID:
                onResultGetHoInfoByMid(Result);
                break;

            default:
                Log.i("Setting", "Unknown type result received");
                break;
        }
    }

    public void onResultGetWorkerInfo(CaResult Result) {
        try {
            JSONObject jo = Result.object;
            JSONObject joWorkerInfo=jo.getJSONObject("worker_info");

            CaApplication.m_Info.m_strWorkerId=joWorkerInfo.getString("worker_id");
            CaApplication.m_Info.m_strWokerName=joWorkerInfo.getString("worker_name");
            CaApplication.m_Info.m_strWorkerPhone=joWorkerInfo.getString("worker_phone");
            CaApplication.m_Info.m_strWorkerMail=joWorkerInfo.getString("worker_mail");
            CaApplication.m_Info.m_bDirector=(joWorkerInfo.getInt("is_director")==1);
            CaApplication.m_Info.m_strCompanyName=joWorkerInfo.getString("company_name");
            CaApplication.m_Info.m_strCompanyPhone=joWorkerInfo.getString("company_phone");

            TextView tvNameSetting=findViewById(R.id.tvNameSetting);
            TextView tvIdSetting=findViewById(R.id.tvIdSetting);
            TextView tvPhoneSetting=findViewById(R.id.tvPhoneSetting);
            TextView tvMailSetting=findViewById(R.id.tvMailSetting);
            TextView tvCompanySetting=findViewById(R.id.tvCompanySetting);

            if (CaApplication.m_Info.m_bDirector) {
                tvNameSetting.setText("이름 : " + CaApplication.m_Info.m_strWokerName + " (관리자)");
            }
            else {
                tvNameSetting.setText("이름 : " + CaApplication.m_Info.m_strWokerName);
            }

            tvIdSetting.setText("아이디 : " + CaApplication.m_Info.m_strWorkerId);

            String strPhone= CaInfo.getDecoPhoneNumber(CaApplication.m_Info.m_strWorkerPhone);
            tvPhoneSetting.setText("전화 : " + strPhone);

            tvMailSetting.setText("이메일 : " + CaApplication.m_Info.m_strWorkerMail);
            tvCompanySetting.setText("소속회사 : " + CaApplication.m_Info.m_strCompanyName);

            int nCountMeter=joWorkerInfo.getInt("count_meter");
            int nCountDcu=joWorkerInfo.getInt("count_dcu");
            int nCountPlc=joWorkerInfo.getInt("count_plc");

            int nCountImageMeter=joWorkerInfo.getInt("count_image_meter");
            int nCountImageDcu=joWorkerInfo.getInt("count_image_dcu");
            int nCountImagePlc=joWorkerInfo.getInt("count_image_plc");

            TextView tvCountMeterSetting=findViewById(R.id.tvCountMeterSetting);
            TextView tvCountDcuSetting=findViewById(R.id.tvCountDcuSetting);
            TextView tvCountPlcSetting=findViewById(R.id.tvCountPlcSetting);

            tvCountMeterSetting.setText("내가 설치한 계량기 : " + nCountMeter + " (사진 : " + nCountImageMeter + ")");
            tvCountDcuSetting.setText("내가 설치한 DCU : " + nCountDcu+ " (사진 : " + nCountImageDcu + ")");
            tvCountPlcSetting.setText("내가 설치한 동간 PLC : " + nCountPlc+ " (사진 : " + nCountImagePlc + ")");
        }
        catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void onResultGetHoInfoByMid(CaResult Result) {
        try {
            JSONObject jo = Result.object;

            int nResult=jo.getInt("result_code");
            if (nResult==0) {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "설치되지 않은 계량기입니다");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();
                    }
                };
                dlg.show();
            }
            else {
                JSONObject joHoInfo=jo.getJSONObject("ho_info");

                String strSiteName=joHoInfo.getString("site_name");
                String strDongName=joHoInfo.getString("dong_name");
                String strHoName=joHoInfo.getString("ho_name");

                int nSeqSite=joHoInfo.getInt("seq_site");
                int nSeqDong=joHoInfo.getInt("seq_dong");
                int nSeqHo=joHoInfo.getInt("seq_ho");
                int nSeqMeter=joHoInfo.getInt("seq_meter");

                Intent it=new Intent(getApplicationContext(), ActivityInstallMeter.class);

                it.putExtra("seq_ho", nSeqHo);
                startActivity(it);
            }

        }
        catch (JSONException e) {
            e.printStackTrace();
        }
    }

}