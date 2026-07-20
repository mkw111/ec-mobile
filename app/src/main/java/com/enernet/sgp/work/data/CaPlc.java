package com.enernet.sgp.work.data;

import java.util.ArrayList;
import java.util.Date;

public class CaPlc {
    public int m_nSeqPlc=0;
    public String m_strPlcId="";
    public String m_strMac="";
    public String m_strInfo="";
    public int m_nSeqWorker=0;
    public String m_strWorkerId="";
    public String m_strWorkerName="";
    public String m_strWorkerPhone="";
    public int m_nSeqSite=0;
    public String m_strSiteName="";
    public Date m_dtInstalled=null;

    public ArrayList<CaImagePlc> m_alImagePlc=new ArrayList<>();

    public void clearPlc() {
        m_nSeqPlc=0;
        m_strPlcId="";
        m_strMac="";
        m_strInfo="";
        m_nSeqWorker=0;
        m_strWorkerId="";
        m_strWorkerName="";
        m_strWorkerPhone="";
        m_nSeqSite=0;
        m_strSiteName="";
        m_dtInstalled=null;

        m_alImagePlc.clear();
    }

}
