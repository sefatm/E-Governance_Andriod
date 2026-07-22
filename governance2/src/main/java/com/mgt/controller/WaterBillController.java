package com.mgt.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mgt.model.WaterBill;
import com.mgt.service.WaterBillService;


@RestController
@RequestMapping(value = "/api/water-bill")
@CrossOrigin(origins = "http://localhost:4200")
public class WaterBillController {

    @Autowired 
    WaterBillService billService;

    @PostMapping("/create")
    public ResponseEntity<Object> create(@RequestBody WaterBill bill) {
        try {
            billService.create(bill);
            return ResponseEntity.ok(Map.of("message", "Bill generated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/getall")
    public List<WaterBill> getall() {
        return billService.getall();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable int id) {
        WaterBill b = billService.getById(id);
        if (b == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(b);
    }

    @PutMapping("/status/{id}")
    public ResponseEntity<Object> updateStatus(@PathVariable int id, @RequestBody Map<String, String> body) {
        billService.updateStatus(id, body.get("status"));
        return ResponseEntity.ok(Map.of("message", "Status updated"));
    }

    @PutMapping("/pay/{id}")
    public ResponseEntity<Object> pay(@PathVariable int id) {
        billService.payBill(id);
        return ResponseEntity.ok(Map.of("message", "Bill paid successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Object> update(@PathVariable int id, @RequestBody WaterBill bill) {
        bill.setId(id);
        billService.update(bill);
        return ResponseEntity.ok(Map.of("message", "Updated"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Object> delete(@PathVariable int id) {
        billService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Deleted"));
    }
}
