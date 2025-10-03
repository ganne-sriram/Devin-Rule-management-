package com.drools.rulesmanager.service;

import com.drools.rulesmanager.exception.ExcelParsingException;
import com.drools.rulesmanager.model.DecisionTable;
import com.drools.rulesmanager.model.RuleColumn;
import com.drools.rulesmanager.model.RuleRow;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

@Service
public class ExcelService {
    private static final Logger logger = LoggerFactory.getLogger(ExcelService.class);

    public DecisionTable parseExcel(File excelFile) {
        try (FileInputStream fis = new FileInputStream(excelFile);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            
            String ruleSet = null;
            List<String> imports = new ArrayList<>();
            Map<String, String> variables = new HashMap<>();
            int headerRowIndex = -1;

            for (int i = 0; i <= 20 && i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Cell firstCell = row.getCell(0);
                if (firstCell == null) continue;

                String cellValue = getCellValueAsString(firstCell).trim();

                if (cellValue.startsWith("RuleSet")) {
                    ruleSet = getCellValueAsString(row.getCell(1));
                } else if (cellValue.equals("Import")) {
                    for (int j = 1; j < row.getLastCellNum(); j++) {
                        Cell cell = row.getCell(j);
                        if (cell != null) {
                            String importValue = getCellValueAsString(cell).trim();
                            if (!importValue.isEmpty()) {
                                imports.add(importValue);
                            }
                        }
                    }
                } else if (cellValue.equals("Variables")) {
                    for (int j = 1; j < row.getLastCellNum(); j += 2) {
                        Cell nameCell = row.getCell(j);
                        Cell valueCell = row.getCell(j + 1);
                        if (nameCell != null && valueCell != null) {
                            variables.put(getCellValueAsString(nameCell), getCellValueAsString(valueCell));
                        }
                    }
                } else if (cellValue.equals("RuleTable") || cellValue.equals("CONDITION") || cellValue.equals("ACTION")) {
                    headerRowIndex = i;
                    break;
                }
            }

            if (headerRowIndex == -1) {
                throw new ExcelParsingException("Could not find header row with CONDITION/ACTION");
            }

            List<RuleColumn> columns = parseColumns(sheet, headerRowIndex);
            List<RuleRow> rows = parseRows(sheet, headerRowIndex + 1, columns);

            return DecisionTable.builder()
                .ruleSet(ruleSet)
                .imports(imports)
                .variables(variables)
                .columns(columns)
                .rows(rows)
                .sheetName(sheet.getSheetName())
                .build();

        } catch (IOException e) {
            throw new ExcelParsingException("Failed to parse Excel file", e);
        }
    }

    private List<RuleColumn> parseColumns(Sheet sheet, int headerRowIndex) {
        List<RuleColumn> columns = new ArrayList<>();
        Row kindRow = sheet.getRow(headerRowIndex);
        Row nameRow = sheet.getRow(headerRowIndex + 1);
        Row templateRow = sheet.getRow(headerRowIndex + 2);

        if (kindRow == null || nameRow == null) {
            throw new ExcelParsingException("Missing column header rows");
        }

        int colIndex = 0;
        for (int i = 0; i < kindRow.getLastCellNum(); i++) {
            Cell kindCell = kindRow.getCell(i);
            if (kindCell == null) continue;

            String kind = getCellValueAsString(kindCell).trim().toUpperCase();
            if (!kind.equals("CONDITION") && !kind.equals("ACTION")) {
                continue;
            }

            Cell nameCell = nameRow.getCell(i);
            String columnName = nameCell != null ? getCellValueAsString(nameCell) : "Column" + i;

            Cell templateCell = templateRow != null ? templateRow.getCell(i) : null;
            String template = templateCell != null ? getCellValueAsString(templateCell) : "";

            RuleColumn column = RuleColumn.builder()
                .id(UUID.randomUUID().toString())
                .identifier("col_" + i)
                .displayName(columnName)
                .kind(kind.equals("CONDITION") ? RuleColumn.ColumnKind.CONDITION : RuleColumn.ColumnKind.ACTION)
                .dataType(RuleColumn.DataType.STRING)
                .drlTemplate(template)
                .index(colIndex++)
                .build();

            columns.add(column);
        }

        return columns;
    }

    private List<RuleRow> parseRows(Sheet sheet, int startRow, List<RuleColumn> columns) {
        List<RuleRow> rows = new ArrayList<>();

        for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Cell firstCell = row.getCell(0);
            if (firstCell == null || getCellValueAsString(firstCell).trim().isEmpty()) {
                continue;
            }

            String ruleName = getCellValueAsString(firstCell);
            Map<String, Object> cellValues = new HashMap<>();

            for (RuleColumn column : columns) {
                int colIdx = findColumnIndex(sheet, column.getDisplayName());
                if (colIdx >= 0) {
                    Cell cell = row.getCell(colIdx);
                    Object value = cell != null ? getCellValue(cell) : null;
                    cellValues.put(column.getId(), value);
                }
            }

            RuleRow ruleRow = RuleRow.builder()
                .id(UUID.randomUUID().toString())
                .ruleName(ruleName)
                .cellValues(cellValues)
                .enabled(true)
                .rowNumber(i)
                .build();

            rows.add(ruleRow);
        }

        return rows;
    }

    private int findColumnIndex(Sheet sheet, String columnName) {
        Row headerRow = null;
        for (int i = 0; i <= 20 && i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                Cell cell = row.getCell(0);
                if (cell != null && getCellValueAsString(cell).trim().toUpperCase().contains("CONDITION")) {
                    headerRow = sheet.getRow(i + 1);
                    break;
                }
            }
        }

        if (headerRow == null) return -1;

        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            if (cell != null && getCellValueAsString(cell).equals(columnName)) {
                return i;
            }
        }
        return -1;
    }

    public File exportToExcel(DecisionTable table, File templateFile) {
        try (FileInputStream fis = new FileInputStream(templateFile);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            int dataStartRow = findDataStartRow(sheet);
            if (dataStartRow == -1) {
                throw new ExcelParsingException("Could not find data start row");
            }

            for (int i = sheet.getLastRowNum(); i >= dataStartRow; i--) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    sheet.removeRow(row);
                }
            }

            for (int i = 0; i < table.getRows().size(); i++) {
                RuleRow ruleRow = table.getRows().get(i);
                Row row = sheet.createRow(dataStartRow + i);

                Cell nameCell = row.createCell(0);
                nameCell.setCellValue(ruleRow.getRuleName());

                for (RuleColumn column : table.getColumns()) {
                    int colIdx = findColumnIndex(sheet, column.getDisplayName());
                    if (colIdx >= 0) {
                        Object value = ruleRow.getCellValues().get(column.getId());
                        if (value != null) {
                            Cell cell = row.createCell(colIdx);
                            setCellValue(cell, value);
                        }
                    }
                }
            }

            File outputFile = File.createTempFile("decision-table-", ".xlsx");
            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                workbook.write(fos);
            }

            return outputFile;

        } catch (IOException e) {
            throw new ExcelParsingException("Failed to export to Excel", e);
        }
    }

    private int findDataStartRow(Sheet sheet) {
        for (int i = 0; i <= 20 && i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            Cell cell = row.getCell(0);
            if (cell != null) {
                String value = getCellValueAsString(cell).trim().toUpperCase();
                if (value.equals("CONDITION") || value.equals("ACTION")) {
                    return i + 3;
                }
            }
        }
        return -1;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    private Object getCellValue(Cell cell) {
        if (cell == null) return null;
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                }
                return cell.getNumericCellValue();
            case BOOLEAN:
                return cell.getBooleanCellValue();
            default:
                return null;
        }
    }

    private void setCellValue(Cell cell, Object value) {
        if (value instanceof String) {
            cell.setCellValue((String) value);
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else if (value instanceof Date) {
            cell.setCellValue((Date) value);
        } else {
            cell.setCellValue(value.toString());
        }
    }
}
