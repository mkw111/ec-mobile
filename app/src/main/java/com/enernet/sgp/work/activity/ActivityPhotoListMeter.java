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
import com.enernet.sgp.work.data.CaImageMeter;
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

public class ActivityPhotoListMeter extends Activity_ implements IaResultHandler {

    private ListView m_lvImageMeter;
    private ImageMeterAdapter m_ImageMeterAdapter;

    public Bitmap m_bmpThumbnail;

    private class ImageMeterViewHolder {
        public ImageView m_ivImageMeter;
        public TextView m_tvWorker;
        public TextView m_tvPhone;
        public TextView m_tvTimeInstalled;
    }

    private class ImageMeterAdapter extends BaseAdapter {

        public ImageMeterAdapter() {
            super();
        }

        @Override
        public int getCount() {
            return CaApplication.m_Info.m_Ho.m_alImageMeter.size();
        }

        @Override
        public Object getItem(int position) {
            return CaApplication.m_Info.m_Ho.m_alImageMeter.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ActivityPhotoListMeter.ImageMeterViewHolder holder;
            if (convertView == null) {
                holder = new ActivityPhotoListMeter.ImageMeterViewHolder();

                LayoutInflater inflater = (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.list_item_photo_meter, null);

                holder.m_ivImageMeter=convertView.findViewById(R.id.ivImageMeter);
                holder.m_tvWorker = convertView.findViewById(R.id.tvWorker);
                holder.m_tvPhone=convertView.findViewById(R.id.tvPhone);
                holder.m_tvTimeInstalled=convertView.findViewById(R.id.tvTimeInstalled);
                convertView.setTag(holder);
            }
            else {
                holder = (ActivityPhotoListMeter.ImageMeterViewHolder) convertView.getTag();
            }

            final CaImageMeter ImageMeter = CaApplication.m_Info.m_Ho.m_alImageMeter.get(position);
            holder.m_ivImageMeter.setImageBitmap(getImage(ImageMeter.m_strUrlThumbnail));

            String strWorker=ImageMeter.m_strWorkerName + " (" + ImageMeter.m_strWorkerId + ")";
            holder.m_tvWorker.setText(strWorker);

            String strPhone= CaInfo.getDecoPhoneNumber(ImageMeter.m_strWorkerPhone);
            holder.m_tvPhone.setText(strPhone);

            SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String strTimeInstalled=df.format(ImageMeter.m_dtImageAdded);

            holder.m_tvTimeInstalled.setText(strTimeInstalled);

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
        setContentView(R.layout.activity_photo_list_meter);

        TextView tvSiteDongHo=findViewById(R.id.tvSiteDongHoInPhotoList);
        tvSiteDongHo.setText(CaApplication.m_Info.m_Ho.m_strSiteName + " " + CaApplication.m_Info.m_Ho.m_strDongName + "동 " + CaApplication.m_Info.m_Ho.m_strHoName + "호");

        m_lvImageMeter=findViewById(R.id.lvPhotoMeter);

        TextView tvNoImageMeter=findViewById(R.id.tvNoImageMeter);
        m_lvImageMeter.setEmptyView(tvNoImageMeter);

        final ActivityPhotoListMeter This=this;

        m_ImageMeterAdapter=new ImageMeterAdapter();
        m_lvImageMeter.setAdapter(m_ImageMeterAdapter);

        m_lvImageMeter.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Intent it = new Intent(getApplicationContext(), ActivityPhoto.class);

                it.putExtra("title", "계량기 설치 사진");

                String strApt=CaApplication.m_Info.m_Ho.m_strSiteName + " " + CaApplication.m_Info.m_Ho.m_strDongName + "동 " + CaApplication.m_Info.m_Ho.m_strHoName + "호";
                it.putExtra("apt", strApt);

                it.putExtra("device_id", "MID : " + CaApplication.m_Info.m_Ho.m_strMid);

                String strWorker;
                String strDate;

                strWorker="설치 작업자 : " + CaApplication.m_Info.m_Ho.m_strWorkerName + " (" + CaApplication.m_Info.m_Ho.m_strWorkerId + ")";
                it.putExtra("worker_install", strWorker);

                SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm");

                strDate="설치 작업일 : " + sdf.format(CaApplication.m_Info.m_Ho.m_dtMeterInstalled);
                it.putExtra("date_install", strDate);

                CaImageMeter ImageMeter = CaApplication.m_Info.m_Ho.m_alImageMeter.get(position);

                it.putExtra("url_photo", ImageMeter.m_strUrlImage);

                strWorker="사진 등록자 : " + ImageMeter.m_strWorkerName + " (" + ImageMeter.m_strWorkerId + ")";
                it.putExtra("worker_photo", strWorker);

                strDate="사진 등록일 : " + sdf.format(ImageMeter.m_dtImageAdded);
                it.putExtra("date_photo", strDate);

                if (CaApplication.m_Info.m_bDirector) it.putExtra("seq_image_meter", ImageMeter.m_nSeqImageMeter);
                else it.putExtra("seq_image_meter", 0);

                it.putExtra("seq_image_dcu", 0);
                it.putExtra("seq_image_plc", 0);

                startActivity(it);
            }
        });

    }

    @Override
    public void onResume() {
        super.onResume();

        CaApplication.m_Engine.GetPhotoListMeterByHo(CaApplication.m_Info.m_Ho.m_nSeqHo, this, this);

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
            case CaEngine.CB_GET_PHOTO_LIST_METER_BY_HO:
                onResultGetPhotoListMeterByHo(Result);
                break;

            default:
                Log.i("InstallMeter", "Unknown type result received");
                break;
        }
    }

    public void onResultGetPhotoListMeterByHo(CaResult Result) {
        CaApplication.m_Info.m_Ho.m_alImageMeter.clear();

        try {
            JSONObject jo = Result.object;
            JSONArray jaImage = jo.getJSONArray("list_image_meter");

            for (int i = 0; i < jaImage.length(); i++) {
                JSONObject joImage = jaImage.getJSONObject(i);
                CaImageMeter img = new CaImageMeter();
                img.m_nSeqImageMeter = joImage.getInt("seq_image_meter");
                img.m_nSeqWorker = joImage.getInt("seq_worker");
                img.m_strUrlImage = joImage.getString("url_image");
                img.m_strUrlThumbnail = joImage.getString("url_thumbnail");
                img.m_strWorkerId = joImage.getString("worker_id");
                img.m_strWorkerName = joImage.getString("worker_name");
                img.m_strWorkerPhone = joImage.getString("worker_phone");
                img.m_dtImageAdded = parseDate(joImage.getString("time_image_added"));

                CaApplication.m_Info.m_Ho.m_alImageMeter.add(img);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        m_ImageMeterAdapter.notifyDataSetChanged();
    }
}