package com.drools.rulesmanager.service;

import com.drools.rulesmanager.model.*;
import com.drools.rulesmanager.repository.DecisionTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RulesManagerService {

    @Autowired
    private GitService gitService;

    @Autowired
    private ExcelService excelService;

    @Autowired
    private ValidationService validationService;

    @Autowired
    private DiffService diffService;

    @Autowired
    private DecisionTableRepository repository;

    private File currentExcelFile;

    public DecisionTable fetchAndLoadRules() {
        File excelFile = gitService.fetchRepository();
        DecisionTable table = excelService.parseExcel(excelFile);
        
        repository.saveOriginal(table);
        repository.save(table);
        currentExcelFile = excelFile;
        
        return table;
    }

    public DecisionTable getCurrentTable() {
        return repository.getCurrent()
            .orElseThrow(() -> new RuntimeException("No decision table loaded. Please fetch first."));
    }

    public List<RuleRow> getRules(Integer page, Integer size, String filter) {
        DecisionTable table = getCurrentTable();
        List<RuleRow> rows = table.getRows();

        if (filter != null && !filter.isEmpty()) {
            rows = rows.stream()
                .filter(row -> row.getRuleName().toLowerCase().contains(filter.toLowerCase()))
                .collect(Collectors.toList());
        }

        if (page != null && size != null) {
            int start = page * size;
            int end = Math.min(start + size, rows.size());
            if (start < rows.size()) {
                rows = rows.subList(start, end);
            } else {
                rows = List.of();
            }
        }

        return rows;
    }

    public RuleRow addRule(RuleRow newRow) {
        DecisionTable table = getCurrentTable();
        newRow.setId(UUID.randomUUID().toString());
        newRow.setRowNumber(table.getRows().size() + 1);
        table.getRows().add(newRow);
        repository.save(table);
        return newRow;
    }

    public RuleRow updateRule(String ruleId, RuleRow updatedRow) {
        DecisionTable table = getCurrentTable();
        List<RuleRow> rows = table.getRows();
        
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).getId().equals(ruleId)) {
                updatedRow.setId(ruleId);
                rows.set(i, updatedRow);
                repository.save(table);
                return updatedRow;
            }
        }
        
        throw new RuntimeException("Rule not found: " + ruleId);
    }

    public void deleteRule(String ruleId) {
        DecisionTable table = getCurrentTable();
        table.getRows().removeIf(row -> row.getId().equals(ruleId));
        repository.save(table);
    }

    public List<RuleColumn> getColumns() {
        DecisionTable table = getCurrentTable();
        return table.getColumns();
    }

    public RuleColumn addColumn(RuleColumn newColumn) {
        DecisionTable table = getCurrentTable();
        newColumn.setId(UUID.randomUUID().toString());
        newColumn.setIndex(table.getColumns().size());
        table.getColumns().add(newColumn);
        repository.save(table);
        return newColumn;
    }

    public RuleColumn updateColumn(String columnId, RuleColumn updatedColumn) {
        DecisionTable table = getCurrentTable();
        List<RuleColumn> columns = table.getColumns();
        
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).getId().equals(columnId)) {
                updatedColumn.setId(columnId);
                columns.set(i, updatedColumn);
                repository.save(table);
                return updatedColumn;
            }
        }
        
        throw new RuntimeException("Column not found: " + columnId);
    }

    public void deleteColumn(String columnId) {
        DecisionTable table = getCurrentTable();
        table.getColumns().removeIf(col -> col.getId().equals(columnId));
        
        for (RuleRow row : table.getRows()) {
            row.getCellValues().remove(columnId);
        }
        
        repository.save(table);
    }

    public ValidationResult validateCurrentTable() {
        DecisionTable table = getCurrentTable();
        return validationService.validate(table);
    }

    public DiffSummary getDiff() {
        DecisionTable original = repository.getOriginal()
            .orElseThrow(() -> new RuntimeException("No original table available"));
        DecisionTable current = getCurrentTable();
        return diffService.generateDiff(original, current);
    }

    public File exportToExcel() {
        DecisionTable table = getCurrentTable();
        ValidationResult validation = validationService.validate(table);
        
        if (!validation.isValid()) {
            throw new RuntimeException("Cannot export: validation failed");
        }
        
        return excelService.exportToExcel(table, currentExcelFile);
    }

    public PullRequestResponse createPullRequest(PullRequestRequest request) {
        File exportedFile = exportToExcel();
        
        ValidationResult validation = validationService.validate(getCurrentTable());
        DiffSummary diff = getDiff();
        
        StringBuilder description = new StringBuilder();
        description.append(request.getDescription() != null ? request.getDescription() : "");
        description.append("\n\n## Changes Summary\n");
        description.append("- Rows added: ").append(diff.getRowsAdded()).append("\n");
        description.append("- Rows modified: ").append(diff.getRowsModified()).append("\n");
        description.append("- Rows deleted: ").append(diff.getRowsDeleted()).append("\n");
        description.append("- Columns added: ").append(diff.getColumnsAdded()).append("\n");
        description.append("- Columns modified: ").append(diff.getColumnsModified()).append("\n");
        description.append("- Columns deleted: ").append(diff.getColumnsDeleted()).append("\n");
        description.append("\n## Validation Status\n");
        description.append("Valid: ").append(validation.isValid()).append("\n");
        
        PullRequestRequest enrichedRequest = PullRequestRequest.builder()
            .title(request.getTitle())
            .description(description.toString())
            .branchName(request.getBranchName())
            .commitMessage(request.getCommitMessage())
            .build();
        
        return gitService.createPullRequest(enrichedRequest, exportedFile);
    }

    public GitStatus getGitStatus() {
        return gitService.getStatus();
    }
}
