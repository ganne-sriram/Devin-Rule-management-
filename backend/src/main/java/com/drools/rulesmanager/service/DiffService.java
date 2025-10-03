package com.drools.rulesmanager.service;

import com.drools.rulesmanager.model.DecisionTable;
import com.drools.rulesmanager.model.DiffSummary;
import com.drools.rulesmanager.model.RuleColumn;
import com.drools.rulesmanager.model.RuleRow;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DiffService {

    public DiffSummary generateDiff(DecisionTable original, DecisionTable current) {
        DiffSummary.DiffSummaryBuilder builder = DiffSummary.builder();
        List<DiffSummary.ChangeDetail> changes = new ArrayList<>();

        Map<String, RuleColumn> originalColumnsMap = original.getColumns().stream()
            .collect(Collectors.toMap(RuleColumn::getId, col -> col));
        Map<String, RuleColumn> currentColumnsMap = current.getColumns().stream()
            .collect(Collectors.toMap(RuleColumn::getId, col -> col));

        int columnsAdded = 0;
        int columnsModified = 0;
        int columnsDeleted = 0;

        for (RuleColumn currentCol : current.getColumns()) {
            if (!originalColumnsMap.containsKey(currentCol.getId())) {
                columnsAdded++;
                changes.add(DiffSummary.ChangeDetail.builder()
                    .type(DiffSummary.ChangeDetail.ChangeType.COLUMN_ADDED)
                    .description("Added column: " + currentCol.getDisplayName())
                    .location("Column " + currentCol.getIndex())
                    .build());
            } else {
                RuleColumn originalCol = originalColumnsMap.get(currentCol.getId());
                if (!areColumnsEqual(originalCol, currentCol)) {
                    columnsModified++;
                    changes.add(DiffSummary.ChangeDetail.builder()
                        .type(DiffSummary.ChangeDetail.ChangeType.COLUMN_MODIFIED)
                        .description("Modified column: " + currentCol.getDisplayName())
                        .location("Column " + currentCol.getIndex())
                        .build());
                }
            }
        }

        for (RuleColumn originalCol : original.getColumns()) {
            if (!currentColumnsMap.containsKey(originalCol.getId())) {
                columnsDeleted++;
                changes.add(DiffSummary.ChangeDetail.builder()
                    .type(DiffSummary.ChangeDetail.ChangeType.COLUMN_DELETED)
                    .description("Deleted column: " + originalCol.getDisplayName())
                    .location("Column " + originalCol.getIndex())
                    .build());
            }
        }

        Map<String, RuleRow> originalRowsMap = original.getRows().stream()
            .collect(Collectors.toMap(RuleRow::getId, row -> row));
        Map<String, RuleRow> currentRowsMap = current.getRows().stream()
            .collect(Collectors.toMap(RuleRow::getId, row -> row));

        int rowsAdded = 0;
        int rowsModified = 0;
        int rowsDeleted = 0;

        for (RuleRow currentRow : current.getRows()) {
            if (!originalRowsMap.containsKey(currentRow.getId())) {
                rowsAdded++;
                changes.add(DiffSummary.ChangeDetail.builder()
                    .type(DiffSummary.ChangeDetail.ChangeType.ROW_ADDED)
                    .description("Added rule: " + currentRow.getRuleName())
                    .location("Row " + currentRow.getRowNumber())
                    .build());
            } else {
                RuleRow originalRow = originalRowsMap.get(currentRow.getId());
                if (!areRowsEqual(originalRow, currentRow)) {
                    rowsModified++;
                    changes.add(DiffSummary.ChangeDetail.builder()
                        .type(DiffSummary.ChangeDetail.ChangeType.ROW_MODIFIED)
                        .description("Modified rule: " + currentRow.getRuleName())
                        .location("Row " + currentRow.getRowNumber())
                        .build());
                }
            }
        }

        for (RuleRow originalRow : original.getRows()) {
            if (!currentRowsMap.containsKey(originalRow.getId())) {
                rowsDeleted++;
                changes.add(DiffSummary.ChangeDetail.builder()
                    .type(DiffSummary.ChangeDetail.ChangeType.ROW_DELETED)
                    .description("Deleted rule: " + originalRow.getRuleName())
                    .location("Row " + originalRow.getRowNumber())
                    .build());
            }
        }

        return builder
            .rowsAdded(rowsAdded)
            .rowsModified(rowsModified)
            .rowsDeleted(rowsDeleted)
            .columnsAdded(columnsAdded)
            .columnsModified(columnsModified)
            .columnsDeleted(columnsDeleted)
            .changes(changes)
            .build();
    }

    private boolean areColumnsEqual(RuleColumn col1, RuleColumn col2) {
        return Objects.equals(col1.getDisplayName(), col2.getDisplayName()) &&
               Objects.equals(col1.getKind(), col2.getKind()) &&
               Objects.equals(col1.getDataType(), col2.getDataType()) &&
               Objects.equals(col1.getDrlTemplate(), col2.getDrlTemplate());
    }

    private boolean areRowsEqual(RuleRow row1, RuleRow row2) {
        return Objects.equals(row1.getRuleName(), row2.getRuleName()) &&
               Objects.equals(row1.getCellValues(), row2.getCellValues()) &&
               Objects.equals(row1.getEnabled(), row2.getEnabled());
    }
}
