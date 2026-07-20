package com.enernet.sgp.work.activity;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.R;
import com.enernet.sgp.work.api.CaEngine;
import com.enernet.sgp.work.api.CaResult;
import com.enernet.sgp.work.api.IaResultHandler;
import com.enernet.sgp.work.data.CaImageDcu;
import com.enernet.sgp.work.data.CaImagePlc;
import com.enernet.sgp.work.data.CaInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.SimpleDateFormat;

import javax.net.ssl.HttpsURLConnection;

public class ActivityPhotoListPlc extends Activity_ implements IaResultHandler {

    private ListView m_lvPhotoPlc;
    private ActivityPhotoListPlc.PhotoPlcAdapter m_PhotoPlcAdapter;

    public Bitmap m_bmpThumbnail;

    private class PhotoPlcViewHolder {
        public ImageView m_ivPhoto;
        public TextView m_tvWorker;
        public TextView m_tvPhone;
        public TextView m_tvDate;
    }

    private class PhotoPlcAdapter extends BaseAdapter {

        public PhotoPlcAdapter() {
            super();
        }

        @Override
        public int getCount() {
            return CaApplication.m_Info.m_Plc.m_alImagePlc.size();
        }

        @Override
        public Object getItem(int position) {
            return CaApplication.m_Info.m_Plc.m_alImagePlc.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ActivityPhotoListPlc.PhotoPlcViewHolder holder;
            if (convertView == null) {
                holder = new ActivityPhotoListPlc.PhotoPlcViewHolder();

                LayoutInflater inflater = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.list_item_photo_plc, null);

                holder.m_ivPhoto=convertView.findViewById(R.id.ivPhotoPlc);
                holder.m_tvWorker = convertView.findViewById(R.id.tvWorkerPhotoPlc);
                holder.m_tvPhone=convertView.findViewById(R.id.tvPhonePhotoPlc);
                holder.m_tvDate=convertView.findViewById(R.id.tvDatePhotoPlc);
                convertView.setTag(holder);
            }
            else {
                holder = (ActivityPhotoListPlc.PhotoPlcViewHolder) convertView.getTag();
            }

            final CaImagePlc ImagePlc = CaApplication.m_Info.m_Plc.m_alImagePlc.get(position);
            holder.m_ivPhoto.setImageBitmap(getImage(ImagePlc.m_strUrlThumbnail));

            String strWorker=ImagePlc.m_strWorkerName + " (" + ImagePlc.m_strWorkerId + ")";
            holder.m_tvWorker.setText(strWorker);

            String strPhone= CaInfo.getDecoPhoneNumber(ImagePlc.m_strWorkerPhone);
            holder.m_tvPhone.setText(strPhone);

            SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String strTimeInstalled=df.format(ImagePlc.m_dtImageAdded);

            holder.m_tvDate.setText(strTimeInstalled);

            return convertView;
        }
    }

    public Bitmap getImage(final String strUrlImage){

        Thread uThread = new Thread() {
            @Override
            public void run() {
                try {
                    URL url = new URL(strUrlImage);

                    HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();

                    conn.setDoInput(true);
                    conn.connect();

                    InputStream is = conn.getInputStream();
                    m_bmpThumbnail = BitmapFactory.decodeStream(is);
                }
                catch (MalformedURLException e) {
                    e.printStackTrace();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
            }
        };

        uThread.start();

        try {
            uThread.join();
        }
        catch (InterruptedException e) {
            e.printStackTrace();
        }

        return m_bmpThumbnail;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_list_plc);

        TextView tvSite=findViewById(R.id.tvSitePhotoPlc);
        tvSite.setText(CaApplication.m_Info.m_Plc.m_strSiteName);

        m_lvPhotoPlc=findViewById(R.id.lvPhotoPlc);

        TextView tvNoPhoto=findViewById(R.id.tvNoPhotoPlc);
        m_lvPhotoPlc.setEmptyView(tvNoPhoto);

        final ActivityPhotoListPlc This=this;

        m_PhotoPlcAdapter=new ActivityPhotoListPlc.PhotoPlcAdapter();
        m_lvPhotoPlc.setAdapter(m_PhotoPlcAdapter);

        m_lvPhotoPlc.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Intent it = new Intent(getApplicationContext(), ActivityPhoto.class);

                it.putExtra("title", "동간 PLC 설치 사진");

                String strApt=CaApplication.m_Info.m_Plc.m_strSiteName;
                it.putExtra("apt", strApt);

                it.putExtra("device_id", "PLC ID : " + CaApplication.m_Info.m_Plc.m_strPlcId);

                String strWorker;
                String strDate;

                strWorker="설치 작업자 : " + CaApplication.m_Info.m_Plc.m_strWorkerName + " (" + CaApplication.m_Info.m_Plc.m_strWorkerId + ")";
                it.putExtra("worker_install", strWorker);

                SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm");

                strDate="설치 작업일 : " + sdf.format(CaApplication.m_Info.m_Plc.m_dtInstalled);
                it.putExtra("date_install", strDate);

                CaImagePlc ImagePlc = CaApplication.m_Info.m_Plc.m_alImagePlc.get(position);

                it.putExtra("url_photo", ImagePlc.m_strUrlImage);

                strWorker="사진 등록자 : " + ImagePlc.m_strWorkerName + " (" + ImagePlc.m_strWorkerId + ")";
                it.putExtra("worker_photo", strWorker);

                strDate="사진 등록일 : " + sdf.format(ImagePlc.m_dtImageAdded);
                it.putExtra("date_photo", strDate);

                if (CaApplication.m_Info.m_nSeqWorker == ImagePlc.m_nSeqWorker) it.putExtra("seq_image_plc", ImagePlc.m_nSeqImagePlc);
                else it.putExtra("seq_image_plc", 0);

                it.putExtra("seq_image_meter", 0);
                it.putExtra("seq_image_dcu", 0);

                startActivity(it);

            }
        });

    }

    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_PHOTO_LIST_PLC:
                onResultGetPhotoListPlc(Result);
                break;

            default:
                Log.i("PhotoListPlc", "Unknown type result received");
                break;
        }
    }

    public void onResultGetPhotoListPlc(CaResult Result) {
        CaApplication.m_Info.m_Plc.m_alImagePlc.clear();

        try {
            JSONObject jo = Result.object;
            JSONArray jaImage=jo.getJSONArray("list_image_plc");
            for (int i=0; i<jaImage.length(); i++) {
                JSONObject joImage=jaImage.getJSONObject(i);
                CaImagePlc img=new CaImagePlc();
                img.m_nSeqImagePlc=joImage.getInt("seq_image_plc");
                img.m_nSeqWorker=joImage.getInt("seq_worker");
                img.m_strUrlImage=joImage.getString("url_plc_image");
                img.m_strUrlThumbnail=joImage.getString("url_plc_thumb");
                img.m_strWorkerId=joImage.getString("worker_id");
                img.m_strWorkerName=joImage.getString("worker_name");
                img.m_strWorkerPhone=joImage.getString("worker_phone");
                img.m_dtImageAdded=parseDate(joImage.getString("time_image_added"));

                CaApplication.m_Info.m_Plc.m_alImagePlc.add(img);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        m_PhotoPlcAdapter.notifyDataSetChanged();
    }

    @Override
    public void onResume() {
        super.onResume();

        CaApplication.m_Engine.GetPhotoListPlc(CaApplication.m_Info.m_Plc.m_nSeqPlc, this, this);
    }

    public void onClickBtnMain(View v) {
        Intent it = new Intent(this, ActivityMain.class);
        startActivity(it);
    }

    public void onClickBtnBack(View v) {
        finish();
    }

    @Override
    public void onBackPressed() {
        finish();
    }

}