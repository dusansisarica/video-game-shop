package github.com.dusansisarica.videogameshop.controller;

import github.com.dusansisarica.videogameshop.dto.SalesReportDto;
import github.com.dusansisarica.videogameshop.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping(value = "api/report")
@CrossOrigin
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping
    public ResponseEntity<SalesReportDto> getReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate from,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate to
    ) {
        SalesReportDto report = reportService.generateSalesReport(from, to);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/pdf")
public ResponseEntity<byte[]> downloadPdf(
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate from,
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate to
    ) {
        SalesReportDto report = reportService.generateSalesReport(from, to);

        byte[] pdf = reportService.generatePdf(report);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("filename", "sales_report.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

}
