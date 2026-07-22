package com.mgt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mgt.dao.CitizenDAO;
import com.mgt.model.CitizenCertificate;

@Service
public class CitizenService {

    @Autowired
    CitizenDAO citizenDAO;

    @Autowired
    ApplicationEmailNotifier emailNotifier;

    public void create(CitizenCertificate citizen) {
        citizenDAO.save(citizen);

        // আবেদন জমার notification
        emailNotifier.sendApplicationReceived(
                citizen.getContact(),
                citizen.getName(),
                "নাগরিক সনদ",
                null
        );
    }

    public List<CitizenCertificate> getall() {
        return citizenDAO.getall();
    }

    public CitizenCertificate getById(int id) {
        return citizenDAO.getById(id);
    }

    public void updateStatus(int id, String status) {
        citizenDAO.updateStatus(id, status);

        // Approve / Reject notification
        CitizenCertificate citizen = citizenDAO.getById(id);
        if (citizen != null) {
            emailNotifier.sendStatusUpdate(
                    citizen.getContact(),
                    citizen.getName(),
                    "নাগরিক সনদ",
                    String.valueOf(citizen.getId()),
                    status,
                    null
            );
        }
    }

    public void delete(int id) {
        citizenDAO.delete(id);
    }
}
