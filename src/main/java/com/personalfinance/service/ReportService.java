package com.personalfinance.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.personalfinance.entity.Transaction;
import com.personalfinance.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    @Autowired
    private TransactionService transactionService;

    public byte[] generateTransactionReport(User user, LocalDate startDate, LocalDate endDate) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Title
            Paragraph title = new Paragraph("Personal Finance Report")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(20)
                    .setBold();
            document.add(title);

            // Report period
            String period = startDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")) + 
                          " to " + endDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
            Paragraph periodPara = new Paragraph("Report Period: " + period)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(12);
            document.add(periodPara);

            // Get transactions
            List<Transaction> transactions = transactionService.findByUserAndDateRange(user, startDate, endDate);

            // Summary
            BigDecimal totalIncome = transactions.stream()
                    .filter(t -> t.getType() == Transaction.TransactionType.INCOME)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalExpenses = transactions.stream()
                    .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal netIncome = totalIncome.subtract(totalExpenses);

            // Summary table
            document.add(new Paragraph("\nSummary").setFontSize(16).setBold());
            Table summaryTable = new Table(UnitValue.createPercentArray(2)).useAllAvailableWidth();
            summaryTable.addHeaderCell(new Cell().add(new Paragraph("Category").setBold()));
            summaryTable.addHeaderCell(new Cell().add(new Paragraph("Amount").setBold()));
            
            summaryTable.addCell("Total Income");
            summaryTable.addCell("$" + totalIncome.toString());
            summaryTable.addCell("Total Expenses");
            summaryTable.addCell("$" + totalExpenses.toString());
            summaryTable.addCell(new Cell().add(new Paragraph("Net Income").setBold()));
            summaryTable.addCell(new Cell().add(new Paragraph("$" + netIncome.toString()).setBold()));

            document.add(summaryTable);

            // Category breakdown
            document.add(new Paragraph("\nExpenses by Category").setFontSize(16).setBold());
            Map<String, BigDecimal> expensesByCategory = transactions.stream()
                    .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE)
                    .collect(Collectors.groupingBy(
                            t -> t.getCategory().getName(),
                            Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                    ));

            Table categoryTable = new Table(UnitValue.createPercentArray(2)).useAllAvailableWidth();
            categoryTable.addHeaderCell(new Cell().add(new Paragraph("Category").setBold()));
            categoryTable.addHeaderCell(new Cell().add(new Paragraph("Amount").setBold()));

            expensesByCategory.forEach((category, amount) -> {
                categoryTable.addCell(category);
                categoryTable.addCell("$" + amount.toString());
            });

            document.add(categoryTable);

            // Detailed transactions
            document.add(new Paragraph("\nDetailed Transactions").setFontSize(16).setBold());
            Table transactionTable = new Table(UnitValue.createPercentArray(5)).useAllAvailableWidth();
            transactionTable.addHeaderCell(new Cell().add(new Paragraph("Date").setBold()));
            transactionTable.addHeaderCell(new Cell().add(new Paragraph("Description").setBold()));
            transactionTable.addHeaderCell(new Cell().add(new Paragraph("Category").setBold()));
            transactionTable.addHeaderCell(new Cell().add(new Paragraph("Type").setBold()));
            transactionTable.addHeaderCell(new Cell().add(new Paragraph("Amount").setBold()));

            transactions.forEach(transaction -> {
                transactionTable.addCell(transaction.getTransactionDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
                transactionTable.addCell(transaction.getDescription());
                transactionTable.addCell(transaction.getCategory().getName());
                transactionTable.addCell(transaction.getType().toString());
                String amountStr = (transaction.getType() == Transaction.TransactionType.INCOME ? "+" : "-") 
                                + "$" + transaction.getAmount().toString();
                transactionTable.addCell(amountStr);
            });

            document.add(transactionTable);

            // Footer
            document.add(new Paragraph("\nGenerated on: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")))
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(10));

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF report", e);
        }
    }

    public byte[] generateMonthlyReport(User user, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        return generateTransactionReport(user, startDate, endDate);
    }

    public byte[] generateYearlyReport(User user, int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        return generateTransactionReport(user, startDate, endDate);
    }
}