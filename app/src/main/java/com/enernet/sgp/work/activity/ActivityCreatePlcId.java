package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.DialogConfirm;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;

import org.json.JSONException;
import org.json.JSONObject;

public class ActivityCreatePlcId extends Activity_ implements IaResultHandler {

    final ActivityCreatePlcId This = this;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_plc_id);

        Intent it=getIntent();
        CaApplication.m_Info.m_Plc.m_nSeqPlc=it.getIntExtra("seq_plc", -1);
        CaApplication.m_Engine.GetPlcInfo(CaApplication.m_Info.m_Plc.m_nSeqPlc, this, this);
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

    public void onClickBtnCreatePlcId(View v) {
        EditText etPlcId=findViewById(R.id.etPlcId);
        String strPlcId=etPlcId.getText().toString();

        if (strPlcId.isEmpty()) {
            DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "PLC ID를 입력하세요.");
            dlg.m_ClickListener=new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();
                }
            };
            dlg.show();
        }
        else {
            CaApplication.m_Engine.CreatePlcId(CaApplication.m_Info.m_nSeqSiteCurr, CaApplication.m_Info.m_nSeqWorker, strPlcId, this, this);
        }
    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_CREATE_PLC_ID:
                onResultCreatePlcId(Result);
                break;

            default:
                Log.i("CreatePlcId", "Unknown type result received");
                break;
        }
    }

    public void onResultCreatePlcId(CaResult Result) {
        try {
            JSONObject jo = Result.object;
            int nSeqPlc=jo.getInt("seq_plc");

            if (nSeqPlc>0) {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "PLC ID가 만들어졌습니다. 목록으로 이동합니다.");
                dlg.m_ClickListener=new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dlg.dismiss();
                        finish();

                        Intent it = new Intent(This, ActivityInstallPlcList.class);
                        startActivity(it);
                    }
                };
                dlg.show();
            }
            else {
                DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "이미 등록된 PLC ID 입니다. 다시 입력하세요.");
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