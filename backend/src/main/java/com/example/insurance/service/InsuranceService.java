package com.example.insurance.service;

import com.example.insurance.model.InsuranceRequest;
import com.example.insurance.repository.InsuranceRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;

@Service
public class InsuranceService {

    private final InsuranceRepository repository;

    public InsuranceService(InsuranceRepository repository) {
        this.repository = repository;
    }

    public InsuranceRequest calculatePremium(InsuranceRequest request) {
        BigDecimal baseRate = new BigDecimal("100.00");
        BigDecimal typeMultiplier = switch (request.getInsuranceType().toUpperCase()) {
            case "HEALTH" -> new BigDecimal("1.2");
            case "CAR" -> new BigDecimal("1.5");
            case "HOME" -> new BigDecimal("1.1");
            default -> BigDecimal.ONE;
        };

        if (request.getAge() > 50) {
            typeMultiplier = typeMultiplier.add(new BigDecimal("0.2"));
        }

        BigDecimal coverageFactor = request.getCoverageAmount().multiply(new BigDecimal("0.001"));
        
        BigDecimal premium = baseRate.multiply(typeMultiplier).add(coverageFactor);
        request.setCalculatedPremium(premium);
        
        return request;
    }

    public InsuranceRequest saveRequest(InsuranceRequest request) {
        calculatePremium(request);
        return repository.save(request);
    }

    public byte[] generatePdf(InsuranceRequest request) throws DocumentException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);

        document.open();
        document.add(new Paragraph("Insurance Policy Summary"));
        document.add(new Paragraph("------------------------------------------------"));
        document.add(new Paragraph("Name: " + request.getFirstName() + " " + request.getLastName()));
        document.add(new Paragraph("Age: " + request.getAge()));
        document.add(new Paragraph("Insurance Type: " + request.getInsuranceType()));
        document.add(new Paragraph("Coverage Amount: $" + request.getCoverageAmount()));
        document.add(new Paragraph("------------------------------------------------"));
        document.add(new Paragraph("Calculated Monthly Premium: $" + request.getCalculatedPremium()));
        document.add(new Paragraph("------------------------------------------------"));
        document.add(new Paragraph("Reference ID: " + request.getId()));
        
        document.close();
        return out.toByteArray();
    }
}
