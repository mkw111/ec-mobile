package com.enernet.sgp.work.data;

import java.util.ArrayList;
import java.util.Date;

public class CaDcu {
    public int m_nSeqDcu=0;
    public String m_strDcuId="";
    public String m_strLocation="";
    public int m_nSeqMdms=0;
    public String m_strMdmsId="";
    public int m_nSeqWorker=0;
    public String m_strWorkerId="";
    public String m_strWorkerName="";
    public String m_strWorkerPhone="";
    public int m_nSeqSite=0;
    public String m_strSiteName="";
    public Date m_dtInstalled=null;

    public ArrayList<CaImageDcu> m_alImageDcu=new ArrayList<>();

    public void clearDcu() {
        m_nSeqDcu=0;
        m_strDcuId="";
        m_strLocation="";
        m_nSeqMdms=0;
        m_strMdmsId="";
        m_nSeqWorker=0;
        m_strWorkerId="";
        m_strWorkerName="";
        m_strWorkerPhone="";
        m_nSeqSite=0;
        m_strSiteName="";
        m_dtInstalled=null;

        m_alImageDcu.clear();
    }
}
