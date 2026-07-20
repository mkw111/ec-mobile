package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.DialogConfirm;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;

public class ActivityInsertMeterUnknown extends Activity_ implements IaResultHandler {

    String m_strMidUnknown="";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_insert_meter_unknown);

        Intent it=getIntent();
        m_strMidUnknown=it.getStringExtra("mid_unknown");

        TextView tvMidUnknown=findViewById(R.id.tvMidUnknown);
        tvMidUnknown.setText(m_strMidUnknown);
    }

    public void onClickBtnBack(View v) {
        finish();
    }

    public void onClickBtnInsertMeterUnknown(View v) {
        CaApplication.m_Engine.InsertMeterUnknown(m_strMidUnknown, CaApplication.m_Info.m_nSeqWorker, this, this);
    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_INSERT_METER_UNKNOWN:
                onResultInsertMeterUnknown(Result);
                break;

            default:
                Log.i("InsertMeterUnknown", "Unknown type result received");
                break;
        }
    }

    public void onResultInsertMeterUnknown(CaResult Result) {
        DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "미등록 계량기 보고를 완료했습니다");
        dlg.m_ClickListener=new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();
                finish();
            }
        };
        dlg.show();
    }

}