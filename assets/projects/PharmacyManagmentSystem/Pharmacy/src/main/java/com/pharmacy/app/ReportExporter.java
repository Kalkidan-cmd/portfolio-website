package com.pharmacy.app;

import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class ReportExporter {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int PDF_LINES_PER_PAGE = 38;

    private ReportExporter() {
    }

    public static boolean exportPdf(
            Window owner,
            String fileName,
            String title,
            List<String> headers,
            List<String[]> rows) throws IOException {
        Path target = chooseFile(owner, fileName, "PDF Files", "*.pdf");
        if (target == null) {
            return false;
        }

        Files.write(target, buildPdf(title, headers, rows));
        return true;
    }

    public static boolean exportExcel(
            Window owner,
            String fileName,
            String title,
            List<String> headers,
            List<String[]> rows) throws IOException {
        Path target = chooseFile(owner, fileName, "Excel Files", "*.xls");
        if (target == null) {
            return false;
        }

        Files.writeString(target, buildSpreadsheetXml(title, headers, rows), StandardCharsets.UTF_8);
        return true;
    }

    private static Path chooseFile(Window owner, String fileName, String description, String pattern) {
        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName(fileName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(description, pattern));
        java.io.File file = chooser.showSaveDialog(owner);
        return file == null ? null : file.toPath();
    }

    private static byte[] buildPdf(String title, List<String> headers, List<String[]> rows) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(title);
        lines.add("Generated: " + DATE_FORMAT.format(LocalDateTime.now()));
        lines.add("");
        lines.add(String.join(" | ", headers));
        lines.add("-".repeat(Math.max(12, String.join(" | ", headers).length())));
        for (String[] row : rows) {
            lines.add(String.join(" | ", row));
        }

        List<String> wrappedLines = wrapLines(lines, 95);
        List<List<String>> pages = paginate(wrappedLines, PDF_LINES_PER_PAGE);

        int pageCount = pages.size();
        int fontObjectNumber = 3 + (pageCount * 2);

        List<byte[]> objects = new ArrayList<>();
        objects.add(toBytes("<< /Type /Catalog /Pages 2 0 R >>"));

        StringBuilder kids = new StringBuilder();
        for (int index = 0; index < pageCount; index++) {
            int pageObjectNumber = 3 + (index * 2);
            kids.append(pageObjectNumber).append(" 0 R ");
        }
        objects.add(toBytes("<< /Type /Pages /Kids [" + kids + "] /Count " + pageCount + " >>"));

        for (int index = 0; index < pageCount; index++) {
            int contentObjectNumber = 4 + (index * 2);
            objects.add(toBytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 "
                    + fontObjectNumber + " 0 R >> >> /Contents " + contentObjectNumber + " 0 R >>"));

            byte[] contentStream = toBytes(buildPdfContentStream(pages.get(index)));
            objects.add(toBytes("<< /Length " + contentStream.length + " >>\nstream\n"
                    + new String(contentStream, StandardCharsets.ISO_8859_1) + "\nendstream"));
        }

        objects.add(toBytes("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"));
        return assemblePdf(objects);
    }

    private static String buildPdfContentStream(List<String> lines) {
        StringBuilder builder = new StringBuilder();
        builder.append("BT\n");
        builder.append("/F1 12 Tf\n");
        builder.append("14 TL\n");
        builder.append("50 770 Td\n");
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                builder.append("T*\n");
            }
            builder.append("(").append(escapePdf(lines.get(i))).append(") Tj\n");
        }
        builder.append("ET");
        return builder.toString();
    }

    private static byte[] assemblePdf(List<byte[]> objects) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        output.write(toBytes("%PDF-1.4\n"));

        List<Integer> offsets = new ArrayList<>();
        offsets.add(0);
        for (int index = 0; index < objects.size(); index++) {
            offsets.add(output.size());
            output.write(toBytes((index + 1) + " 0 obj\n"));
            output.write(objects.get(index));
            output.write(toBytes("\nendobj\n"));
        }

        int xrefOffset = output.size();
        output.write(toBytes("xref\n"));
        output.write(toBytes("0 " + (objects.size() + 1) + "\n"));
        output.write(toBytes("0000000000 65535 f \n"));
        for (int index = 1; index < offsets.size(); index++) {
            output.write(toBytes(String.format("%010d 00000 n %n", offsets.get(index))));
        }
        output.write(toBytes("trailer\n"));
        output.write(toBytes("<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\n"));
        output.write(toBytes("startxref\n"));
        output.write(toBytes(xrefOffset + "\n"));
        output.write(toBytes("%%EOF"));
        return output.toByteArray();
    }

    private static String buildSpreadsheetXml(String title, List<String> headers, List<String[]> rows) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\"?>\n");
        xml.append("<?mso-application progid=\"Excel.Sheet\"?>\n");
        xml.append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\"\n");
        xml.append(" xmlns:o=\"urn:schemas-microsoft-com:office:office\"\n");
        xml.append(" xmlns:x=\"urn:schemas-microsoft-com:office:excel\"\n");
        xml.append(" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n");
        xml.append("<Worksheet ss:Name=\"Report\">\n");
        xml.append("<Table>\n");
        appendExcelRow(xml, List.of(title));
        appendExcelRow(xml, List.of("Generated", DATE_FORMAT.format(LocalDateTime.now())));
        appendExcelRow(xml, headers);
        for (String[] row : rows) {
            appendExcelRow(xml, List.of(row));
        }
        xml.append("</Table>\n");
        xml.append("</Worksheet>\n");
        xml.append("</Workbook>\n");
        return xml.toString();
    }

    private static void appendExcelRow(StringBuilder xml, List<String> values) {
        xml.append("<Row>\n");
        for (String value : values) {
            xml.append("<Cell><Data ss:Type=\"String\">")
                    .append(escapeXml(value))
                    .append("</Data></Cell>\n");
        }
        xml.append("</Row>\n");
    }

    private static List<String> wrapLines(List<String> sourceLines, int width) {
        List<String> wrapped = new ArrayList<>();
        for (String line : sourceLines) {
            if (line.length() <= width) {
                wrapped.add(line);
                continue;
            }

            int start = 0;
            while (start < line.length()) {
                int end = Math.min(start + width, line.length());
                wrapped.add(line.substring(start, end));
                start = end;
            }
        }
        return wrapped;
    }

    private static List<List<String>> paginate(List<String> lines, int linesPerPage) {
        List<List<String>> pages = new ArrayList<>();
        for (int index = 0; index < lines.size(); index += linesPerPage) {
            pages.add(new ArrayList<>(lines.subList(index, Math.min(index + linesPerPage, lines.size()))));
        }
        if (pages.isEmpty()) {
            pages.add(List.of("No data available."));
        }
        return pages;
    }

    private static String escapePdf(String value) {
        return value.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private static String escapeXml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static byte[] toBytes(String value) {
        return value.getBytes(StandardCharsets.ISO_8859_1);
    }
}
