package com.drools.rulesmanager.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleColumn {
    private String id;
    private String identifier;
    private String displayName;
    private ColumnKind kind;
    private DataType dataType;
    private String operator;
    private String drlTemplate;
    private int index;
    
    public enum ColumnKind {
        CONDITION, ACTION
    }
    
    public enum DataType {
        STRING, NUMBER, BOOLEAN, DATE
    }
}
