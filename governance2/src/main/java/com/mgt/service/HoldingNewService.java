package com.mgt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mgt.dao.HoldingNewDAO;
import com.mgt.model.HoldingNewRegistration;

@Service
public class HoldingNewService {

    @Autowired
    HoldingNewDAO hnDAO;

    @Autowired
    ApplicationEmailNotifier emailNotifier;

    public void create(HoldingNewRegistration holding) {
        hnDAO.save(holding);

        // আবেদন জমার notification
        String contact = holding.getEmail() != null ? holding.getEmail() : holding.getMobile();
        emailNotifier.sendApplicationReceived(
                contact,
                holding.getApplicantName(),
                "নতুন হোল্ডিং নিবন্ধন",
                holding.getHoldingNo()
        );
    }

    public List<HoldingNewRegistration> getall() {
        return hnDAO.getall();
    }

    public HoldingNewRegistration getById(int id) {
        return hnDAO.getById(id);
    }

    public void updateStatus(int id, String status) {
        hnDAO.updateStatus(id, status);

        // Approve / Reject notification
        HoldingNewRegistration h = hnDAO.getById(id);
        if (h != null) {
            String contact = h.getEmail() != null ? h.getEmail() : h.getMobile();
            emailNotifier.sendStatusUpdate(
                    contact,
                    h.getApplicantName(),
                    "নতুন হোল্ডিং নিবন্ধন",
                    h.getHoldingNo(),
                    status,
                    null
            );
        }
    }

    public void update(HoldingNewRegistration h) {
        hnDAO.update(h);
    }

    public void updateLocation(int id, double lat, double lng) {
        hnDAO.updateLocation(id, lat, lng);
    }
}
