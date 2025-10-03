package com.drools.rulesmanager.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiffSummary {
    private int rowsAdded;
    private int rowsModified;
    private int rowsDeleted;
    private int columnsAdded;
    private int columnsModified;
    private int columnsDeleted;
    @Builder.Default
    private List<ChangeDetail> changes = new ArrayList<>();
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangeDetail {
        private ChangeType type;
        private String description;
        private String location;
        
        public enum ChangeType {
            ROW_ADDED, ROW_MODIFIED, ROW_DELETED,
            COLUMN_ADDED, COLUMN_MODIFIED, COLUMN_DELETED
        }
    }
}
