package com.cseams.service;

import com.cseams.model.Achievement;
import com.cseams.repository.AchievementRepository;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;

@Service
@Transactional
public class CertificateService {

    @Autowired
    private AchievementRepository achievementRepository;

    @Value("${app.certificates.dir:uploads/certificates/}")
    private String certificatesDir;

    public String generateCertificate(Long achievementId) {
        Achievement achievement = achievementRepository.findById(achievementId)
                .orElseThrow(() -> new RuntimeException("Achievement record not found"));

        String fileName = "certificate_" + achievementId + ".pdf";
        File dir = new File(certificatesDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File destFile = new File(dir, fileName);

        try {
            PdfWriter writer = new PdfWriter(new FileOutputStream(destFile));
            PdfDocument pdf = new PdfDocument(writer);
            // Certificate is landscape format
            pdf.setDefaultPageSize(PageSize.A4.rotate());
            Document document = new Document(pdf);
            document.setMargins(40, 40, 40, 40);

            // Create a border layout
            Table borderTable = new Table(1);
            borderTable.setWidth(PageSize.A4.rotate().getWidth() - 80);
            borderTable.setHeight(PageSize.A4.rotate().getHeight() - 80);
            borderTable.setBorder(new SolidBorder(new DeviceRgb(197, 160, 89), 6)); // gold/bronze border
            
            Cell cell = new Cell();
            cell.setBorder(Border.NO_BORDER);
            cell.setVerticalAlignment(VerticalAlignment.MIDDLE);
            cell.setTextAlignment(TextAlignment.CENTER);

            // Add certificate contents
            Paragraph title = new Paragraph("CERTIFICATE OF ACHIEVEMENT")
                    .setFontSize(28)
                    .setBold()
                    .setFontColor(new DeviceRgb(26, 54, 93))
                    .setMarginBottom(20);
            cell.add(title);

            Paragraph subtitle = new Paragraph("This is proudly presented to")
                    .setFontSize(16)
                    .setItalic()
                    .setFontColor(ColorConstants.GRAY)
                    .setMarginBottom(10);
            cell.add(subtitle);

            Paragraph name = new Paragraph(achievement.getStudent().getFullName())
                    .setFontSize(24)
                    .setBold()
                    .setFontColor(new DeviceRgb(197, 160, 89))
                    .setMarginBottom(5);
            cell.add(name);

            Paragraph roll = new Paragraph("Roll Number: " + achievement.getStudent().getRollNumber())
                    .setFontSize(14)
                    .setFontColor(ColorConstants.DARK_GRAY)
                    .setMarginBottom(20);
            cell.add(roll);

            Paragraph details = new Paragraph("for securing the position of")
                    .setFontSize(14)
                    .setItalic()
                    .setFontColor(ColorConstants.GRAY)
                    .setMarginBottom(10);
            cell.add(details);

            Paragraph position = new Paragraph(achievement.getAchievementType().toString().replace("_", " "))
                    .setFontSize(22)
                    .setBold()
                    .setFontColor(new DeviceRgb(26, 54, 93))
                    .setMarginBottom(15);
            cell.add(position);

            Paragraph event = new Paragraph("in the event \"" + achievement.getEvent().getEventName() + "\"")
                    .setFontSize(16)
                    .setBold()
                    .setFontColor(ColorConstants.DARK_GRAY)
                    .setMarginBottom(10);
            cell.add(event);

            Paragraph date = new Paragraph("held on " + achievement.getAwardedDate().toString() + ".")
                    .setFontSize(14)
                    .setFontColor(ColorConstants.DARK_GRAY)
                    .setMarginBottom(30);
            cell.add(date);

            // Signatures row
            Table sigTable = new Table(2);
            sigTable.setWidth(500);
            sigTable.setMarginLeft((PageSize.A4.rotate().getWidth() - 80 - 500) / 2);
            
            Cell sig1 = new Cell().add(new Paragraph("_____________________\nOrganiser Signature").setFontSize(12)).setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.CENTER);
            Cell sig2 = new Cell().add(new Paragraph("_____________________\nPrincipal Signature").setFontSize(12)).setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.CENTER);
            sigTable.addCell(sig1);
            sigTable.addCell(sig2);

            cell.add(sigTable);
            borderTable.addCell(cell);
            document.add(borderTable);
            document.close();

            // Save path relative to context path
            String relativePath = "/" + certificatesDir + fileName;
            // Clean up double slashes
            relativePath = relativePath.replaceAll("//+", "/");
            achievement.setCertificatePath(relativePath);
            achievementRepository.save(achievement);

            return relativePath;
        } catch (Exception e) {
            throw new RuntimeException("Error generating certificate PDF: " + e.getMessage(), e);
        }
    }
}
