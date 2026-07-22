package com.mgt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.mgt.dao.WaterBillDAO;
import com.mgt.model.WaterBill;

@Service
public class WaterBillService {

    @Autowired WaterBillDAO billDAO;
    @Autowired ApplicationEmailNotifier emailNotifier;

    public void create(WaterBill bill) {
        int units = bill.getCurrentReading() - bill.getPreviousReading();
        double rate = "Commercial".equals(bill.getConnectionType()) ? 10.0 : 5.0;

        bill.setUnits(units);

        double amount;
        switch (bill.getBillType() != null ? bill.getBillType() : "Auto") {
            case "Fixed":     amount = 500.0;              break;
            case "Manual":    amount = bill.getAmount();   break;
            case "MeterBased":amount = units * rate;       break;
            default:          amount = units * rate;       break;
        }

        bill.setAmount(amount);
        bill.setStatus("Unpaid");
        billDAO.save(bill);

        // বিল তৈরির notification email
        if (bill.getEmail() != null && !bill.getEmail().isBlank()) {
            emailNotifier.sendApplicationReceived(
                bill.getEmail(),
                bill.getName(),
                "পানি বিল — " + bill.getMonth(),
                "WB-" + bill.getId()
            );
        }
    }

    public void payBill(int id) {
        WaterBill bill = billDAO.getById(id);
        if (bill != null) {
            bill.setStatus("Paid");
            billDAO.update(bill);
            // Payment confirmation email
            if (bill.getEmail() != null && !bill.getEmail().isBlank()) {
                emailNotifier.sendStatusUpdate(
                    bill.getEmail(), bill.getName(),
                    "পানি বিল — " + bill.getMonth(), "WB-" + id,
                    "Paid", null
                );
            }
        }
    }

    public List<WaterBill> getall()           { return billDAO.getall(); }
    public WaterBill getById(int id)           { return billDAO.getById(id); }
    public void updateStatus(int id, String s) { billDAO.updateStatus(id, s); }
    public void update(WaterBill bill)         { billDAO.update(bill); }
    public void delete(int id)                 { billDAO.delete(id); }
}
