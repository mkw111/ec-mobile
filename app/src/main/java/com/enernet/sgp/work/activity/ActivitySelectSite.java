package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.DialogConfirm;
import com.enernet.sgp.work.MySpinnerAdapter;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;
import com.enernet.sgp.work.data.CaInfo;
import com.enernet.sgp.work.data.CaSite;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.util.ArrayList;

public class ActivitySelectSite extends AppCompatActivity  implements IaResultHandler {
    final ActivitySelectSite This = this;
    public int m_nSeqSiteSelected=0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_site);

        CaApplication.m_Engine.GetSiteList(this, this);
    }

    public void onClickBtnMain(View v) {
     //   Intent it = new Intent(this, ActivityMain.class);
     //   startActivity(it);
        requestSelectSiteBeforeFinish();
    }

    @Override
    public void onBackPressed() {
        requestSelectSiteBeforeFinish();
    }

    public void onClickBtnBack(View v) {
        requestSelectSiteBeforeFinish();
    }

    public void requestSelectSiteBeforeFinish() {
        if (CaApplication.m_Info.m_nSeqSiteCurr==0) {
            DialogConfirm dlg = new DialogConfirm(this, R.layout.dialog_confirm, "아파트 단지를 선택하십시요.");
            dlg.m_ClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();

                }
            };
            dlg.show();
        }
        else {
            finish();
        }
    }

    public void onClickBtnSetWorkerSite(View v) {
        if (m_nSeqSiteSelected==0) {
            DialogConfirm dlg=new DialogConfirm(this, R.layout.dialog_confirm, "아파트 단지를 선택하고 버튼을 눌러 주세요");
            dlg.m_ClickListener=new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dlg.dismiss();
                }
            };
            dlg.show();
        }
        else {
            CaApplication.m_Engine.SetWorkerSite(CaApplication.m_Info.m_nSeqWorker, m_nSeqSiteSelected, this, this);
        }

    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_SITE_LIST:
                onResultGetSiteList(Result);
                break;

            case CaEngine.CB_SET_WORKER_SITE:
                onResultSetWorkerSite(Result);
                break;

            default:
                Log.i("ChangePassword", "Unknown type result received");
                break;
        }
    }

    public void onResultGetSiteList(CaResult Result) {
        try {
            JSONObject jo=Result.object;
            JSONArray jaSite=jo.getJSONArray("list_site");
            CaApplication.m_Info.setSiteList(jaSite);
        }
        catch (JSONException e) {
            e.printStackTrace();
        }

        ArrayList<String> planets = new ArrayList<>();

        String strSiteCurr="";
        CaSite siteCurr=null;
        for (CaSite site : CaApplication.m_Info.m_alSite) {
            String strSite;
            if (site.m_nSeqSite==-1) {
                strSite=site.m_strSiteName;
            }
            else {
                strSite=site.m_strSiteName + " / " + site.m_strSiteCode;
            }

            planets.add(strSite);

            if (site.m_nSeqSite == CaApplication.m_Info.m_nSeqSiteCurr) {
                strSiteCurr=strSite;
                siteCurr=site;
            }
        }

        // prepare spinner
        Spinner sp=findViewById(R.id.spSite);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, planets);
        sp.setAdapter(adapter);

        int nPositionSiteCurr=adapter.getPosition(strSiteCurr);
        sp.setSelection(nPositionSiteCurr, false);
        if (siteCurr != null) setSiteInfo(siteCurr);

        sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {

                String strAll=parent.getItemAtPosition(position).toString();
                int nIndex=strAll.indexOf('/');
                String strSiteCode=strAll.substring(nIndex+1);
                strSiteCode=strSiteCode.trim();

                ((TextView)parent.getChildAt(0)).setTextColor(Color.WHITE);

                CaSite site=CaApplication.m_Info.findSite(strSiteCode);
                if (site==null) {
                    return;
                }

                m_nSeqSiteSelected = site.m_nSeqSite;
                setSiteInfo(site);
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {

            }
        });

    }

    public void setSiteInfo(CaSite site) {
        TextView tv1=findViewById(R.id.tvSelectSite1);
        TextView tv2=findViewById(R.id.tvSelectSite2);
        TextView tv3=findViewById(R.id.tvSelectSite3);
        TextView tv4=findViewById(R.id.tvSelectSite4);
        TextView tv5=findViewById(R.id.tvSelectSite5);

        tv1.setText("단지코드 : " + site.m_strSiteCode);

        String strPhone= CaInfo.getDecoPhoneNumber(site.m_strSitePhone);
        tv2.setText("관리실 : " + strPhone);

        tv3.setText(site.m_strAddress);
        tv4.setText("# 동 : " + site.m_nCountDong);
        tv5.setText("# 호 : " + site.m_nCountHo);
    }

    public void onResultSetWorkerSite(CaResult Result) {

        try {
            JSONObject jo=Result.object;
            JSONObject joSiteInfo=jo.getJSONObject("site_info");

            CaApplication.m_Info.m_nSeqSiteCurr=joSiteInfo.getInt("seq_site");
            CaApplication.m_Info.m_strSiteName=joSiteInfo.getString("site_name");
            CaApplication.m_Info.m_strSiteCode=joSiteInfo.getString("site_code");
            CaApplication.m_Info.m_strSiteAddress=joSiteInfo.getString("site_address");
            CaApplication.m_Info.m_dxSite=joSiteInfo.getDouble("site_dx");
            CaApplication.m_Info.m_dySite=joSiteInfo.getDouble("site_dy");
            CaApplication.m_Info.m_nSiteReadDay=joSiteInfo.getInt("site_read_day");
            CaApplication.m_Info.m_nSiteBuiltYear=joSiteInfo.getInt("site_built_year");
            CaApplication.m_Info.m_nSiteBuiltMonth=joSiteInfo.getInt("site_built_month");
            CaApplication.m_Info.m_strSitePhone=joSiteInfo.getString("site_phone");
            CaApplication.m_Info.m_strSiteUrlTerms=joSiteInfo.getString("site_url_terms");
            CaApplication.m_Info.m_nCountSiteDong=joSiteInfo.getInt("count_site_dong");
            CaApplication.m_Info.m_nCountSiteHo=joSiteInfo.getInt("count_site_ho");

            CaApplication.m_Info.m_nSeqDongSelected=0;
            CaApplication.m_Info.m_Ho.clearHo();
            CaApplication.m_Info.m_alHo.clear();

            CaApplication.m_Info.m_Dcu.clearDcu();
            CaApplication.m_Info.m_alDcu.clear();

        }
        catch (JSONException e) {
            e.printStackTrace();
        }

        finish();
    }

}