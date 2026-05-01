package com.kemper.insurance.automation.utils;

import org.apache.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ExcelUtils - Apache POI-based utility for reading test data from Excel (.xlsx) files.
 *
 * <p>Test data Excel files are stored in:
 * {@code src/test/resources/testdata/}
 *
 * <p>Supported operations:
 * <ul>
 *   <li>Read all rows from a named sheet</li>
 *   <li>Read rows as Map (column header -> cell value)</li>
 *   <li>Provide TestNG DataProvider-compatible Object[][] data</li>
 *   <li>Look up specific values by row/column</li>
 * </ul>
 */
public class ExcelUtils {

    private static final Logger logger = Logger.getLogger(ExcelUtils.class);
    private static final String TEST_DATA_BASE_PATH = "src/test/resources/testdata/";

    private ExcelUtils() {}

    // ---------------------------------------------------------------
    // Public API
    // ---------------------------------------------------------------

    /**
     * Reads all data rows from the specified Excel sheet.
     * The first row is treated as the header row.
     *
     * @param fileName  Excel file name (e.g., "policies_testdata.xlsx")
     * @param sheetName sheet tab name (e.g., "AutoPolicies")
     * @return list of maps, each map representing a row (header -> cell value)
     */
    public static List<Map<String, String>> readSheetData(String fileName, String sheetName) {
        List<Map<String, String>> data = new ArrayList<>();
        String filePath = TEST_DATA_BASE_PATH + fileName;

        logger.info("Reading Excel test data: " + filePath + " [sheet=" + sheetName + "]");

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet '" + sheetName + "' not found in " + fileName);
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                logger.warn("Sheet '" + sheetName + "' is empty - no header row found");
                return data;
            }

            List<String> headers = extractHeaders(headerRow);

            // Start from row 1 (skip header)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row)) continue;

                Map<String, String> rowData = new HashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowData.put(headers.get(j), getCellValueAsString(cell));
                }
                data.add(rowData);
            }

            logger.info("Read " + data.size() + " data rows from sheet: " + sheetName);

        } catch (IOException e) {
            logger.error("Error reading Excel file: " + filePath, e);
            throw new RuntimeException("Cannot read test data from: " + filePath, e);
        }
        return data;
    }

    /**
     * Reads Excel data from the classpath (inside the JAR/resources).
     */
    public static List<Map<String, String>> readSheetDataFromClasspath(String resourcePath, String sheetName) {
        List<Map<String, String>> data = new ArrayList<>();

        try (InputStream is = ExcelUtils.class.getClassLoader().getResourceAsStream(resourcePath);
             Workbook workbook = new XSSFWorkbook(is)) {

            if (is == null) {
                throw new IllegalArgumentException("Classpath resource not found: " + resourcePath);
            }

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet '" + sheetName + "' not found in " + resourcePath);
            }

            List<String> headers = extractHeaders(sheet.getRow(0));

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row)) continue;
                Map<String, String> rowData = new HashMap<>();
                for (int j = 0; j < headers.size(); j++) {
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowData.put(headers.get(j), getCellValueAsString(cell));
                }
                data.add(rowData);
            }

        } catch (IOException e) {
            logger.error("Error reading classpath Excel resource: " + resourcePath, e);
            throw new RuntimeException("Cannot read test data from classpath: " + resourcePath, e);
        }
        return data;
    }

    /**
     * Converts Excel sheet data into a TestNG DataProvider-compatible Object[][].
     * Each row becomes an Object[] where element 0 is the Map of that row's data.
     *
     * <p>Usage in test:
     * <pre>
     * {@literal @}DataProvider(name = "policyData")
     * public Object[][] providePolicyData() {
     *     return ExcelUtils.toDataProvider("policies_testdata.xlsx", "CreatePolicy");
     * }
     * </pre>
     */
    public static Object[][] toDataProvider(String fileName, String sheetName) {
        List<Map<String, String>> rows = readSheetData(fileName, sheetName);
        Object[][] result = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            result[i][0] = rows.get(i);
        }
        return result;
    }

    /**
     * Reads a specific cell value by row (0-based, including header) and column index.
     */
    public static String getCellValue(String fileName, String sheetName, int rowIndex, int colIndex) {
        try (FileInputStream fis = new FileInputStream(TEST_DATA_BASE_PATH + fileName);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            Row row = sheet.getRow(rowIndex);
            Cell cell = row.getCell(colIndex);
            return getCellValueAsString(cell);

        } catch (IOException e) {
            throw new RuntimeException("Cannot read cell [" + rowIndex + "," + colIndex + "] from " + fileName, e);
        }
    }

    // ---------------------------------------------------------------
    // Private helpers
    // ---------------------------------------------------------------

    private static List<String> extractHeaders(Row headerRow) {
        List<String> headers = new ArrayList<>();
        if (headerRow == null) return headers;
        for (Cell cell : headerRow) {
            String header = getCellValueAsString(cell).trim();
            if (!header.isEmpty()) {
                headers.add(header);
            }
        }
        return headers;
    }

    private static boolean isRowEmpty(Row row) {
        for (Cell cell : row) {
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toLocalDate().toString();
                }
                double numeric = cell.getNumericCellValue();
                // Return as integer string if it's a whole number
                if (numeric == Math.floor(numeric)) {
                    return String.valueOf((long) numeric);
                }
                return String.valueOf(numeric);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                FormulaEvaluator evaluator = cell.getSheet()
                    .getWorkbook()
                    .getCreationHelper()
                    .createFormulaEvaluator();
                CellValue evaluated = evaluator.evaluate(cell);
                return getCellValueAsString(evaluated);
            case BLANK:
            default:
                return "";
        }
    }

    private static String getCellValueAsString(CellValue cellValue) {
        if (cellValue == null) return "";
        switch (cellValue.getCellType()) {
            case STRING:  return cellValue.getStringValue().trim();
            case NUMERIC: return String.valueOf(cellValue.getNumberValue());
            case BOOLEAN: return String.valueOf(cellValue.getBooleanValue());
            default:      return "";
        }
    }
}
