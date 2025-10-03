package com.drools.rulesmanager.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleRow {
    private String id;
    private String ruleName;
    private Map<String, Object> cellValues;
    private Integer salience;
    private Boolean enabled;
    private Boolean noLoop;
    private int rowNumber;
}
