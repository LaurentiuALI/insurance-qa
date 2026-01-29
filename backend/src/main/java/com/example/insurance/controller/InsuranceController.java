package com.example.insurance.controller;

import com.example.insurance.model.InsuranceRequest;
import com.example.insurance.service.InsuranceService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/insurance")
@CrossOrigin(origins = "http://localhost:4200")
public class InsuranceController {

    private final InsuranceService service;

    public InsuranceController(InsuranceService service) {
        this.service = service;
    }

    @PostMapping("/calculate")
    public ResponseEntity<InsuranceRequest> calculate(@RequestBody InsuranceRequest request) {
        return ResponseEntity.ok(service.calculatePremium(request));
    }

    @PostMapping("/finalize")
    public ResponseEntity<byte[]> finalizeAndDownload(@RequestBody InsuranceRequest request) {
        try {
            InsuranceRequest saved = service.saveRequest(request);
            byte[] pdfBytes = service.generatePdf(saved);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=policy_" + saved.getId() + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
