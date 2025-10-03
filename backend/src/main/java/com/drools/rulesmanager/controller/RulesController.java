package com.drools.rulesmanager.controller;

import com.drools.rulesmanager.model.DecisionTable;
import com.drools.rulesmanager.model.RuleRow;
import com.drools.rulesmanager.service.RulesManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rules")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:5173"})
public class RulesController {

    @Autowired
    private RulesManagerService rulesManagerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('VIEWER', 'EDITOR', 'APPROVER')")
    public ResponseEntity<List<RuleRow>> getRules(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String filter) {
        return ResponseEntity.ok(rulesManagerService.getRules(page, size, filter));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('EDITOR', 'APPROVER')")
    public ResponseEntity<RuleRow> addRule(@RequestBody RuleRow newRow) {
        return ResponseEntity.ok(rulesManagerService.addRule(newRow));
    }

    @PutMapping("/{ruleId}")
    @PreAuthorize("hasAnyRole('EDITOR', 'APPROVER')")
    public ResponseEntity<RuleRow> updateRule(
            @PathVariable String ruleId,
            @RequestBody RuleRow updatedRow) {
        return ResponseEntity.ok(rulesManagerService.updateRule(ruleId, updatedRow));
    }

    @DeleteMapping("/{ruleId}")
    @PreAuthorize("hasAnyRole('EDITOR', 'APPROVER')")
    public ResponseEntity<Void> deleteRule(@PathVariable String ruleId) {
        rulesManagerService.deleteRule(ruleId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/table")
    @PreAuthorize("hasAnyRole('VIEWER', 'EDITOR', 'APPROVER')")
    public ResponseEntity<DecisionTable> getTable() {
        return ResponseEntity.ok(rulesManagerService.getCurrentTable());
    }

    @PostMapping("/fetch")
    @PreAuthorize("hasAnyRole('VIEWER', 'EDITOR', 'APPROVER')")
    public ResponseEntity<DecisionTable> fetchRules() {
        return ResponseEntity.ok(rulesManagerService.fetchAndLoadRules());
    }
}
