package com.mgt.service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.mgt.model.PaymentReceipt;
import com.mgt.model.PaymentTransaction;

@Service
public class PaymentReceiptPdfService {

    private static final DeviceRgb GREEN_DARK  = new DeviceRgb(0x06, 0x4e, 0x3b);
    private static final DeviceRgb GREEN_MID   = new DeviceRgb(0x05, 0x96, 0x69);
    private static final DeviceRgb GOLD        = new DeviceRgb(0xf5, 0x9e, 0x0b);
    private static final DeviceRgb LIGHT_GREEN = new DeviceRgb(0xf0, 0xfd, 0xf4);
    private static final DeviceRgb BORDER_CLR  = new DeviceRgb(0xe2, 0xe8, 0xf0);
    private static final DeviceRgb GRAY_TEXT   = new DeviceRgb(0x64, 0x74, 0x8b);

    /**
     * Payment receipt PDF generate করে byte[] হিসেবে return করে।
     */
    public byte[] generate(PaymentReceipt receipt, PaymentTransaction txn) {

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter   writer = new PdfWriter(out);
            PdfDocument pdf    = new PdfDocument(writer);
            Document    doc    = new Document(pdf, PageSize.A4);
            doc.setMargins(40, 50, 40, 50);

            // ── HEADER BAR ──────────────────────────────────────────────
            Table header = new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBackgroundColor(GREEN_DARK)
                .setBorder(Border.NO_BORDER);

            Cell hCell = new Cell()
                .add(new Paragraph("গণপ্রজাতন্ত্রী বাংলাদেশ সরকার")
                    .setFontSize(14).setBold().setFontColor(ColorConstants.WHITE)
                    .setTextAlignment(TextAlignment.CENTER).setMarginBottom(2))
                .add(new Paragraph("GOVERNMENT OF THE PEOPLE'S REPUBLIC OF BANGLADESH")
                    .setFontSize(9).setFontColor(new DeviceRgb(200, 230, 210))
                    .setTextAlignment(TextAlignment.CENTER).setMarginBottom(6))
                .add(new Paragraph("পেমেন্ট রশিদ — Official Payment Receipt")
                    .setFontSize(16).setBold().setFontColor(GOLD)
                    .setTextAlignment(TextAlignment.CENTER))
                .setBorder(Border.NO_BORDER)
                .setPadding(18);

            header.addCell(hCell);
            doc.add(header);

            // Gold divider
            doc.add(new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBackgroundColor(GOLD).setHeight(5)
                .setBorder(Border.NO_BORDER));

            doc.add(new Paragraph("\n"));

            // ── SUCCESS BADGE ────────────────────────────────────────────
            doc.add(new Paragraph("✓  পেমেন্ট সফল হয়েছে")
                .setFontSize(13).setBold().setFontColor(GREEN_MID)
                .setBackgroundColor(LIGHT_GREEN)
                .setPadding(10).setTextAlignment(TextAlignment.CENTER)
                .setBorder(new SolidBorder(GREEN_MID, 1))
                .setMarginBottom(18));

            // ── RECEIPT NO ROW ────────────────────────────────────────────
            Table recNoTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBorder(Border.NO_BORDER)
                .setMarginBottom(6);

            recNoTable.addCell(cell("রশিদ নম্বর", true, TextAlignment.LEFT));
            recNoTable.addCell(cell(receipt.getReceiptNo(), false, TextAlignment.RIGHT)
                .setFontColor(new DeviceRgb(0x03, 0x69, 0xa1)).setBold().setFontSize(12));
            doc.add(recNoTable);

            doc.add(new LineSeparator(new SolidLine(0.5f)).setMarginBottom(14));

            // ── DETAILS TABLE ─────────────────────────────────────────────
            Table details = new Table(UnitValue.createPercentArray(new float[]{3, 5}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBorder(new SolidBorder(BORDER_CLR, 1))
                .setBorderRadius(null)
                .setMarginBottom(16);

            addRow(details, "নাগরিকের নাম",    receipt.getCitizenName());
            addRow(details, "NID নম্বর",         receipt.getCitizenNid());
            addRow(details, "মোবাইল",            txn != null ? txn.getMobile() : "—");
            addRow(details, "ইমেইল",             txn != null && txn.getEmail() != null ? txn.getEmail() : "—");
            addRow(details, "সেবার ধরন",         serviceLabel(receipt.getServiceType()));
            addRow(details, "বিবরণ",             receipt.getDescription() != null ? receipt.getDescription() : "—");
            addRow(details, "পেমেন্ট পদ্ধতি",   receipt.getMethod());
            addRow(details, "Transaction Ref",   txn != null ? txn.getTxnRef() : "—");
            addRow(details, "পেমেন্টের সময়",
                receipt.getIssuedAt() != null
                    ? receipt.getIssuedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))
                    : "—");

            doc.add(details);

            // ── AMOUNT BOX ────────────────────────────────────────────────
            Table amtTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBackgroundColor(LIGHT_GREEN)
                .setBorder(new SolidBorder(GREEN_MID, 1.5f))
                .setMarginBottom(24);

            amtTable.addCell(new Cell()
                .add(new Paragraph("মোট পরিশোধিত পরিমাণ").setBold().setFontSize(12)
                    .setFontColor(GREEN_DARK).setTextAlignment(TextAlignment.LEFT))
                .setBorder(Border.NO_BORDER).setPadding(14));

            amtTable.addCell(new Cell()
                .add(new Paragraph(String.format("৳ %,.2f", receipt.getAmount()))
                    .setBold().setFontSize(18).setFontColor(new DeviceRgb(0x16, 0x63, 0x34))
                    .setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER).setPadding(14));

            doc.add(amtTable);

            // ── FOOTER ────────────────────────────────────────────────────
            doc.add(new LineSeparator(new SolidLine(0.5f)).setMarginBottom(10));
            doc.add(new Paragraph(
                "এই রশিদ E-Governance Municipal Portal থেকে স্বয়ংক্রিয়ভাবে তৈরি হয়েছে। " +
                "এটি একটি বৈধ পরিশোধের প্রমাণপত্র।")
                .setFontSize(9).setFontColor(GRAY_TEXT)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(4));
            doc.add(new Paragraph("© " + java.time.Year.now().getValue() +
                " E-Governance Management System — Municipality. All rights reserved.")
                .setFontSize(8).setFontColor(GRAY_TEXT)
                .setTextAlignment(TextAlignment.CENTER));

            doc.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return out.toByteArray();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void addRow(Table table, String label, String value) {
        table.addCell(new Cell()
            .add(new Paragraph(label).setFontSize(11).setFontColor(GRAY_TEXT).setBold())
            .setBackgroundColor(new DeviceRgb(0xf8, 0xfa, 0xfc))
            .setPadding(10).setBorderRight(new SolidBorder(BORDER_CLR, 1))
            .setBorderBottom(new SolidBorder(BORDER_CLR, 1)).setBorderTop(Border.NO_BORDER)
            .setBorderLeft(Border.NO_BORDER));

        table.addCell(new Cell()
            .add(new Paragraph(value != null ? value : "—").setFontSize(11))
            .setPadding(10).setBorderBottom(new SolidBorder(BORDER_CLR, 1))
            .setBorderTop(Border.NO_BORDER).setBorderRight(Border.NO_BORDER)
            .setBorderLeft(Border.NO_BORDER));
    }

    private Cell cell(String text, boolean isLabel, TextAlignment align) {
        Cell c = new Cell()
            .add(new Paragraph(text).setFontSize(isLabel ? 11 : 12)
                .setFontColor(isLabel ? GRAY_TEXT : ColorConstants.BLACK)
                .setTextAlignment(align))
            .setBorder(Border.NO_BORDER).setPadding(4);
        return c;
    }

    private String serviceLabel(String type) {
        if (type == null) return "—";
        return switch (type) {
            case "WaterBill"       -> "পানি বিল — Water Bill";
            case "TradeLicense"    -> "ট্রেড লাইসেন্স — Trade License";
            case "HoldingTax"      -> "হোল্ডিং ট্যাক্স — Holding Tax";
            case "ETender"         -> "ই-টেন্ডার — E-Tender";
            case "BirthCertificate"-> "জন্ম সনদ — Birth Certificate";
            default -> type;
        };
    }
}
