package com.cts.mfrp.auction.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Apache POI utility for reading and writing Excel (.xlsx) test data.
 * Supports data-driven testing via TestNG @DataProvider.
 */
public class ExcelUtils {

    private static final Logger logger = LogManager.getLogger(ExcelUtils.class);

    /**
     * Reads all rows (excluding header) from a sheet as a 2D Object array
     * for use with TestNG @DataProvider.
     */
    public static Object[][] getTestData(String filePath, String sheetName) {
        List<Object[]> data = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new RuntimeException("Sheet not found: " + sheetName);
            }
            int rowCount  = sheet.getLastRowNum();
            int colCount  = sheet.getRow(0).getLastCellNum();

            for (int i = 1; i <= rowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                Object[] rowData = new Object[colCount];
                for (int j = 0; j < colCount; j++) {
                    rowData[j] = getCellValue(sheet.getRow(i).getCell(j));
                }
                data.add(rowData);
            }
            logger.info("Read {} rows from sheet '{}' in {}", data.size(), sheetName, filePath);
        } catch (IOException e) {
            logger.error("Error reading Excel file {}: {}", filePath, e.getMessage());
            throw new RuntimeException("Failed to read Excel: " + filePath, e);
        }
        return data.toArray(new Object[0][]);
    }

    /** Reads a single cell value as a String. */
    public static String getCellData(String filePath, String sheetName, int rowNum, int colNum) {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            Row   row   = sheet.getRow(rowNum);
            if (row == null) return "";
            return getCellValue(row.getCell(colNum)).toString();
        } catch (IOException e) {
            logger.error("Error reading cell [{},{}]: {}", rowNum, colNum, e.getMessage());
            return "";
        }
    }

    /** Writes a value into a specific cell and saves the workbook. */
    public static void setCellData(String filePath, String sheetName,
                                   int rowNum, int colNum, String value) {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            Row   row   = sheet.getRow(rowNum);
            if (row == null) row = sheet.createRow(rowNum);
            Cell  cell  = row.getCell(colNum);
            if (cell == null) cell = row.createCell(colNum);
            cell.setCellValue(value);

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
            logger.info("Written '{}' to [{},{}] in sheet '{}'", value, rowNum, colNum, sheetName);
        } catch (IOException e) {
            logger.error("Error writing to Excel: {}", e.getMessage());
        }
    }

    /** Returns the number of data rows (excludes header row). */
    public static int getRowCount(String filePath, String sheetName) {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheet(sheetName);
            return sheet == null ? 0 : sheet.getLastRowNum();
        } catch (IOException e) {
            logger.error("Error counting rows: {}", e.getMessage());
            return 0;
        }
    }

    /** Extracts a typed value from a POI Cell. */
    private static Object getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell)
                    ? cell.getDateCellValue().toString()
                    : String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue().trim();
                } catch (Exception e) {
                    yield String.valueOf(cell.getNumericCellValue());
                }
            }
            default -> "";
        };
    }
}
