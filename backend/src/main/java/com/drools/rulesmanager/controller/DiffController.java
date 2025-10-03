package com.drools.rulesmanager.controller;

import com.drools.rulesmanager.model.DiffSummary;
import com.drools.rulesmanager.service.RulesManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/diff")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:5173"})
public class DiffController {

    @Autowired
    private RulesManagerService rulesManagerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('VIEWER', 'EDITOR', 'APPROVER')")
    public ResponseEntity<DiffSummary> getDiff() {
        return ResponseEntity.ok(rulesManagerService.getDiff());
    }
}
