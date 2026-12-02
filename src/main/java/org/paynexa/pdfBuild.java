package org.paynexa;

import org.openpdf.text.*;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.openpdf.text.pdf.draw.LineSeparator;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;

public class pdfBuild {

    // Example: Iterating through Labels inside a simple VBox
    private static final Color BRAND_BLUE = new Color(0x24, 0x3B, 0x64);
    private static final Color MUTED_GRAY = new Color(0x89, 0x93, 0xA4);
    private static final Color BORDER_GRAY = new Color(0xE8, 0xED, 0xF4);

    public static void exportPayslip(
    File targetFile,
    String empName,
    String empId,
    String department,
    String position,
    String period,
    String[] earnNames, double[] earnAmts,
    String[] dedNames, double[] dedAmts,
    double netPay) throws Exception {

    Document document = new Document(PageSize.A4, 50, 50, 50, 50);
    PdfWriter.getInstance(document, new FileOutputStream(targetFile));
    document.open();

    BaseFont baseFont = loadUnicodeFont();
    Font titleFont = new Font(baseFont, 20, Font.BOLD, BRAND_BLUE);
    Font subtitleFont = new Font(baseFont, 11, Font.NORMAL, MUTED_GRAY);
    Font sectionFont = new Font(baseFont, 13, Font.BOLD, BRAND_BLUE);
    Font regularFont = new Font(baseFont, 11, Font.NORMAL, BRAND_BLUE);
    Font boldFont = new Font(baseFont, 13, Font.BOLD, BRAND_BLUE);

    // Header
    Paragraph title = new Paragraph("PayNexa Payslip", titleFont);
    title.setSpacingAfter(4);
    document.add(title);

    Paragraph periodPara = new Paragraph("Pay Period: " + period, subtitleFont);
    periodPara.setSpacingAfter(10);
    document.add(periodPara);

    addDivider(document);

    // Employee Info Section
    PdfPTable infoTable = createTwoColumnTable();
    infoTable.setSpacingBefore(6);
    addRow(infoTable, "Employee Name: " + empName, "Employee ID: " + empId, regularFont);
    addRow(infoTable, "Department: " + department, "Position: " + position, regularFont);
    document.add(infoTable);

    addDivider(document);

    // Earnings Section
    addSectionHeader(document, "Earnings", sectionFont);
    PdfPTable earnTable = createTwoColumnTable();
    for (int i = 0; i < earnNames.length; i++) {
        addRow(earnTable, earnNames[i], formatPeso(earnAmts[i]), regularFont);
    }
    document.add(earnTable);

    addDivider(document);

    // Deductions Section
    addSectionHeader(document, "Deductions", sectionFont);
    PdfPTable dedTable = createTwoColumnTable();
    for (int i = 0; i < dedNames.length; i++) {
        addRow(dedTable, dedNames[i], formatPeso(dedAmts[i]), regularFont);
    }
    document.add(dedTable);

    addDivider(document);

    // Net Pay Row
    PdfPTable netTable = createTwoColumnTable();
    netTable.setSpacingBefore(6);
    addRow(netTable, "NET PAY", formatPeso(netPay), boldFont);
    document.add(netTable);

    document.close();
    }

    private static BaseFont loadUnicodeFont() {
        try {
            // Standard Windows font supporting ₱; fallback to Linux/Mac paths if needed
            String[] fontPaths = {
                "C:/Windows/Fonts/arial.ttf",
                "/System/Library/Fonts/Supplemental/Arial.ttf",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
            };
            for (String path : fontPaths) {
                if (new File(path).exists()) {
                    return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                }
            }
        } catch (Exception ignored) {}
        try {
            return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static PdfPTable createTwoColumnTable() {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingAfter(10);
        return table;
    }

    private static void addRow(PdfPTable table, String label, String amount, Font font) {
        PdfPCell left = new PdfPCell(new Phrase(label, font));
        left.setBorder(Rectangle.NO_BORDER);
        left.setPaddingTop(5);
        left.setPaddingBottom(5);

        PdfPCell right = new PdfPCell(new Phrase(amount, font));
        right.setBorder(Rectangle.NO_BORDER);
        right.setHorizontalAlignment(Element.ALIGN_RIGHT);
        right.setPaddingTop(5);
        right.setPaddingBottom(5);

        table.addCell(left);
        table.addCell(right);
    }

    private static void addSectionHeader(Document doc, String text, Font font) throws DocumentException {
        Paragraph p = new Paragraph(text, font);
        p.setSpacingBefore(8);
        p.setSpacingAfter(6);
        doc.add(p);
    }

    private static void addDivider(Document doc) throws DocumentException {
        LineSeparator line = new LineSeparator(1f, 100f, BORDER_GRAY, Element.ALIGN_CENTER, -2);
        doc.add(new Chunk(line));
    }

    private static String formatPeso(double value) {
        return String.format("₱%,.2f", value);
    }
}
