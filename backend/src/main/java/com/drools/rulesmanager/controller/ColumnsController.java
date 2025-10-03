package com.drools.rulesmanager.controller;

import com.drools.rulesmanager.model.RuleColumn;
import com.drools.rulesmanager.service.RulesManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/columns")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:5173"})
public class ColumnsController {

    @Autowired
    private RulesManagerService rulesManagerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('VIEWER', 'EDITOR', 'APPROVER')")
    public ResponseEntity<List<RuleColumn>> getColumns() {
        return ResponseEntity.ok(rulesManagerService.getColumns());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('EDITOR', 'APPROVER')")
    public ResponseEntity<RuleColumn> addColumn(@RequestBody RuleColumn newColumn) {
        return ResponseEntity.ok(rulesManagerService.addColumn(newColumn));
    }

    @PutMapping("/{columnId}")
    @PreAuthorize("hasAnyRole('EDITOR', 'APPROVER')")
    public ResponseEntity<RuleColumn> updateColumn(
            @PathVariable String columnId,
            @RequestBody RuleColumn updatedColumn) {
        return ResponseEntity.ok(rulesManagerService.updateColumn(columnId, updatedColumn));
    }

    @DeleteMapping("/{columnId}")
    @PreAuthorize("hasAnyRole('EDITOR', 'APPROVER')")
    public ResponseEntity<Void> deleteColumn(@PathVariable String columnId) {
        rulesManagerService.deleteColumn(columnId);
        return ResponseEntity.noContent().build();
    }
}
