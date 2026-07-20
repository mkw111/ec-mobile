package com.enernet.sgp.work.activity;

import androidx.core.content.ContextCompat;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;
import com.enernet.sgp.work.data.CaDcu;
import com.enernet.sgp.work.data.CaPlc;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ActivityInstallPlcList extends Activity_ implements IaResultHandler {

    public ActivityInstallPlcList.PlcAdapter m_AdapterPlc;

    private class ViewHolder {
        public int m_nSeqPlc;
        public TextView m_tvPlcId;
        public TextView m_tvPlcInfo;
    }

    private class PlcAdapter extends BaseAdapter {

        public PlcAdapter() {
            super();
        }

        @Override
        public int getCount() {
            return CaApplication.m_Info.m_alPlc.size();
        }

        @Override
        public Object getItem(int position) {
            return CaApplication.m_Info.m_alPlc.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ActivityInstallPlcList.ViewHolder holder;
            if (convertView == null) {
                holder = new ActivityInstallPlcList.ViewHolder();

                LayoutInflater inflater = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.list_item_plc, null);

                holder.m_tvPlcId = convertView.findViewById(R.id.tvPlcId);
                holder.m_tvPlcInfo = convertView.findViewById(R.id.tvPlcInfo);

                convertView.setTag(holder);
            }
            else {
                holder = (ActivityInstallPlcList.ViewHolder) convertView.getTag();
            }

            final CaPlc plc = CaApplication.m_Info.m_alPlc.get(position);

            holder.m_nSeqPlc=plc.m_nSeqPlc;
            holder.m_tvPlcId.setText(plc.m_strPlcId);
            holder.m_tvPlcInfo.setText(plc.m_strInfo);

            if (plc.m_nSeqWorker==0) {
                holder.m_tvPlcId.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_not_installed));
                holder.m_tvPlcInfo.setText("");
            }
            else {
                if (CaApplication.m_Info.m_nSeqWorker==plc.m_nSeqWorker) {
                    holder.m_tvPlcId.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_my_work));
                }
                else {
                    holder.m_tvPlcId.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_plain));
                }

                holder.m_tvPlcInfo.setText(plc.m_strInfo);
            }

            return convertView;
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_install_plc_list);

        TextView tvSiteName=findViewById(R.id.tvSiteNameInPlcList);
        tvSiteName.setText(CaApplication.m_Info.m_strSiteName);

        ListView lv=findViewById(R.id.lvPlc);
        m_AdapterPlc=new ActivityInstallPlcList.PlcAdapter();
        lv.setAdapter(m_AdapterPlc);

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int pos, long id) {
                if (pos!=0) pos-=1;

                Intent it=new Intent(getApplicationContext(), ActivityInstallPlc.class);
                CaPlc plc=CaApplication.m_Info.m_alPlc.get(pos);
                it.putExtra("seq_plc", plc.m_nSeqPlc);
                startActivity(it);
            }
        });

        final View header=getLayoutInflater().inflate(R.layout.list_header_plc, null, false);
        lv.addHeaderView(header);

        CaApplication.m_Engine.GetPlcListBySite(CaApplication.m_Info.m_nSeqSiteCurr, this, this);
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
        Intent it = new Intent(this, ActivityCreatePlcId.class);
        startActivity(it);
    }

    @Override
    public void onResume() {
        super.onResume();

        CaApplication.m_Engine.GetPlcListBySite(CaApplication.m_Info.m_nSeqSiteCurr, this, this);
    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_PLC_LIST_BY_SITE:
               onResultGetPlcListBySite(Result);
                break;

            default:
                Log.i("InstallPlcList", "Unknown type result received");
                break;
        }
    }

    public void onResultGetPlcListBySite(CaResult Result) {
        try {
            CaApplication.m_Info.m_alPlc.clear();

            JSONObject jo = Result.object;
            JSONArray jaPlc = jo.getJSONArray("list_plc");

            for (int i=0; i<jaPlc.length(); i++) {
                JSONObject joPlc = jaPlc.getJSONObject(i);
                CaPlc plc=new CaPlc();

                plc.m_nSeqPlc=joPlc.getInt("seq_plc");
                plc.m_strPlcId=joPlc.getString("plc_id");
                plc.m_strMac=joPlc.getString("plc_mac");
                plc.m_strInfo=joPlc.getString("plc_info");
                plc.m_nSeqWorker=joPlc.getInt("seq_worker");
                plc.m_strWorkerId=joPlc.getString("worker_id");
                plc.m_strWorkerName=joPlc.getString("worker_name");
                plc.m_strWorkerPhone=joPlc.getString("worker_phone");
                plc.m_nSeqSite=joPlc.getInt("seq_site");
                plc.m_strSiteName=joPlc.getString("site_name");
                plc.m_dtInstalled=parseDate(joPlc.getString("time_installed"));

                CaApplication.m_Info.m_alPlc.add(plc);
            }

            m_AdapterPlc.notifyDataSetChanged();
        }
        catch (JSONException e) {
            e.printStackTrace();
        }

    }

}