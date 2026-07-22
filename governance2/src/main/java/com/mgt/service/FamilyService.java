package com.mgt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mgt.dao.FamilyDAO;
import com.mgt.model.FamilyCertificate;

@Service
public class FamilyService {

    @Autowired private FamilyDAO fdao;
    @Autowired private ApplicationEmailNotifier emailNotifier;

    public void create(FamilyCertificate family) {
        fdao.save(family);
        // আবেদন জমার confirmation email
        if (family.getEmail() != null && !family.getEmail().isBlank()) {
            emailNotifier.sendApplicationReceived(
                family.getEmail(),
                family.getHeadName(),
                "পারিবারিক সনদ আবেদন",
                "FAM-" + family.getId()
            );
        }
    }

    public List<FamilyCertificate> getAll()      { return fdao.getAll(); }
    public FamilyCertificate getById(int id)      { return fdao.getById(id); }

    public void update(int id, FamilyCertificate family) {
        family.setId(id);
        fdao.update(family);
    }

    public void updateStatus(int id, String status) {
        fdao.updateStatus(id, status);
        // Status update email
        FamilyCertificate fam = fdao.getById(id);
        if (fam != null && fam.getEmail() != null && !fam.getEmail().isBlank()) {
            emailNotifier.sendStatusUpdate(
                fam.getEmail(), fam.getHeadName(),
                "পারিবারিক সনদ আবেদন", "FAM-" + id,
                status, null
            );
        }
    }

    public void delete(int id) { fdao.delete(id); }
}
