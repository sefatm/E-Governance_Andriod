package com.mgt.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mgt.dao.OwnershipTransferDAO;
import com.mgt.model.OwnershipTransfer;

@Service
public class OwnershipTransferService {

    @Autowired
    OwnershipTransferDAO ownerDAO;

    @Autowired
    ApplicationEmailNotifier emailNotifier;

    private static final String UPLOAD_DIR = "src/main/resources/uploads/";

    public void create(
            OwnershipTransfer owner,
            MultipartFile currentOwnerNidFile,
            MultipartFile newOwnerNidFile,
            MultipartFile deedFile
    ) throws IOException {
        owner.setCurrentOwnerNidFileUrl(saveFile(currentOwnerNidFile, "ot_curr_nid_"));
        owner.setNewOwnerNidFileUrl(    saveFile(newOwnerNidFile,     "ot_new_nid_"));
        owner.setDeedFileUrl(           saveFile(deedFile,            "ot_deed_"));
        ownerDAO.save(owner);

        // আবেদন জমার notification
        emailNotifier.sendApplicationReceived(
                owner.getContact(),
                owner.getCurrentOwner(),
                "মালিকানা হস্তান্তর",
                String.valueOf(owner.getId())
        );
    }

    public List<OwnershipTransfer> getall() {
        return ownerDAO.getall();
    }

    public OwnershipTransfer getById(int id) {
        return ownerDAO.getById(id);
    }

    public void updateStatus(int id, String status, String rejectReason) {
        ownerDAO.updateStatus(id, status, rejectReason);

        // Approve / Reject notification
        OwnershipTransfer owner = ownerDAO.getById(id);
        if (owner != null) {
            emailNotifier.sendStatusUpdate(
                    owner.getContact(),
                    owner.getCurrentOwner(),
                    "মালিকানা হস্তান্তর",
                    String.valueOf(owner.getId()),
                    status,
                    rejectReason
            );
        }
    }

    private String saveFile(MultipartFile file, String prefix) throws IOException {
        if (file == null || file.isEmpty()) return null;
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "file";
        String ext = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf('.') + 1) : "bin";
        String filename   = prefix + UUID.randomUUID() + "." + ext;
        Path   uploadPath = Paths.get(UPLOAD_DIR).toAbsolutePath();
        Files.createDirectories(uploadPath);
        Files.copy(file.getInputStream(), uploadPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        return "uploads/" + filename;
    }
}
