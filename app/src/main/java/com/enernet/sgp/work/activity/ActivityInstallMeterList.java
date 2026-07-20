package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.CaItem;
import com.enernet.sgp.work.MySpinnerAdapter;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;
import com.enernet.sgp.work.data.CaHo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ActivityInstallMeterList extends AppCompatActivity implements IaResultHandler {

    public boolean m_bShowNotInstalledHoOnly=false;
    public HoAdapter m_AdapterHo;

    private class ViewHolder {
        public int m_nSeqHo;
        public TextView m_tvHoName;
        public TextView m_tvMid;
        public TextView m_tvModem;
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
            ViewHolder holder;
            if (convertView == null) {
                holder = new ViewHolder();

                LayoutInflater inflater = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.list_item_ho, null);

                holder.m_tvHoName = convertView.findViewById(R.id.tvPlcId);
                holder.m_tvMid = convertView.findViewById(R.id.tvPlcInfo);
                holder.m_tvModem=convertView.findViewById(R.id.tvDate);

                convertView.setTag(holder);
            }
            else {
                holder = (ViewHolder) convertView.getTag();
            }

            final CaHo ho = CaApplication.m_Info.m_alHo.get(position);

            holder.m_nSeqHo=ho.m_nSeqHo;
            holder.m_tvHoName.setText(ho.m_strHoName);
            holder.m_tvMid.setText(ho.m_strMid);
            holder.m_tvModem.setText(ho.m_strModemMac);

            if (ho.m_nSeqMeter==0) {
                holder.m_tvHoName.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_not_installed));
            }
            else {

                if (ho.m_bBoundToModem) {
                     holder.m_tvMid.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_bound_to_modem));
                }
                else {
                    holder.m_tvMid.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_plain));
                }

                if (ho.m_nSeqWorker==CaApplication.m_Info.m_nSeqWorker) {
                    holder.m_tvHoName.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_my_work));
                }
                else {
                    holder.m_tvHoName.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_plain));
                }
            }

            return convertView;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_install_meter_list);

        TextView tvSiteName=findViewById(R.id.tvSiteName);
        tvSiteName.setText(CaApplication.m_Info.m_strSiteName);

        ListView lv=findViewById(R.id.lvHo);
        m_AdapterHo=new HoAdapter();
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

        final View header=getLayoutInflater().inflate(R.layout.list_header_ho, null, false);
        lv.addHeaderView(header);

        CaApplication.m_Info.m_alHo.clear();

        CaApplication.m_Engine.GetDongListBySite(CaApplication.m_Info.m_nSeqSiteCurr, this, this);

    }

    @Override
    public void onResume() {
        super.onResume();

        if (CaApplication.m_Info.m_nSeqDongSelected!=0)  {
            CaApplication.m_Engine.GetHoListByDong(CaApplication.m_Info.m_nSeqDongSelected, m_bShowNotInstalledHoOnly, ActivityInstallMeterList.this, ActivityInstallMeterList.this);
        }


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

    public void onClickCheckBoxNotInstalledOnly(View v) {
        CheckBox cbNotInstalledOnly=findViewById(R.id.cbNotInstalledOnly);
        m_bShowNotInstalledHoOnly=cbNotInstalledOnly.isChecked();

        CaApplication.m_Engine.GetHoListByDong(CaApplication.m_Info.m_nSeqDongSelected,
                m_bShowNotInstalledHoOnly, ActivityInstallMeterList.this, ActivityInstallMeterList.this);
    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_DONG_LIST_BY_SITE:
                onResultGetDongListBySite(Result);
                break;

            case CaEngine.CB_GET_HO_LIST_BY_DONG:
                onResultGetHoListByDong(Result);
                break;
            default:
                Log.i("InstallMeter", "Unknown type result received");
                break;
        }
    }

    public void onResultGetDongListBySite(CaResult Result) {
        try {
            JSONObject jo=Result.object;
            JSONArray jaDong=jo.getJSONArray("list_dong");
            final ArrayList<CaItem> items = new ArrayList<>();

            ArrayList<String> planets = new ArrayList<>();

            int nPos=0;
            for (int i=0; i<jaDong.length(); i++) {
                JSONObject joDong = jaDong.getJSONObject(i);
                CaItem item=new CaItem();
                item.m_nSeq=joDong.getInt("seq_dong");
                item.m_strName=joDong.getString("dong_name");
                items.add(item);

                planets.add(item.m_strName);

                if (item.m_nSeq == CaApplication.m_Info.m_nSeqDongSelected) nPos=i+1;
            }

            // prepare spinner
            Spinner sp=findViewById(R.id.spDong);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, planets);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            MySpinnerAdapter spa=new MySpinnerAdapter(adapter, R.layout.spinner_row_nothing_selected, this);
            spa.m_strPrompt="동 선택";

            sp.setAdapter(spa);
            sp.setSelection(nPos, false);

            sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {

                    if (position!=0) position-=1;

                    CaApplication.m_Info.m_nSeqDongSelected=items.get(position).m_nSeq;

                    ((TextView)parent.getChildAt(0)).setTextColor(Color.WHITE);

                    CaApplication.m_Engine.GetHoListByDong(CaApplication.m_Info.m_nSeqDongSelected,
                            m_bShowNotInstalledHoOnly, ActivityInstallMeterList.this, ActivityInstallMeterList.this);
                }

                @Override
                public void onNothingSelected(AdapterView<?> arg0) {

                }
            });

        }
        catch (JSONException e) {
            e.printStackTrace();
        }

    }

    public void onResultGetHoListByDong(CaResult Result) {
        try {
            CaApplication.m_Info.m_alHo.clear();

            JSONObject jo = Result.object;
            JSONArray jaHo = jo.getJSONArray("list_ho");

            for (int i=0; i<jaHo.length(); i++) {
                JSONObject joHo = jaHo.getJSONObject(i);
                CaHo ho=new CaHo();

                ho.m_nSeqHo=joHo.getInt("seq_ho");
                ho.m_strHoName=joHo.getString("ho_name");
                ho.m_strMid=joHo.getString("mid");
                ho.m_nSeqMeter=joHo.getInt("seq_meter");
                ho.m_strModemMac=joHo.getString("modem_mac");
                ho.m_bBoundToModem=joHo.getBoolean("bound_to_modem");
                ho.m_nSeqWorker=joHo.getInt("seq_worker");

                CaApplication.m_Info.m_alHo.add(ho);
            }

            m_AdapterHo.notifyDataSetChanged();
        }
        catch (JSONException e) {
            e.printStackTrace();
        }

    }

}