package com.drools.rulesmanager.service;

import com.drools.rulesmanager.model.DecisionTable;
import com.drools.rulesmanager.model.RuleColumn;
import com.drools.rulesmanager.model.RuleRow;
import com.drools.rulesmanager.model.ValidationResult;
import org.drools.decisiontable.SpreadsheetCompiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ValidationService {
    private static final Logger logger = LoggerFactory.getLogger(ValidationService.class);

    public ValidationResult validate(DecisionTable table) {
        List<ValidationResult.ValidationError> errors = new ArrayList<>();
        List<ValidationResult.ValidationWarning> warnings = new ArrayList<>();

        if (table.getRuleSet() == null || table.getRuleSet().isEmpty()) {
            errors.add(ValidationResult.ValidationError.builder()
                .message("RuleSet is required")
                .location("Metadata")
                .type(ValidationResult.ValidationError.ErrorType.MISSING_HEADER)
                .build());
        }

        if (table.getColumns() == null || table.getColumns().isEmpty()) {
            errors.add(ValidationResult.ValidationError.builder()
                .message("At least one column is required")
                .location("Columns")
                .type(ValidationResult.ValidationError.ErrorType.INVALID_STRUCTURE)
                .build());
        } else {
            boolean hasCondition = false;
            boolean hasAction = false;

            for (RuleColumn column : table.getColumns()) {
                if (column.getDrlTemplate() == null || column.getDrlTemplate().trim().isEmpty()) {
                    errors.add(ValidationResult.ValidationError.builder()
                        .message("Column '" + column.getDisplayName() + "' is missing DRL template")
                        .location("Column: " + column.getDisplayName())
                        .type(ValidationResult.ValidationError.ErrorType.MISSING_TEMPLATE)
                        .build());
                }

                if (column.getKind() == RuleColumn.ColumnKind.CONDITION) {
                    hasCondition = true;
                } else if (column.getKind() == RuleColumn.ColumnKind.ACTION) {
                    hasAction = true;
                }
            }

            if (!hasCondition) {
                warnings.add(ValidationResult.ValidationWarning.builder()
                    .message("No CONDITION columns found")
                    .location("Columns")
                    .build());
            }

            if (!hasAction) {
                warnings.add(ValidationResult.ValidationWarning.builder()
                    .message("No ACTION columns found")
                    .location("Columns")
                    .build());
            }
        }

        if (table.getRows() == null || table.getRows().isEmpty()) {
            warnings.add(ValidationResult.ValidationWarning.builder()
                .message("No rules defined")
                .location("Rows")
                .build());
        } else {
            for (RuleRow row : table.getRows()) {
                if (row.getRuleName() == null || row.getRuleName().trim().isEmpty()) {
                    errors.add(ValidationResult.ValidationError.builder()
                        .message("Rule at row " + row.getRowNumber() + " is missing a name")
                        .location("Row: " + row.getRowNumber())
                        .type(ValidationResult.ValidationError.ErrorType.INVALID_STRUCTURE)
                        .build());
                }
            }
        }

        return ValidationResult.builder()
            .valid(errors.isEmpty())
            .errors(errors)
            .warnings(warnings)
            .build();
    }

    public boolean verifyDroolsCompatibility(File excelFile) {
        try (FileInputStream fis = new FileInputStream(excelFile)) {
            SpreadsheetCompiler compiler = new SpreadsheetCompiler();
            String drl = compiler.compile(fis, "xls");
            
            return drl != null && !drl.isEmpty();
        } catch (Exception e) {
            logger.error("Drools verification failed", e);
            return false;
        }
    }
}
