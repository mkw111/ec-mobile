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
import com.enernet.sgp.work.data.CaDcu;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import androidx.core.content.ContextCompat;

public class ActivityInstallDcuList extends Activity_ implements IaResultHandler {

    public ActivityInstallDcuList.DcuAdapter m_AdapterDcu;

    private class ViewHolder {
        public int m_nSeqDcu;
        public TextView m_tvDcuId;
        public TextView m_tvLocation;
    }

    private class DcuAdapter extends BaseAdapter {

        public DcuAdapter() {
            super();
        }

        @Override
        public int getCount() {
            return CaApplication.m_Info.m_alDcu.size();
        }

        @Override
        public Object getItem(int position) {
            return CaApplication.m_Info.m_alDcu.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ActivityInstallDcuList.ViewHolder holder;
            if (convertView == null) {
                holder = new ActivityInstallDcuList.ViewHolder();

                LayoutInflater inflater = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.list_item_dcu, null);

                holder.m_tvDcuId = convertView.findViewById(R.id.tvPlcId);
                holder.m_tvLocation = convertView.findViewById(R.id.tvPlcInfo);

                convertView.setTag(holder);
            }
            else {
                holder = (ActivityInstallDcuList.ViewHolder) convertView.getTag();
            }

            final CaDcu dcu = CaApplication.m_Info.m_alDcu.get(position);

            holder.m_nSeqDcu=dcu.m_nSeqDcu;
            holder.m_tvDcuId.setText(dcu.m_strDcuId);

            if (dcu.m_nSeqWorker==0) {
                holder.m_tvDcuId.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_not_installed));
                holder.m_tvLocation.setText("");
            }
            else {
                if (CaApplication.m_Info.m_nSeqWorker==dcu.m_nSeqWorker) {
                    holder.m_tvDcuId.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_my_work));
                }
                else {
                    holder.m_tvDcuId.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.sgp_plain));
                }

                holder.m_tvLocation.setText(dcu.m_strLocation);
            }

            return convertView;
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_install_dcu_list);

        TextView tvSiteName=findViewById(R.id.tvSiteNameInDcuList);
        tvSiteName.setText(CaApplication.m_Info.m_strSiteName);

        ListView lv=findViewById(R.id.lvDcu);
        m_AdapterDcu=new ActivityInstallDcuList.DcuAdapter();
        lv.setAdapter(m_AdapterDcu);

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int pos, long id) {
                if (pos!=0) pos-=1;

                Intent it=new Intent(getApplicationContext(), ActivityInstallDcu.class);
                CaDcu dcu=CaApplication.m_Info.m_alDcu.get(pos);
                it.putExtra("seq_dcu", dcu.m_nSeqDcu);
                startActivity(it);
            }
        });

        final View header=getLayoutInflater().inflate(R.layout.list_header_dcu, null, false);
        lv.addHeaderView(header);

        CaApplication.m_Engine.GetDcuListBySite(CaApplication.m_Info.m_nSeqSiteCurr, this, this);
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

    //   finish();
    }

    @Override
    public void onResume() {
        super.onResume();

        CaApplication.m_Engine.GetDcuListBySite(CaApplication.m_Info.m_nSeqSiteCurr, this, this);
   }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_DCU_LIST_BY_SITE:
                onResultGetDcuListBySite(Result);
                break;

            default:
                Log.i("InstallDcuList", "Unknown type result received");
                break;
        }
    }

    public void onResultGetDcuListBySite(CaResult Result) {
        try {
            CaApplication.m_Info.m_alDcu.clear();

            JSONObject jo = Result.object;
            JSONArray jaDcu = jo.getJSONArray("list_dcu");

            for (int i=0; i<jaDcu.length(); i++) {
                JSONObject joDcu = jaDcu.getJSONObject(i);
                CaDcu dcu=new CaDcu();

                dcu.m_nSeqDcu=joDcu.getInt("seq_dcu");
                dcu.m_strDcuId=joDcu.getString("dcu_id");
                dcu.m_strLocation=joDcu.getString("dcu_location");
                dcu.m_nSeqMdms=joDcu.getInt("seq_mdms");
                dcu.m_strMdmsId=joDcu.getString("mdms_id");
                dcu.m_nSeqWorker=joDcu.getInt("seq_worker");
                dcu.m_strWorkerId=joDcu.getString("worker_id");
                dcu.m_strWorkerName=joDcu.getString("worker_name");
                dcu.m_strWorkerPhone=joDcu.getString("worker_phone");
                dcu.m_nSeqSite=joDcu.getInt("seq_site");
                dcu.m_strSiteName=joDcu.getString("site_name");
                dcu.m_dtInstalled=parseDate(joDcu.getString("time_dcu_installed"));

                CaApplication.m_Info.m_alDcu.add(dcu);
            }

            m_AdapterDcu.notifyDataSetChanged();
        }
        catch (JSONException e) {
            e.printStackTrace();
        }

    }

}