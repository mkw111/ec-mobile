package com.enernet.sgp.work.data;

import android.content.Context;
import android.telephony.PhoneNumberUtils;
import android.telephony.TelephonyManager;
import android.util.Log;

import com.enernet.sgp.work.CaApplication;
import com.enernet.sgp.work.api.CaEngine;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class CaInfo {

    public SimpleDateFormat m_dfStd=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    public SimpleDateFormat m_dfyyyyMMddhhmmStd=new SimpleDateFormat("yyyy-MM-dd HH:mm");
    public SimpleDateFormat m_dfyyyyMMddhhmm=new SimpleDateFormat("yyyyMMddHHmm");
    public SimpleDateFormat m_dfyyyyMMddhhmmss=new SimpleDateFormat("yyyyMMddHHmmss");
    public SimpleDateFormat m_dfyyyyMMdd=new SimpleDateFormat("yyyyMMdd");
    public SimpleDateFormat m_dfyyyyMMddhhmm_ampm=new SimpleDateFormat("yyyy-MM-dd hh:mm a");

    public DecimalFormat m_dfKwh = new DecimalFormat("0.#"); // 12345.7
    public DecimalFormat m_dfPercent = new DecimalFormat("0.##");
    public DecimalFormat m_dfWon = new DecimalFormat("#,##0"); // 87,654

    public int m_nSeqWorker=0;
    public String m_strWorkerId="";
    public String m_strPassword="";
    public String m_strWokerName="";
    public String m_strWorkerPhone="";
    public String m_strWorkerMail="";
    public String m_strCompanyName="";
    public String m_strCompanyPhone="";
    public String m_strDeviceId="";
    public Date m_dtLasLogin=null;
    public Date m_dtLasLogout=null;
    public Date m_dtChangePassword=null;
    public boolean m_bDirector=false;

    public int m_nSeqSiteCurr=0;
    public String m_strSiteCode="";
    public String m_strSiteAddress="";
    public String m_strSiteName="";
    public int m_nSiteBuiltYear=0;
    public String m_strSitePhone="";
    public String m_strSiteUrlTerms="";
    public int m_nSiteBuiltMonth=0;
    public int m_nSiteReadDay=1;
    public double m_dxSite=0.0;
    public double m_dySite=0.0;
    public int m_nCountSiteDong=0;
    public int m_nCountSiteHo=0;

    public ArrayList<CaSite> m_alSite=new ArrayList<>();

    public CaDcu m_Dcu=new CaDcu();
    public ArrayList<CaDcu> m_alDcu=new ArrayList<>();

    public CaHo m_Ho=new CaHo();
    public ArrayList<CaHo> m_alHo=new ArrayList<>();

    public CaPlc m_Plc=new CaPlc();
    public ArrayList<CaPlc> m_alPlc=new ArrayList<>();

    public ArrayList<CaNotice>m_alNotice=new ArrayList<>();

    public int m_nSeqDongSelected=0;

    public String getPhoneNumber() {
        TelephonyManager telephony = (TelephonyManager) CaApplication.m_Context.getSystemService(Context.TELEPHONY_SERVICE);
        String phoneNumber ="";

        try {
            if (telephony.getLine1Number() != null) {
                phoneNumber = telephony.getLine1Number();
            }
            else {
                if (telephony.getSimSerialNumber() != null) {
                    phoneNumber = telephony.getSimSerialNumber();
                }
            }
        }
        catch (SecurityException e) {
            e.printStackTrace();
            Log.e("CaInfo", "getPhoneNumber failed due to SecurityException = "+e.getCause());
        }

        if (phoneNumber.startsWith("+82")) {
            phoneNumber = phoneNumber.replace("+82", "0"); // +8210xxxxyyyy 로 시작되는 번호
        }

        phoneNumber = PhoneNumberUtils.formatNumber(phoneNumber);

        Log.e("CaInfo", "PhoneNumber = "+phoneNumber);

        return phoneNumber;
    }


    public void setSiteList(JSONArray ja) {

        m_alSite.clear();

        CaSite site=new CaSite();
        site.m_nSeqSite=-1;
        site.m_strSiteName="아파트 단지를 선택하세요.";
        m_alSite.add(site);

        try {
            for (int i=0; i<ja.length(); i++) {
                JSONObject joSite=ja.getJSONObject(i);

                site=new CaSite();
                site.m_nSeqSite=joSite.getInt("seq_site");
                site.m_strSiteCode=joSite.getString("site_code");

                site.m_strSiteName=joSite.getString("site_name");
                site.m_strAddress=joSite.getString("site_address");
                site.m_dx=joSite.getDouble("site_dx");
                site.m_dy=joSite.getDouble("site_dy");
                site.m_nReadDay=joSite.getInt("read_day");
                site.m_nBuiltYear=joSite.getInt("built_year");
                site.m_nBuiltMonth=joSite.getInt("built_month");
                site.m_strHomePage=joSite.getString("home_page");
                site.m_strSitePhone=joSite.getString("site_phone");
                site.m_strSiteFax=joSite.getString("site_fax");
                site.m_strSiteMail=joSite.getString("site_mail");
                site.m_strUrlTerms=joSite.getString("site_url_terms");
                site.m_nCountDong=joSite.getInt("count_dong");
                site.m_nCountHo=joSite.getInt("count_ho");

                m_alSite.add(site);
            }

        }
        catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public CaSite findSite(String strSiteCode) {

        for (CaSite site : m_alSite) {
            if (site.m_strSiteCode.compareTo(strSiteCode)==0) {
                return site;
            }
        }

        return null;
    }

    public static String getDecoPhoneNumber(String src) {
        if (src == null) {
            return "";
        }
        if (src.length() == 8) {
            return src.replaceFirst("^([0-9]{4})([0-9]{4})$", "$1-$2");
        } else if (src.length() == 12) {
            return src.replaceFirst("(^[0-9]{4})([0-9]{4})([0-9]{4})$", "$1-$2-$3");
        }
        return src.replaceFirst("(^02|[0-9]{3})([0-9]{3,4})([0-9]{4})$", "$1-$2-$3");
    }
}
