package com.drools.rulesmanager.controller;

import com.drools.rulesmanager.service.RulesManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.File;

@RestController
@RequestMapping("/api/export")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:5173"})
public class ExportController {

    @Autowired
    private RulesManagerService rulesManagerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('EDITOR', 'APPROVER')")
    public ResponseEntity<Resource> exportExcel() {
        File exportedFile = rulesManagerService.exportToExcel();
        Resource resource = new FileSystemResource(exportedFile);

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=decision-table.xlsx")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(resource);
    }
}
