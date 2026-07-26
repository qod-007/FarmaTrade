package com.farmatrade.billing.service;

import com.farmatrade.billing.dto.BillResponse;
import com.farmatrade.billing.dto.CreateBillRequest;
import com.farmatrade.billing.entity.Bill;
import com.farmatrade.billing.repository.BillRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BillService {

    private final BillRepository billRepository;

    public BillResponse createBill(CreateBillRequest request) {

        log.info("Creating bill: {}", request.getBillNumber());

        BigDecimal totalAmount =
                request.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        Bill bill = Bill.builder()
                .billNumber(request.getBillNumber())
                .customerName(request.getCustomerName())
                .medicineName(request.getMedicineName())
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .totalAmount(totalAmount)
                .billingDate(request.getBillingDate())
                .build();

        Bill savedBill = billRepository.save(bill);

        log.info("Bill created successfully. ID: {}", savedBill.getId());

        return mapToResponse(savedBill);
    }

    public List<BillResponse> getAllBills() {

        log.info("Fetching all bills");

        return billRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public BillResponse getBillById(Long id) {

        log.info("Fetching bill with ID: {}", id);

        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found with ID: " + id));

        return mapToResponse(bill);
    }

    public BillResponse updateBill(Long id, CreateBillRequest request) {

        log.info("Updating bill with ID: {}", id);

        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found with ID: " + id));

        BigDecimal totalAmount =
                request.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        bill.setBillNumber(request.getBillNumber());
        bill.setCustomerName(request.getCustomerName());
        bill.setMedicineName(request.getMedicineName());
        bill.setQuantity(request.getQuantity());
        bill.setPrice(request.getPrice());
        bill.setTotalAmount(totalAmount);
        bill.setBillingDate(request.getBillingDate());

        Bill updatedBill = billRepository.save(bill);

        log.info("Bill updated successfully. ID: {}", updatedBill.getId());

        return mapToResponse(updatedBill);
    }

    public void deleteBill(Long id) {

        log.info("Deleting bill with ID: {}", id);

        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found with ID: " + id));

        billRepository.delete(bill);

        log.info("Bill deleted successfully. ID: {}", id);
    }

    private BillResponse mapToResponse(Bill bill) {
        return BillResponse.builder()
                .id(bill.getId())
                .billNumber(bill.getBillNumber())
                .customerName(bill.getCustomerName())
                .medicineName(bill.getMedicineName())
                .quantity(bill.getQuantity())
                .price(bill.getPrice())
                .totalAmount(bill.getTotalAmount())
                .billingDate(bill.getBillingDate())
                .build();
    }
}
