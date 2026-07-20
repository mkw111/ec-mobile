package com.enernet.sgp.work.data;

import java.util.ArrayList;
import java.util.Date;

public class CaHo {
    public int m_nSeqHo=0;
    public int m_nSeqSite=0;
    public int m_nSeqDong=0;
    public String m_strSiteName="";
    public String m_strDongName="";
    public String m_strHoName="";
    public String m_strCandidateName="";
    public String m_strCandidatePhone="";
    public int m_nSeqMeter=0;
    public String m_strMid="";
    public int m_nValueStart=0;
    public String m_strMidPrev="";
    public int m_nValueLastPrev=0;
    public boolean m_bBoundToModem=false;
    public int m_nSeqModem=0;
    public String m_strModemMac="";
    public int m_nSeqWorker=0;
    public String m_strWorkerId="";
    public String m_strWorkerName="";
    public String m_strWorkerPhone="";
    public Date m_dtMeterInstalled=null;

    public ArrayList<CaImageMeter> m_alImageMeter=new ArrayList<>();

    public void clearHo() {
        m_nSeqHo=0;
        m_nSeqSite=0;
        m_nSeqDong=0;
        m_strSiteName="";
        m_strDongName="";
        m_strHoName="";
        m_strCandidateName="";
        m_strCandidatePhone="";
        m_nSeqMeter=0;
        m_strMid="";
        m_nValueStart=0;
        m_strMidPrev="";
        m_nValueLastPrev=0;
        m_bBoundToModem=false;
        m_nSeqModem=0;
        m_strModemMac="";
        m_nSeqWorker=0;
        m_strWorkerId="";
        m_strWorkerName="";
        m_strWorkerPhone="";
        m_dtMeterInstalled=null;

        m_alImageMeter.clear();
    }
}
