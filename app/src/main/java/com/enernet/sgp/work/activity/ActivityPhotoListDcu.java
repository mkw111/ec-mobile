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

public class ActivityPhotoListDcu extends Activity_ implements IaResultHandler {

    private ListView m_lvPhotoDcu;
    private ActivityPhotoListDcu.PhotoDcuAdapter m_PhotoDcuAdapter;

    public Bitmap m_bmpThumbnail;

    private class PhotoDcuViewHolder {
        public ImageView m_ivPhoto;
        public TextView m_tvWorker;
        public TextView m_tvPhone;
        public TextView m_tvDate;
    }

    private class PhotoDcuAdapter extends BaseAdapter {

        public PhotoDcuAdapter() {
            super();
        }

        @Override
        public int getCount() {
            return CaApplication.m_Info.m_Dcu.m_alImageDcu.size();
        }

        @Override
        public Object getItem(int position) {
            return CaApplication.m_Info.m_Dcu.m_alImageDcu.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ActivityPhotoListDcu.PhotoDcuViewHolder holder;
            if (convertView == null) {
                holder = new ActivityPhotoListDcu.PhotoDcuViewHolder();

                LayoutInflater inflater = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.list_item_photo_dcu, null);

                holder.m_ivPhoto=convertView.findViewById(R.id.ivPhotoPlc);
                holder.m_tvWorker = convertView.findViewById(R.id.tvWorkerPhotoPlc);
                holder.m_tvPhone=convertView.findViewById(R.id.tvPhonePhotoPlc);
                holder.m_tvDate=convertView.findViewById(R.id.tvDatePhotoPlc);
                convertView.setTag(holder);
            }
            else {
                holder = (ActivityPhotoListDcu.PhotoDcuViewHolder) convertView.getTag();
            }

            final CaImageDcu ImageDcu = CaApplication.m_Info.m_Dcu.m_alImageDcu.get(position);
            holder.m_ivPhoto.setImageBitmap(getImage(ImageDcu.m_strUrlThumbnail));

            String strWorker=ImageDcu.m_strWorkerName + " (" + ImageDcu.m_strWorkerId + ")";
            holder.m_tvWorker.setText(strWorker);

            String strPhone= CaInfo.getDecoPhoneNumber(ImageDcu.m_strWorkerPhone);
            holder.m_tvPhone.setText(strPhone);

            SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String strTimeInstalled=df.format(ImageDcu.m_dtImageAdded);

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
        setContentView(R.layout.activity_photo_list_dcu);

        TextView tvSite=findViewById(R.id.tvSitePhotoDcu);
        tvSite.setText(CaApplication.m_Info.m_Dcu.m_strSiteName);

        m_lvPhotoDcu=findViewById(R.id.lvPhotoDcu);

        TextView tvNoPhoto=findViewById(R.id.tvNoPhotoDcu);
        m_lvPhotoDcu.setEmptyView(tvNoPhoto);

        final ActivityPhotoListDcu This=this;

        m_PhotoDcuAdapter=new ActivityPhotoListDcu.PhotoDcuAdapter();
        m_lvPhotoDcu.setAdapter(m_PhotoDcuAdapter);

        m_lvPhotoDcu.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Intent it = new Intent(getApplicationContext(), ActivityPhoto.class);

                it.putExtra("title", "DCU 설치 사진");

                String strApt=CaApplication.m_Info.m_Dcu.m_strSiteName;
                it.putExtra("apt", strApt);

                it.putExtra("device_id", "DCU ID : " + CaApplication.m_Info.m_Dcu.m_strDcuId);

                String strWorker;
                String strDate;

                strWorker="설치 작업자 : " + CaApplication.m_Info.m_Dcu.m_strWorkerName + " (" + CaApplication.m_Info.m_Dcu.m_strWorkerId + ")";
                it.putExtra("worker_install", strWorker);

                SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm");

                strDate="설치 작업일 : " + sdf.format(CaApplication.m_Info.m_Dcu.m_dtInstalled);
                it.putExtra("date_install", strDate);

                CaImageDcu ImageDcu = CaApplication.m_Info.m_Dcu.m_alImageDcu.get(position);

                it.putExtra("url_photo", ImageDcu.m_strUrlImage);

                strWorker="사진 등록자 : " + ImageDcu.m_strWorkerName + " (" + ImageDcu.m_strWorkerId + ")";
                it.putExtra("worker_photo", strWorker);

                strDate="사진 등록일 : " + sdf.format(ImageDcu.m_dtImageAdded);
                it.putExtra("date_photo", strDate);

                if (CaApplication.m_Info.m_nSeqWorker == ImageDcu.m_nSeqWorker) it.putExtra("seq_image_dcu", ImageDcu.m_nSeqImageDcu);
                else it.putExtra("seq_image_dcu", 0);

                it.putExtra("seq_image_meter", 0);
                it.putExtra("seq_image_plc", 0);

                startActivity(it);

            }
        });

    }

    @Override
    public void onResume() {
        super.onResume();

        CaApplication.m_Engine.GetPhotoListDcu(CaApplication.m_Info.m_Dcu.m_nSeqDcu, this, this);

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


    @Override
    public void onResult(CaResult Result) {
        if (Result.object==null) {
            Toast.makeText(this, "네트워크를 확인하세요", Toast.LENGTH_SHORT).show();
            return;
        }

        switch (Result.m_nCallback) {
            case CaEngine.CB_GET_PHOTO_LIST_DCU:
                onResultGetPhotoListDcu(Result);
                break;

            default:
                Log.i("InstallMeter", "Unknown type result received");
                break;
        }
    }

    public void onResultGetPhotoListDcu(CaResult Result) {
        CaApplication.m_Info.m_Dcu.m_alImageDcu.clear();

        try {
            JSONObject jo = Result.object;
            JSONArray jaImage=jo.getJSONArray("list_image_dcu");
            for (int i=0; i<jaImage.length(); i++) {
                JSONObject joImage=jaImage.getJSONObject(i);
                CaImageDcu img=new CaImageDcu();
                img.m_nSeqImageDcu=joImage.getInt("seq_image_dcu");
                img.m_nSeqWorker=joImage.getInt("seq_worker");
                img.m_strUrlImage=joImage.getString("url_dcu_image");
                img.m_strUrlThumbnail=joImage.getString("url_dcu_thumb");
                img.m_strWorkerId=joImage.getString("worker_id");
                img.m_strWorkerName=joImage.getString("worker_name");
                img.m_strWorkerPhone=joImage.getString("worker_phone");
                img.m_dtImageAdded=parseDate(joImage.getString("time_image_added"));

                CaApplication.m_Info.m_Dcu.m_alImageDcu.add(img);
            }
       } catch (JSONException e) {
            e.printStackTrace();
        }

        m_PhotoDcuAdapter.notifyDataSetChanged();
    }

}