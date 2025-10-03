package com.drools.rulesmanager.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;

public class DroolsVerifier {
    
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: DroolsVerifier <path-to-excel-file>");
            System.exit(1);
        }
        
        String filePath = args[0];
        System.out.println("Verifying Drools Decision Table: " + filePath);
        
        try {
            verifyDecisionTable(filePath);
            System.out.println("✓ Drools Decision Table verification PASSED");
            System.exit(0);
        } catch (Exception e) {
            System.err.println("✗ Drools Decision Table verification FAILED: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static void verifyDecisionTable(String filePath) throws Exception {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new Exception("File not found: " + filePath);
        }
        
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            if (workbook.getNumberOfSheets() == 0) {
                throw new Exception("Excel file has no sheets");
            }
            
            Sheet sheet = workbook.getSheetAt(0);
            
            boolean foundRuleSet = false;
            boolean foundCondition = false;
            boolean foundAction = false;
            int headerRow = -1;
            
            for (int i = 0; i <= Math.min(20, sheet.getLastRowNum()); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                Cell firstCell = row.getCell(0);
                if (firstCell != null) {
                    String cellValue = getCellValueAsString(firstCell);
                    
                    if (cellValue.startsWith("RuleSet")) {
                        foundRuleSet = true;
                    }
                    
                    if (cellValue.equals("CONDITION") || cellValue.equals("ACTION")) {
                        headerRow = i;
                        break;
                    }
                }
            }
            
            if (!foundRuleSet) {
                throw new Exception("Missing RuleSet metadata");
            }
            
            if (headerRow == -1) {
                throw new Exception("Missing CONDITION/ACTION header row");
            }
            
            Row conditionActionRow = sheet.getRow(headerRow);
            for (Cell cell : conditionActionRow) {
                String value = getCellValueAsString(cell);
                if ("CONDITION".equals(value)) {
                    foundCondition = true;
                }
                if ("ACTION".equals(value)) {
                    foundAction = true;
                }
            }
            
            if (!foundCondition) {
                throw new Exception("No CONDITION columns found");
            }
            
            if (!foundAction) {
                throw new Exception("No ACTION columns found");
            }
            
            int ruleCount = 0;
            for (int i = headerRow + 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null && row.getCell(0) != null) {
                    ruleCount++;
                }
            }
            
            System.out.println("  - Found RuleSet metadata: ✓");
            System.out.println("  - Found header row at line " + (headerRow + 1) + ": ✓");
            System.out.println("  - Found CONDITION columns: ✓");
            System.out.println("  - Found ACTION columns: ✓");
            System.out.println("  - Found " + ruleCount + " rule(s): ✓");
        }
    }
    
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
}
