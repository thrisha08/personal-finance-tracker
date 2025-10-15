package com.personalfinance.controller;

import com.personalfinance.entity.User;
import com.personalfinance.service.ReportService;
import com.personalfinance.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private UserService userService;

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadReport(
            @RequestParam("type") String type,
            @RequestParam(value = "startDate", required = false) String startDateStr,
            @RequestParam(value = "endDate", required = false) String endDateStr,
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "month", required = false) Integer month,
            Authentication authentication) {

        try {
            User user = userService.findByUsername(authentication.getName());
            byte[] pdfData;
            String filename;

            switch (type) {
                case "custom":
                    LocalDate startDate = LocalDate.parse(startDateStr);
                    LocalDate endDate = LocalDate.parse(endDateStr);
                    pdfData = reportService.generateTransactionReport(user, startDate, endDate);
                    filename = "financial-report-" + startDateStr + "-to-" + endDateStr + ".pdf";
                    break;

                case "monthly":
                    if (year == null || month == null) {
                        year = LocalDate.now().getYear();
                        month = LocalDate.now().getMonthValue();
                    }
                    pdfData = reportService.generateMonthlyReport(user, year, month);
                    filename = "monthly-report-" + year + "-" + String.format("%02d", month) + ".pdf";
                    break;

                case "yearly":
                    if (year == null) {
                        year = LocalDate.now().getYear();
                    }
                    pdfData = reportService.generateYearlyReport(user, year);
                    filename = "yearly-report-" + year + ".pdf";
                    break;

                default:
                    return ResponseEntity.badRequest().build();
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(pdfData.length);

            return new ResponseEntity<>(pdfData, headers, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/current-month")
    public ResponseEntity<byte[]> downloadCurrentMonthReport(Authentication authentication) {
        LocalDate now = LocalDate.now();
        return downloadReport("monthly", null, null, now.getYear(), now.getMonthValue(), authentication);
    }

    @GetMapping("/current-year")
    public ResponseEntity<byte[]> downloadCurrentYearReport(Authentication authentication) {
        LocalDate now = LocalDate.now();
        return downloadReport("yearly", null, null, now.getYear(), null, authentication);
    }
}