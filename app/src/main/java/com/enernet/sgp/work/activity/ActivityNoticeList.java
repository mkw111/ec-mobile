package com.enernet.sgp.work.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.ListViewInfinite;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;
import com.enernet.sgp.work.data.CaDcu;
import com.enernet.sgp.work.data.CaInfo;
import com.enernet.sgp.work.data.CaNotice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class ActivityNoticeList extends Activity_ implements IaResultHandler, ListViewInfinite.ListenerInfinite {

    private ListViewInfinite m_lvNotice;
    private NoticeAdapter m_AdapterNotice;
    public String DateRef;
    public Date m_dtNoticeCreatedMaxForNextRequest=null;

    private class NoticeViewHolder {
        public ConstraintLayout m_clAreaRoot;
        public ImageView m_ivNew;
        public TextView m_tvTitle;
        public TextView m_tvAdmin;
        public TextView m_tvDate;
    }

    private class NoticeAdapter extends BaseAdapter {

        public NoticeAdapter() {
            super();
        }

        @Override
        public int getCount() {
            return CaApplication.m_Info.m_alNotice.size();
        }

        @Override
        public Object getItem(int position) {
            return CaApplication.m_Info.m_alNotice.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            NoticeViewHolder holder;
            if (convertView == null) {
                holder = new NoticeViewHolder();

                LayoutInflater inflater = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.list_item_notice, null);

                //holder.m_clAreaRoot = convertView.findViewById(R.id.area_root);
                holder.m_tvTitle = convertView.findViewById(R.id.tvNoticeTitle);
                holder.m_tvAdmin = convertView.findViewById(R.id.tvNoticeAdmin);
                holder.m_tvDate=convertView.findViewById(R.id.tvNoticeDate);
                holder.m_ivNew=convertView.findViewById(R.id.ivNoticeNew);
                holder.m_ivNew.setImageDrawable(getDrawable(R.drawable.new_icon));

                convertView.setTag(holder);
            }
            else {
                holder = (NoticeViewHolder) convertView.getTag();
            }

            final CaNotice notice = CaApplication.m_Info.m_alNotice.get(position);

            holder.m_tvTitle.setText(notice.m_strTitle);
            holder.m_tvAdmin.setText(notice.m_strAdminName + " (" + notice.m_strAdminId + ")");
            holder.m_tvDate.setText(notice.getTimeCreated());

            if (notice.m_bRead) holder.m_ivNew.setVisibility(View.INVISIBLE);
            else holder.m_ivNew.setVisibility(View.VISIBLE);

            return convertView;
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice_list);

        final ActivityNoticeList This=this;

        m_lvNotice=findViewById(R.id.lvNoticeList);
        TextView tvNoNotice=findViewById(R.id.tvNoNotice);
        m_lvNotice.setEmptyView(tvNoNotice);

        m_lvNotice.setLoadingView(R.layout.loading);

        m_lvNotice.setListener(this);

        m_AdapterNotice=new NoticeAdapter();
        m_lvNotice.setAdapter(m_AdapterNotice);

        m_lvNotice.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Log.i("ListNotice", "Item clicked, pos="+position);

                CaNotice notice=CaApplication.m_Info.m_alNotice.get(position);

                notice.m_bRead=true;
                notice.m_dtRead= Calendar.getInstance().getTime();
                m_AdapterNotice.notifyDataSetChanged();

                Intent it = new Intent(This, ActivityNotice.class);
                it.putExtra("position", position);

                startActivity(it);
            }
        });

        Date dtNow=new Date();
        String strTimeMax=CaApplication.m_Info.m_dfyyyyMMddhhmmss.format(dtNow);

        CaApplication.m_Info.m_alNotice.clear();
        CaApplication.m_Engine.GetNoticeList(CaApplication.m_Info.m_nSeqWorker, strTimeMax, 20, this, this);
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

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_NOTICE_LIST:
                onResultGetNoticeList(Result);
                break;

            default:
                Log.i("NoticeList", "Unknown type result received");
                break;
        }
    }

    public void onResultGetNoticeList(CaResult Result) {
        try {
            JSONObject jo = Result.object;
            JSONArray jaNotice = jo.getJSONArray("list_notice");

            if (jaNotice.length()==0) {
                m_lvNotice.m_bNoMoreData=true;
            }

            m_lvNotice.onDataAppended();

            for (int i=0; i<jaNotice.length(); i++) {
                JSONObject joNotice = jaNotice.getJSONObject(i);
                CaNotice notice=new CaNotice();

                notice.m_nSeqNotice=joNotice.getInt("seq_notice");
                notice.m_strTitle=joNotice.getString("title");
                notice.m_strContent=joNotice.getString("content");
                notice.m_nSeqAdmin=joNotice.getInt("seq_admin");
                notice.m_strAdminName=joNotice.getString("admin_name");
                notice.m_strAdminId=joNotice.getString("admin_id");
                notice.m_dtCreated=parseDate(joNotice.getString("time_created"));

                String strTimeRead=joNotice.getString("time_read");
                if (strTimeRead.equals("null")) {
                    notice.m_bRead=false;
                    notice.m_dtRead=null;
                }
                else {
                    notice.m_bRead=true;
                    notice.m_dtRead=parseDate(strTimeRead);
                }

                CaApplication.m_Info.m_alNotice.add(notice);

                m_dtNoticeCreatedMaxForNextRequest=notice.m_dtCreated;
            }

            m_AdapterNotice.notifyDataSetChanged();
        }
        catch (JSONException e) {
            e.printStackTrace();
        }

    }

    @Override
    public void onNeedLoadData() {
        String strTimeMax=CaApplication.m_Info.m_dfyyyyMMddhhmmss.format(m_dtNoticeCreatedMaxForNextRequest);

        CaApplication.m_Engine.GetNoticeList(CaApplication.m_Info.m_nSeqWorker, strTimeMax, 20, this, this);
    }

}