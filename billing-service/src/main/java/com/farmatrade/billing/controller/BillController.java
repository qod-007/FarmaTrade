package com.farmatrade.billing.controller;

import com.farmatrade.billing.dto.BillResponse;
import com.farmatrade.billing.dto.CreateBillRequest;
import com.farmatrade.billing.service.BillService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @PostMapping
    public BillResponse createBill(@RequestBody CreateBillRequest request) {
        return billService.createBill(request);
    }

    @GetMapping
    public List<BillResponse> getAllBills() {
        return billService.getAllBills();
    }

    @GetMapping("/{id}")
    public BillResponse getBillById(@PathVariable Long id) {
        return billService.getBillById(id);
    }

    @PutMapping("/{id}")
    public BillResponse updateBill(@PathVariable Long id,
                                   @RequestBody CreateBillRequest request) {
        return billService.updateBill(id, request);
    }

    @DeleteMapping("/{id}")
    public String deleteBill(@PathVariable Long id) {
        billService.deleteBill(id);
        return "Bill deleted successfully.";
    }
}
