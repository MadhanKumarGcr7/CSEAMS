package com.cseams.service;

import com.cseams.dto.ReportFilterDTO;
import com.cseams.model.*;
import com.cseams.repository.*;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.opencsv.CSVWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.OutputStream;
import java.io.Writer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private RankingRepository rankingRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ==========================================
    // 1. EVENT SUMMARY REPORT
    // ==========================================
    public void generateEventReportPdf(ReportFilterDTO filter, OutputStream out) {
        List<Event> events = getFilteredEvents(filter);

        try {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf, PageSize.A4.rotate());
            document.setMargins(30, 30, 30, 30);

            // Title
            Paragraph title = new Paragraph("Event Summary Report")
                    .setFontSize(20)
                    .setBold()
                    .setFontColor(new DeviceRgb(26, 54, 93))
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);

            // Filter details
            String filterDesc = String.format("Filters - Category: %s | Date Range: %s to %s",
                    filter.getCategory() != null && !filter.getCategory().isBlank() ? filter.getCategory() : "All",
                    filter.getStartDate() != null ? filter.getStartDate() : "Beginning",
                    filter.getEndDate() != null ? filter.getEndDate() : "End");
            document.add(new Paragraph(filterDesc).setFontSize(10).setMarginBottom(10).setFontColor(new DeviceRgb(100, 100, 100)));

            // Table Header
            float[] columnWidths = {150f, 80f, 80f, 100f, 100f, 80f, 80f};
            Table table = new Table(columnWidths);
            table.addHeaderCell(createHeaderCell("Event Name"));
            table.addHeaderCell(createHeaderCell("Category"));
            table.addHeaderCell(createHeaderCell("Event Date"));
            table.addHeaderCell(createHeaderCell("Venue"));
            table.addHeaderCell(createHeaderCell("Organiser"));
            table.addHeaderCell(createHeaderCell("Status"));
            table.addHeaderCell(createHeaderCell("Max Participants"));

            // Data
            for (Event event : events) {
                table.addCell(new Cell().add(new Paragraph(event.getEventName()).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(event.getCategory().name()).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(event.getEventDate().format(DATE_FORMATTER)).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(event.getVenue()).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(event.getOrganiser()).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(event.getStatus().name()).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(String.valueOf(event.getMaxParticipants())).setFontSize(9)));
            }

            document.add(table);
            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error writing event PDF report: " + e.getMessage(), e);
        }
    }

    public void generateEventReportCsv(ReportFilterDTO filter, Writer writer) {
        List<Event> events = getFilteredEvents(filter);
        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] headers = {"Event Name", "Category", "Event Date", "Venue", "Organiser", "Status", "Max Participants"};
            csvWriter.writeNext(headers);

            for (Event event : events) {
                String[] row = {
                        event.getEventName(),
                        event.getCategory().name(),
                        event.getEventDate().format(DATE_FORMATTER),
                        event.getVenue(),
                        event.getOrganiser(),
                        event.getStatus().name(),
                        String.valueOf(event.getMaxParticipants())
                };
                csvWriter.writeNext(row);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error writing event CSV report: " + e.getMessage(), e);
        }
    }

    private List<Event> getFilteredEvents(ReportFilterDTO filter) {
        List<Event> events = eventRepository.findAll();
        return events.stream().filter(e -> {
            if (filter.getCategory() != null && !filter.getCategory().isBlank()) {
                if (!e.getCategory().name().equalsIgnoreCase(filter.getCategory())) {
                    return false;
                }
            }
            if (filter.getStartDate() != null && e.getEventDate().isBefore(filter.getStartDate())) {
                return false;
            }
            if (filter.getEndDate() != null && e.getEventDate().isAfter(filter.getEndDate())) {
                return false;
            }
            if (filter.getDeptId() != null) {
                if (e.getDepartment() == null || !e.getDepartment().getDeptId().equals(filter.getDeptId())) {
                    return false;
                }
            }
            return true;
        }).collect(Collectors.toList());
    }

    // ==========================================
    // 2. PARTICIPATION REPORT
    // ==========================================
    public void generateParticipationReportPdf(ReportFilterDTO filter, OutputStream out) {
        List<Participation> participations = getFilteredParticipations(filter);

        try {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf, PageSize.A4.rotate());
            document.setMargins(30, 30, 30, 30);

            // Title
            Paragraph title = new Paragraph("Participation & Outcomes Report")
                    .setFontSize(20)
                    .setBold()
                    .setFontColor(new DeviceRgb(26, 54, 93))
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);

            // Table Header
            float[] columnWidths = {100f, 70f, 80f, 120f, 70f, 65f, 65f, 65f, 65f};
            Table table = new Table(columnWidths);
            table.addHeaderCell(createHeaderCell("Student Name"));
            table.addHeaderCell(createHeaderCell("Roll Number"));
            table.addHeaderCell(createHeaderCell("Department"));
            table.addHeaderCell(createHeaderCell("Event Name"));
            table.addHeaderCell(createHeaderCell("Approval"));
            table.addHeaderCell(createHeaderCell("Attendance"));
            table.addHeaderCell(createHeaderCell("Outcome"));
            table.addHeaderCell(createHeaderCell("Level"));
            table.addHeaderCell(createHeaderCell("Reg Date"));

            // Data
            for (Participation part : participations) {
                table.addCell(new Cell().add(new Paragraph(part.getStudent().getFullName()).setFontSize(8)));
                table.addCell(new Cell().add(new Paragraph(part.getStudent().getRollNumber()).setFontSize(8)));
                table.addCell(new Cell().add(new Paragraph(part.getStudent().getDepartment().getDeptCode()).setFontSize(8)));
                table.addCell(new Cell().add(new Paragraph(part.getEvent().getEventName()).setFontSize(8)));
                table.addCell(new Cell().add(new Paragraph(part.getApprovalStatus().name()).setFontSize(8)));
                table.addCell(new Cell().add(new Paragraph(part.getAttendanceStatus().name().replace("_", " ")).setFontSize(8)));
                table.addCell(new Cell().add(new Paragraph(part.getResultPosition().name().replace("_", " ")).setFontSize(8)));
                table.addCell(new Cell().add(new Paragraph(part.getEventLevel().name()).setFontSize(8)));
                table.addCell(new Cell().add(new Paragraph(part.getRegDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).setFontSize(8)));
            }

            document.add(table);
            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error writing participation PDF report: " + e.getMessage(), e);
        }
    }

    public void generateParticipationReportCsv(ReportFilterDTO filter, Writer writer) {
        List<Participation> participations = getFilteredParticipations(filter);
        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] headers = {"Student Name", "Roll Number", "Department", "Event Name", "Approval Status", "Attendance Status", "Result Position", "Event Level", "Registration Date"};
            csvWriter.writeNext(headers);

            for (Participation part : participations) {
                String[] row = {
                        part.getStudent().getFullName(),
                        part.getStudent().getRollNumber(),
                        part.getStudent().getDepartment().getDeptCode(),
                        part.getEvent().getEventName(),
                        part.getApprovalStatus().name(),
                        part.getAttendanceStatus().name().replace("_", " "),
                        part.getResultPosition().name().replace("_", " "),
                        part.getEventLevel().name(),
                        part.getRegDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                };
                csvWriter.writeNext(row);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error writing participation CSV report: " + e.getMessage(), e);
        }
    }

    private List<Participation> getFilteredParticipations(ReportFilterDTO filter) {
        List<Participation> participations = participationRepository.findAll();
        return participations.stream().filter(p -> {
            if (filter.getCategory() != null && !filter.getCategory().isBlank()) {
                if (!p.getEvent().getCategory().name().equalsIgnoreCase(filter.getCategory())) {
                    return false;
                }
            }
            if (filter.getDeptId() != null) {
                if (p.getStudent().getDepartment() == null || !p.getStudent().getDepartment().getDeptId().equals(filter.getDeptId())) {
                    return false;
                }
            }
            if (filter.getYearOfStudy() != null) {
                if (p.getStudent().getYearOfStudy() != filter.getYearOfStudy()) {
                    return false;
                }
            }
            if (filter.getLevel() != null && !filter.getLevel().isBlank()) {
                if (!p.getEventLevel().name().equalsIgnoreCase(filter.getLevel())) {
                    return false;
                }
            }
            return true;
        }).collect(Collectors.toList());
    }

    // ==========================================
    // 3. LEADERBOARD REPORT
    // ==========================================
    public void generateLeaderboardReportPdf(ReportFilterDTO filter, OutputStream out) {
        List<Ranking> rankings = getFilteredRankings(filter);

        try {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf, PageSize.A4);
            document.setMargins(30, 30, 30, 30);

            // Title
            Paragraph title = new Paragraph("Leaderboard Ranking Report")
                    .setFontSize(20)
                    .setBold()
                    .setFontColor(new DeviceRgb(26, 54, 93))
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);

            // Table Header
            float[] columnWidths = {50f, 100f, 150f, 80f, 60f, 60f};
            Table table = new Table(columnWidths);
            table.addHeaderCell(createHeaderCell("Rank"));
            table.addHeaderCell(createHeaderCell("Roll Number"));
            table.addHeaderCell(createHeaderCell("Student Name"));
            table.addHeaderCell(createHeaderCell("Department"));
            table.addHeaderCell(createHeaderCell("Total Points"));
            table.addHeaderCell(createHeaderCell("Events Attended"));

            // Data
            for (int i = 0; i < rankings.size(); i++) {
                Ranking r = rankings.get(i);
                table.addCell(new Cell().add(new Paragraph(String.valueOf(i + 1)).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(r.getStudent().getRollNumber()).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(r.getStudent().getFullName()).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(r.getStudent().getDepartment().getDeptCode()).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(String.valueOf(r.getTotalPoints())).setFontSize(9)));
                table.addCell(new Cell().add(new Paragraph(String.valueOf(r.getEventsCount())).setFontSize(9)));
            }

            document.add(table);
            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error writing leaderboard PDF report: " + e.getMessage(), e);
        }
    }

    public void generateLeaderboardReportCsv(ReportFilterDTO filter, Writer writer) {
        List<Ranking> rankings = getFilteredRankings(filter);
        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] headers = {"Rank", "Roll Number", "Student Name", "Department", "Total Points", "Events Attended"};
            csvWriter.writeNext(headers);

            for (int i = 0; i < rankings.size(); i++) {
                Ranking r = rankings.get(i);
                String[] row = {
                        String.valueOf(i + 1),
                        r.getStudent().getRollNumber(),
                        r.getStudent().getFullName(),
                        r.getStudent().getDepartment().getDeptCode(),
                        String.valueOf(r.getTotalPoints()),
                        String.valueOf(r.getEventsCount())
                };
                csvWriter.writeNext(row);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error writing leaderboard CSV report: " + e.getMessage(), e);
        }
    }

    private List<Ranking> getFilteredRankings(ReportFilterDTO filter) {
        List<Ranking> rankings = rankingRepository.findAllOrderedOverall();
        return rankings.stream().filter(r -> {
            if (filter.getDeptId() != null) {
                if (r.getStudent().getDepartment() == null || !r.getStudent().getDepartment().getDeptId().equals(filter.getDeptId())) {
                    return false;
                }
            }
            if (filter.getYearOfStudy() != null) {
                if (r.getStudent().getYearOfStudy() != filter.getYearOfStudy()) {
                    return false;
                }
            }
            return true;
        }).collect(Collectors.toList());
    }

    // --- Table Cell Helpers ---
    private Cell createHeaderCell(String text) {
        return new Cell()
                .add(new Paragraph(text).setFontSize(9).setBold().setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(new DeviceRgb(26, 54, 93))
                .setTextAlignment(TextAlignment.CENTER);
    }
}
class ColorConstants {
    public static final DeviceRgb WHITE = new DeviceRgb(255, 255, 255);
}
