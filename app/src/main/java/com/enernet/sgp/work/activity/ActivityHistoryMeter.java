package com.enernet.sgp.work.activity;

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
import com.enernet.sgp.work.data.CaHo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import androidx.core.content.ContextCompat;

public class ActivityHistoryMeter extends Activity_ implements IaResultHandler {

    public ActivityHistoryMeter.HoAdapter m_AdapterHo;

    private class ViewHolder {
        public int m_nSeqHo;
        public TextView m_tvMid;
        public TextView m_tvApt;
    }

    private class HoAdapter extends BaseAdapter {

        public HoAdapter() {
            super();
        }

        @Override
        public int getCount() {
            return CaApplication.m_Info.m_alHo.size();
        }

        @Override
        public Object getItem(int position) {
            return CaApplication.m_Info.m_alHo.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ActivityHistoryMeter.ViewHolder holder;
            if (convertView == null) {
                holder = new ActivityHistoryMeter.ViewHolder();

                LayoutInflater inflater = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.list_item_history_meter, null);

                holder.m_tvMid = convertView.findViewById(R.id.tvPlcInfo);
                holder.m_tvApt = convertView.findViewById(R.id.tvPlcId);

                convertView.setTag(holder);
            }
            else {
                holder = (ActivityHistoryMeter.ViewHolder) convertView.getTag();
            }

            final CaHo ho = CaApplication.m_Info.m_alHo.get(position);

            holder.m_nSeqHo=ho.m_nSeqHo;
            holder.m_tvMid.setText(ho.m_strMid);

            String strApt=ho.m_strSiteName + " " + ho.m_strDongName + "동 " + ho.m_strHoName + "호";
            holder.m_tvApt.setText(strApt);

            if (ho.m_bBoundToModem) {
                holder.m_tvMid.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_bound_to_modem));
            }
            else {
                holder.m_tvMid.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_plain));
            }

            return convertView;
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_meter);

        ListView lv=findViewById(R.id.lvHistoryMeter);
        m_AdapterHo=new ActivityHistoryMeter.HoAdapter();
        lv.setAdapter(m_AdapterHo);

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int pos, long id) {
                if (pos!=0) pos-=1;

                Intent it=new Intent(getApplicationContext(), ActivityInstallMeter.class);
                CaHo ho=CaApplication.m_Info.m_alHo.get(pos);
                it.putExtra("seq_ho", ho.m_nSeqHo);
                startActivity(it);
            }
        });

        final View header=getLayoutInflater().inflate(R.layout.list_header_history_meter, null, false);
        lv.addHeaderView(header);

        CaApplication.m_Engine.GetMeterListByWorker(CaApplication.m_Info.m_nSeqWorker, this, this);
    }

    public void onClickBtnMain(View v) {
        Intent it = new Intent(this, ActivityMain.class);
        startActivity(it);
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    public void onClickBtnBack(View v) {
        finish();
    }

    @Override
    public void onResume() {
        super.onResume();

        CaApplication.m_Engine.GetMeterListByWorker(CaApplication.m_Info.m_nSeqWorker, this, this);
    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_METER_LIST_BY_WORKER:
                onResultGetMeterListByWorker(Result);
                break;

            default:
                Log.i("InstallDcuList", "Unknown type result received");
                break;
        }
    }

    public void onResultGetMeterListByWorker(CaResult Result) {
        try {
            CaApplication.m_Info.m_alHo.clear();

            JSONObject jo = Result.object;
            JSONArray jaDcu = jo.getJSONArray("list_meter");

            for (int i=0; i<jaDcu.length(); i++) {
                JSONObject joHo = jaDcu.getJSONObject(i);
                CaHo ho=new CaHo();

                ho.m_nSeqHo=joHo.getInt("seq_ho");
                ho.m_nSeqMeter=joHo.getInt("seq_meter");
                ho.m_strMid=joHo.getString("mid");
                ho.m_strSiteName=joHo.getString("site_name");
                ho.m_strDongName=joHo.getString("dong_name");
                ho.m_strHoName=joHo.getString("ho_name");
                ho.m_bBoundToModem=joHo.getBoolean("bound_to_modem");
                ho.m_dtMeterInstalled=parseDate(joHo.getString("time_meter_installed"));

                CaApplication.m_Info.m_alHo.add(ho);
            }

            m_AdapterHo.notifyDataSetChanged();
        }
        catch (JSONException e) {
            e.printStackTrace();
        }

    }

}