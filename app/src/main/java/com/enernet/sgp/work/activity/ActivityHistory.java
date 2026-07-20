package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;
import com.enernet.sgp.work.data.CaDcu;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ActivityHistory extends Activity_ implements IaResultHandler {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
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

    public void onClickBtnHistoryMeter(View v) {
        Intent it = new Intent(this, ActivityHistoryMeter.class);
        startActivity(it);
    }

    public void onClickBtnHistoryDcu(View v) {
        Intent it = new Intent(this, ActivityHistoryDcu.class);
        startActivity(it);
    }

    public void onClickBtnHistoryPlc(View v) {
       Intent it = new Intent(this, ActivityHistoryPlc.class);
       startActivity(it);
    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_DCU_LIST_BY_WORKER:
            //    onResultGetDcuListByWorker(Result);
                break;

            default:
                Log.i("HistoryDcu", "Unknown type result received");
                break;
        }
    }


}