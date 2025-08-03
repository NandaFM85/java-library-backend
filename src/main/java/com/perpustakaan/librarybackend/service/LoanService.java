package com.perpustakaan.librarybackend.service;

import com.perpustakaan.librarybackend.dto.ManualLoanRequest;
import com.perpustakaan.librarybackend.model.*;
import com.perpustakaan.librarybackend.repository.*;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;
    @Autowired
    private FineRepository fineRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private UserRepository userRepository;

    private static final long LOAN_DURATION_DAYS = 7;
    private static final BigDecimal FINE_PER_DAY = new BigDecimal("1000.00");

    // --- Logika untuk Member ---
    public Loan requestLoan(Long bookId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
        Book book = bookRepository.findById(bookId).orElseThrow(() -> new RuntimeException("Buku tidak ditemukan"));

        if (book.getStock() <= 0) {
            throw new RuntimeException("Stok buku habis.");
        }

        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setStatus(Loan.LoanStatus.REQUESTED);
        return loanRepository.save(loan);
    }

    public Loan requestReturn(Long loanId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Peminjaman tidak ditemukan"));
        if (!loan.getUser().getUsername().equals(username)) {
            throw new SecurityException("Anda tidak berhak mengakses peminjaman ini.");
        }
        loan.setStatus(Loan.LoanStatus.RETURN_REQUESTED);
        return loanRepository.save(loan);
    }

    public List<Loan> getCurrentUserLoans() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
        return loanRepository.findByUserId(user.getId());
    }

    public Fine requestFinePayment(Long fineId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Fine fine = fineRepository.findById(fineId).orElseThrow(() -> new RuntimeException("Denda tidak ditemukan"));
        if (!fine.getLoan().getUser().getUsername().equals(username)) {
            throw new SecurityException("Anda tidak berhak mengakses denda ini.");
        }
        fine.setStatus(Fine.FineStatus.PAYMENT_PENDING);
        return fineRepository.save(fine);
    }

    // --- Logika untuk Admin ---
    public List<Loan> getLoansByStatus(Loan.LoanStatus status) {
        return loanRepository.findByStatus(status);
    }

    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    public Loan approveLoan(Long loanId) {
        String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("Admin tidak ditemukan"));
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Peminjaman tidak ditemukan"));
        Book book = loan.getBook();

        if (book.getStock() <= 0) {
            throw new RuntimeException("Stok buku habis, peminjaman tidak bisa disetujui.");
        }

        book.setStock(book.getStock() - 1);
        bookRepository.save(book);

        loan.setAdminApprover(admin);
        loan.setLoanDate(LocalDateTime.now());
        loan.setDueDate(LocalDateTime.now().plusDays(LOAN_DURATION_DAYS));
        loan.setStatus(Loan.LoanStatus.APPROVED);
        return loanRepository.save(loan);
    }

    public Loan rejectLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Peminjaman tidak ditemukan"));
        loan.setStatus(Loan.LoanStatus.REJECTED);
        return loanRepository.save(loan);
    }

    public Loan confirmReturn(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Peminjaman tidak ditemukan"));
        Book book = loan.getBook();

        book.setStock(book.getStock() + 1);
        bookRepository.save(book);

        loan.setReturnDate(LocalDateTime.now());
        loan.setStatus(Loan.LoanStatus.RETURNED);

        if (loan.getReturnDate().isAfter(loan.getDueDate())) {
            long daysOverdue = ChronoUnit.DAYS.between(loan.getDueDate(), loan.getReturnDate());
            if (daysOverdue > 0) {
                BigDecimal fineAmount = FINE_PER_DAY.multiply(new BigDecimal(daysOverdue));
                Fine fine = new Fine();
                fine.setLoan(loan);
                fine.setAmount(fineAmount);
                fine.setStatus(Fine.FineStatus.UNPAID);
                fineRepository.save(fine);
            }
        }
        return loanRepository.save(loan);
    }

    public List<Fine> getFinesByStatus(Fine.FineStatus status) {
        return fineRepository.findByStatus(status);
    }

    public Fine confirmFinePayment(Long fineId) {
        Fine fine = fineRepository.findById(fineId).orElseThrow(() -> new RuntimeException("Denda tidak ditemukan"));
        fine.setStatus(Fine.FineStatus.PAID);
        fine.setPaymentDate(LocalDateTime.now());
        return fineRepository.save(fine);
    }

    public Loan createManualLoan(ManualLoanRequest request) {
        String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("Admin tidak ditemukan"));

        User member = userRepository.findById(request.getUserId())
                .orElseThrow(
                        () -> new RuntimeException("Member dengan ID " + request.getUserId() + " tidak ditemukan"));

        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new RuntimeException("Buku dengan ID " + request.getBookId() + " tidak ditemukan"));

        if (book.getStock() <= 0) {
            throw new RuntimeException("Stok buku habis, peminjaman tidak bisa dilakukan.");
        }

        // Kurangi stok buku
        book.setStock(book.getStock() - 1);
        bookRepository.save(book);

        // Buat entri peminjaman baru dengan status langsung APPROVED
        Loan loan = new Loan();
        loan.setUser(member);
        loan.setBook(book);
        loan.setAdminApprover(admin);
        loan.setLoanDate(LocalDateTime.now());
        loan.setDueDate(LocalDateTime.now().plusDays(LOAN_DURATION_DAYS));
        loan.setStatus(Loan.LoanStatus.APPROVED);

        return loanRepository.save(loan);
    }

    public void exportLoansToCsv(PrintWriter writer) {
        List<Loan> loans = loanRepository.findAll();
        try (CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
                .withHeader("Loan ID", "Book Title", "Member Name", "Loan Date", "Due Date", "Return Date",
                        "Status"))) {
            for (Loan loan : loans) {
                csvPrinter.printRecord(
                        loan.getId(),
                        loan.getBook().getTitle(),
                        loan.getUser().getFullName(),
                        loan.getLoanDate() != null ? loan.getLoanDate().toString() : "N/A",
                        loan.getDueDate() != null ? loan.getDueDate().toString() : "N/A",
                        loan.getReturnDate() != null ? loan.getReturnDate().toString() : "N/A",
                        loan.getStatus().toString());
            }
        } catch (IOException e) {
            throw new RuntimeException("Gagal menulis data CSV: " + e.getMessage());
        }
    }
}