package com.perpustakaan.librarybackend.controller;

import com.perpustakaan.librarybackend.dto.LoanRequest;
import com.perpustakaan.librarybackend.dto.ManualLoanRequest;
import com.perpustakaan.librarybackend.model.Fine;
import com.perpustakaan.librarybackend.model.Loan;
import com.perpustakaan.librarybackend.service.LoanService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;

    // --- Endpoint untuk Member ---
    @PostMapping("/request")
    @PreAuthorize("hasRole('MEMBER')")
    public Loan requestLoan(@Valid @RequestBody LoanRequest loanRequest) {
        return loanService.requestLoan(loanRequest.getBookId());
    }

    @PostMapping("/{id}/request-return")
    @PreAuthorize("hasRole('MEMBER')")
    public Loan requestReturn(@PathVariable Long id) {
        return loanService.requestReturn(id);
    }

    @GetMapping("/my-loans")
    @PreAuthorize("hasRole('MEMBER')")
    public List<Loan> getMyLoans() {
        return loanService.getCurrentUserLoans();
    }

    @PostMapping("/fines/{id}/request-payment")
    @PreAuthorize("hasRole('MEMBER')")
    public Fine requestFinePayment(@PathVariable Long id) {
        return loanService.requestFinePayment(id);
    }

    // --- Endpoint untuk Admin ---
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Loan> getAllLoans(@RequestParam(required = false) Loan.LoanStatus status) {
        if (status != null) {
            return loanService.getLoansByStatus(status);
        }
        return loanService.getAllLoans();
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public Loan approveLoan(@PathVariable Long id) {
        return loanService.approveLoan(id);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public Loan rejectLoan(@PathVariable Long id) {
        return loanService.rejectLoan(id);
    }

    @PostMapping("/{id}/confirm-return")
    @PreAuthorize("hasRole('ADMIN')")
    public Loan confirmReturn(@PathVariable Long id) {
        return loanService.confirmReturn(id);
    }

    @GetMapping("/fines")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Fine> getFinesByStatus(@RequestParam(required = false) Fine.FineStatus status) {
        return loanService.getFinesByStatus(status);
    }

    @PostMapping("/fines/{id}/confirm-payment")
    @PreAuthorize("hasRole('ADMIN')")
    public Fine confirmFinePayment(@PathVariable Long id) {
        return loanService.confirmFinePayment(id);
    }

    @PostMapping("/manual")
    @PreAuthorize("hasRole('ADMIN')")
    public Loan createManualLoan(@Valid @RequestBody ManualLoanRequest manualLoanRequest) {
        return loanService.createManualLoan(manualLoanRequest);
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportLoansToCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"loans_report.csv\"");
        loanService.exportLoansToCsv(response.getWriter());
    }
}
