package com.mgt.service;

import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.*;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.*;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.layout.*;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.*;
import com.mgt.model.EpiChild;
import com.mgt.model.EpiVaccination;
import org.springframework.stereotype.Service;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.pdf.PdfPage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class EpiCardPdfService {

    private static final DateTimeFormatter FMT        = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final String            LOGO_PATH  = "src/main/resources/static/logo.png";
    private static final String            FONT_PATH  = "src/main/resources/static/SolaimanLipi.ttf";

    // Modern Teal & Emerald Corporate Color Palette
    private static final DeviceRgb GREEN   = new DeviceRgb(11,  75,  61);
    private static final DeviceRgb LGREEN  = new DeviceRgb(16,  125, 95);
    private static final DeviceRgb AMBER   = new DeviceRgb(217, 119, 6);
    private static final DeviceRgb BGGREEN = new DeviceRgb(240, 250, 246);
    private static final DeviceRgb BGHEAD  = new DeviceRgb(11,  75,  61);
    private static final DeviceRgb TEXT_DARK = new DeviceRgb(30, 30, 30);
    private static final DeviceRgb GRAY    = new DeviceRgb(75,  85,  99);
    private static final DeviceRgb LGRAY   = new DeviceRgb(241, 245, 249);
    private static final DeviceRgb BORDER_G = new DeviceRgb(209, 235, 224);
    private static final DeviceRgb ALTROW  = new DeviceRgb(248, 250, 252);
    private static final DeviceRgb WHITE   = new DeviceRgb(255, 255, 255);

    public byte[] generate(EpiChild child, List<EpiVaccination> vaccinations) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);

            PdfPage page = pdf.addNewPage(PageSize.A4);

            Document doc = new Document(pdf, PageSize.A4);
            doc.setMargins(40, 40, 40, 40);

            // ── Bangla font ──────────────────────────────────────
            PdfFont banglaFont = null;
            File fontFile = new File(FONT_PATH);
            if (fontFile.exists()) {
                banglaFont = PdfFontFactory.createFont(
                        FONT_PATH,
                        PdfEncodings.IDENTITY_H,
                        PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED
                );
                doc.setFont(banglaFont);
            }

            float W = PageSize.A4.getWidth();
            float H = PageSize.A4.getHeight();

            // ── Premium Outer Borders ─────────────────────────────
            PdfCanvas canvas = new PdfCanvas(page);
            canvas.setStrokeColor(GREEN)
                  .setLineWidth(2.0f)
                  .rectangle(20, 20, W - 40, H - 40)
                  .stroke();

            canvas.setStrokeColor(AMBER)
                  .setLineWidth(0.8f)
                  .rectangle(24, 24, W - 48, H - 48)
                  .stroke();
            canvas.release();

            // ── Header Layout (Logo Left, Title Center-Right) ─────
            Table headerTable = new Table(new float[]{15, 85}).setWidth(UnitValue.createPercentValue(100)).setMarginBottom(15);
            
            File logoFile = new File(LOGO_PATH);
            if (logoFile.exists()) {
                try {
                    byte[] logoBytes = java.nio.file.Files.readAllBytes(logoFile.toPath());
                    Image img = new Image(ImageDataFactory.create(logoBytes)).setWidth(52);
                    headerTable.addCell(new Cell().add(img).setBorder(null).setVerticalAlignment(VerticalAlignment.MIDDLE));
                    
                    // Watermark (Centered Background)
                    Image wm = new Image(ImageDataFactory.create(logoBytes))
                               .setFixedPosition((W / 2) - 125, (H / 2) - 125)
                               .setWidth(250).setOpacity(0.04f);
                    doc.add(wm);
                } catch (Exception e) {
                    headerTable.addCell(new Cell().setBorder(null));
                }
            } else {
                headerTable.addCell(new Cell().setBorder(null));
            }

            // Typography Container
            Cell titlesCell = new Cell().setBorder(null).setVerticalAlignment(VerticalAlignment.MIDDLE).setPaddingLeft(10);
            titlesCell.add(new Paragraph("Government of the People's Republic of Bangladesh").setFontSize(10).setBold().setFontColor(GREEN).setMargin(0));
            titlesCell.add(new Paragraph("Health Services Division — EPI Vaccination Programme").setFontSize(14).setBold().setFontColor(LGREEN).setMargin(0).setMarginTop(2));
            titlesCell.add(new Paragraph("EXPANDED PROGRAMME ON IMMUNIZATION — CHILD VACCINATION CARD").setFontSize(8.5f).setFontColor(GRAY).setMargin(0).setMarginTop(1));
            headerTable.addCell(titlesCell);
            doc.add(headerTable);

            // ── Modern Card Badge / Banner ────────────────────────
            Table banner = new Table(new float[]{50, 50}).setWidth(UnitValue.createPercentValue(100)).setMarginBottom(15);
            
            Cell cardNoCell = new Cell()
                    .add(new Paragraph("CARD NO:  " + safe(child.getCardNo())).setBold().setFontSize(12).setFontColor(GREEN))
                    .setBackgroundColor(BGGREEN).setPadding(10)
                    .setBorder(new SolidBorder(BORDER_G, 1f))
                    .setBorderRight(null);
            if (banglaFont != null) cardNoCell.setFont(banglaFont);
            banner.addCell(cardNoCell);

            Cell statusCell = new Cell()
                    .add(new Paragraph("Issue Date: " + LocalDate.now().format(FMT)).setFontSize(8.5f).setFontColor(GRAY))
                    .add(new Paragraph("Status: " + safe(child.getStatus())).setFontSize(10).setBold().setFontColor(AMBER))
                    .setBackgroundColor(BGGREEN).setPadding(8).setPaddingRight(12)
                    .setBorder(new SolidBorder(BORDER_G, 1f))
                    .setBorderLeft(null)
                    .setTextAlignment(TextAlignment.RIGHT);
            if (banglaFont != null) statusCell.setFont(banglaFont);
            banner.addCell(statusCell);
            doc.add(banner);

            // ── Child Info Section (No Background, Title with Colon) ──
            addSectionTitle(doc, "Child & Guardian Information", banglaFont);
            
            Table infoGrid = new Table(new float[]{20, 30, 20, 30}).setWidth(UnitValue.createPercentValue(100)).setMarginBottom(15);
            
            addGridRow(infoGrid, "Child Name", safe(child.getChildName()), "Date of Birth", fmt(child.getDateOfBirth()), banglaFont);
            addGridRow(infoGrid, "Gender", safe(child.getGender()), "Guardian Phone", safe(child.getGuardianPhone()), banglaFont);
            addGridRow(infoGrid, "Father's Name", safe(child.getFatherName()), "Mother's Name", safe(child.getMotherName()), banglaFont);
            addGridRow(infoGrid, "Ward", safe(child.getWard()), "Upazila", safe(child.getUpazila()), banglaFont);
            
            // Last line spanning with District (No Background, Border Only)
            Cell distLabel = new Cell().add(new Paragraph("District:").setBold().setFontSize(8.5f).setFontColor(GREEN)).setPadding(5).setBorder(new SolidBorder(LGRAY, 0.5f));
            Cell distVal = new Cell(1, 3).add(new Paragraph(safe(child.getDistrict())).setFontSize(8.5f)).setPadding(5).setBorder(new SolidBorder(LGRAY, 0.5f));
            if (banglaFont != null) { distLabel.setFont(fontFile.exists() ? banglaFont : null); distVal.setFont(banglaFont); }
            infoGrid.addCell(distLabel).addCell(distVal);
            
            doc.add(infoGrid);

            // ── Vaccination Schedule Table ─────────────────────────────
            addSectionTitle(doc, "Vaccination Schedule", banglaFont);

            Table schedule = new Table(new float[]{5, 23, 10, 17, 17, 16, 12})
                              .setWidth(UnitValue.createPercentValue(100))
                              .setMarginBottom(20);

            String[] headers = { "#", "Vaccine Name", "Dose", "Scheduled Date", "Given Date", "Health Center", "Status" };
            for (String h : headers) {
                Cell hCell = new Cell()
                        .add(new Paragraph(h).setBold().setFontSize(8f).setFontColor(WHITE))
                        .setBackgroundColor(BGHEAD).setPadding(7).setBorder(new SolidBorder(GREEN, 0.5f));
                if (banglaFont != null) hCell.setFont(banglaFont);
                schedule.addHeaderCell(hCell);
            }

            int i = 1;
            if (vaccinations != null) {
                for (EpiVaccination v : vaccinations) {
                    DeviceRgb rowBg = (i % 2 == 0) ? ALTROW : WHITE;
                    DeviceRgb statusColor = statusColor(v.getStatus());

                    schedule.addCell(dataCell(String.valueOf(i++), rowBg, banglaFont));
                    schedule.addCell(dataCell(safe(v.getVaccineName()), rowBg, banglaFont));
                    schedule.addCell(dataCell(safe(v.getDoseNo()), rowBg, banglaFont));
                    schedule.addCell(dataCell(fmt(v.getScheduledDate()), rowBg, banglaFont));
                    schedule.addCell(dataCell(fmt(v.getGivenDate()), rowBg, banglaFont));
                    schedule.addCell(dataCell(safe(v.getHealthCenter()), rowBg, banglaFont));

                    Cell statusCell1 = new Cell()
                            .add(new Paragraph(safe(v.getStatus())).setBold().setFontSize(8f).setFontColor(statusColor))
                            .setBackgroundColor(rowBg).setPadding(6)
                            .setBorder(new SolidBorder(LGRAY, 0.5f));
                    if (banglaFont != null) statusCell1.setFont(banglaFont);
                    schedule.addCell(statusCell1);
                }
            }
            doc.add(schedule);

            // ── Signature Alignment ───────────────────────────────────
            Table sign = new Table(new float[]{50, 50}).setWidth(UnitValue.createPercentValue(100)).setMarginTop(25);
            sign.addCell(new Cell()
                    .add(new Paragraph("__________________________").setFontSize(9).setFontColor(GRAY))
                    .add(new Paragraph("Health Worker / Vaccinator").setFontSize(8.5f).setBold().setFontColor(GREEN).setMarginTop(3))
                    .setBorder(null).setPaddingLeft(10));
            sign.addCell(new Cell()
                    .add(new Paragraph("__________________________").setFontSize(9).setFontColor(GRAY).setTextAlignment(TextAlignment.RIGHT))
                    .add(new Paragraph("Health Officer / Authority").setFontSize(8.5f).setBold().setFontColor(GREEN).setMarginTop(3).setTextAlignment(TextAlignment.RIGHT))
                    .setBorder(null).setPaddingRight(10));
            doc.add(sign);

            // ── Footer Copyright ──────────────────────────────────────
            doc.add(new Paragraph("EPI Card | Health Department | Government of the People's Republic of Bangladesh")
                    .setTextAlignment(TextAlignment.CENTER).setFontSize(8f)
                    .setFontColor(GRAY).setMarginTop(25));

            doc.close();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to generate EPI PDF", e);
        }
        return out.toByteArray();
    }

    // ── Helper Methods for Grid Structure ─────────────────────────────

    private void addSectionTitle(Document doc, String text, PdfFont font) {
        Paragraph p = new Paragraph(text).setBold().setFontSize(11f).setFontColor(GREEN)
                       .setMarginTop(12).setMarginBottom(6)
                       .setBorderBottom(new SolidBorder(LGREEN, 1.2f));
        if (font != null) p.setFont(font);
        doc.add(p);
    }

    // 🎯 ফিক্সড গ্রিড রো: ব্যাকগ্রাউন্ড কালার রিমুভ করা হয়েছে এবং টাইটেলের পর কোলন (:) যুক্ত করা হয়েছে
    private void addGridRow(Table table, String f1Label, String f1Val, String f2Label, String f2Val, PdfFont font) {
        Cell l1 = new Cell().add(new Paragraph(f1Label + ":").setBold().setFontSize(8.5f).setFontColor(GREEN)).setPadding(5).setBorder(new SolidBorder(LGRAY, 0.5f));
        Cell v1 = new Cell().add(new Paragraph(f1Val.isBlank() ? "—" : f1Val).setFontSize(8.5f)).setPadding(5).setBorder(new SolidBorder(LGRAY, 0.5f));
        Cell l2 = new Cell().add(new Paragraph(f2Label + ":").setBold().setFontSize(8.5f).setFontColor(GREEN)).setPadding(5).setBorder(new SolidBorder(LGRAY, 0.5f));
        Cell v2 = new Cell().add(new Paragraph(f2Val.isBlank() ? "—" : f2Val).setFontSize(8.5f)).setPadding(5).setBorder(new SolidBorder(LGRAY, 0.5f));
        
        if (font != null) {
            l1.setFont(font); v1.setFont(font);
            l2.setFont(font); v2.setFont(font);
        }
        table.addCell(l1).addCell(v1).addCell(l2).addCell(v2);
    }

    private Cell dataCell(String text, DeviceRgb bg, PdfFont font) {
        Cell c = new Cell()
                .add(new Paragraph(text == null || text.isBlank() ? "—" : text).setFontSize(8f).setFontColor(TEXT_DARK))
                .setBackgroundColor(bg).setPadding(6)
                .setBorder(new SolidBorder(LGRAY, 0.5f));
        if (font != null) c.setFont(font);
        return c;
    }

    private DeviceRgb statusColor(String status) {
        if (status == null) return GRAY;
        
        switch (status.trim()) {
            case "Given":
                return new DeviceRgb(16, 125, 95);
            case "Due":
                return new DeviceRgb(217, 119, 6);
            case "Missed":
                return new DeviceRgb(220, 38, 38);
            case "Scheduled":
                return new DeviceRgb(37, 99, 235);
            default:
                return GRAY;
        }
    }

    private String fmt(LocalDate d) {
        return d != null ? d.format(FMT) : "—";
    }

    private String safe(Object v) {
        return v == null ? "" : v.toString();
    }
}