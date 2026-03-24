package com.expensemanager.service;

import com.expensemanager.model.Transaction;
import com.expensemanager.repository.TransactionRepository;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportService {

    private final TransactionRepository transactionRepository;

    public byte[] exportCsv() throws IOException {
        List<Transaction> transactions = transactionRepository.findAllByOrderByDateDesc();
        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {
            writer.writeNext(new String[]{"ID", "Date", "Description", "Category", "Type", "Amount", "Payment Method", "Tags", "Note"});
            for (Transaction t : transactions) {
                writer.writeNext(new String[]{
                        String.valueOf(t.getId()),
                        t.getDate().toString(),
                        t.getDescription(),
                        t.getCategory(),
                        t.getType(),
                        t.getAmount().toPlainString(),
                        t.getPaymentMethod() != null ? t.getPaymentMethod() : "",
                        t.getTags() != null ? t.getTags() : "",
                        t.getNote() != null ? t.getNote() : ""
                });
            }
        }
        return sw.toString().getBytes();
    }

    public byte[] exportExcel() throws IOException {
        List<Transaction> transactions = transactionRepository.findAllByOrderByDateDesc();
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Transactions");

            // Header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Headers
            Row header = sheet.createRow(0);
            String[] cols = {"ID", "Date", "Description", "Category", "Type", "Amount", "Payment Method", "Tags", "Note"};
            for (int i = 0; i < cols.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            int rowNum = 1;
            CellStyle incomeStyle = workbook.createCellStyle();
            Font incomeFont = workbook.createFont();
            incomeFont.setColor(IndexedColors.GREEN.getIndex());
            incomeStyle.setFont(incomeFont);

            CellStyle expenseStyle = workbook.createCellStyle();
            Font expenseFont = workbook.createFont();
            expenseFont.setColor(IndexedColors.RED.getIndex());
            expenseStyle.setFont(expenseFont);

            for (Transaction t : transactions) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(t.getId());
                row.createCell(1).setCellValue(t.getDate().toString());
                row.createCell(2).setCellValue(t.getDescription());
                row.createCell(3).setCellValue(t.getCategory());
                row.createCell(4).setCellValue(t.getType());
                Cell amtCell = row.createCell(5);
                amtCell.setCellValue(t.getAmount().doubleValue());
                amtCell.setCellStyle("income".equals(t.getType()) ? incomeStyle : expenseStyle);
                row.createCell(6).setCellValue(t.getPaymentMethod() != null ? t.getPaymentMethod() : "");
                row.createCell(7).setCellValue(t.getTags() != null ? t.getTags() : "");
                row.createCell(8).setCellValue(t.getNote() != null ? t.getNote() : "");
            }

            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            workbook.write(out);
            return out.toByteArray();
        }
    }
}
