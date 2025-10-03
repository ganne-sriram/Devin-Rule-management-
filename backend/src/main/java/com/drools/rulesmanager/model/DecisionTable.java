package com.drools.rulesmanager.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DecisionTable {
    private String ruleSet;
    private List<String> imports;
    private Map<String, String> variables;
    private List<RuleColumn> columns;
    private List<RuleRow> rows;
    private String sheetName;
}
