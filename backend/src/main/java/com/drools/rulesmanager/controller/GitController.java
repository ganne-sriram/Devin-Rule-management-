package com.drools.rulesmanager.controller;

import com.drools.rulesmanager.model.GitStatus;
import com.drools.rulesmanager.model.PullRequestRequest;
import com.drools.rulesmanager.model.PullRequestResponse;
import com.drools.rulesmanager.service.RulesManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/git")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:5173"})
public class GitController {

    @Autowired
    private RulesManagerService rulesManagerService;

    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('VIEWER', 'EDITOR', 'APPROVER')")
    public ResponseEntity<GitStatus> getStatus() {
        return ResponseEntity.ok(rulesManagerService.getGitStatus());
    }

    @PostMapping("/pull-request")
    @PreAuthorize("hasRole('APPROVER')")
    public ResponseEntity<PullRequestResponse> createPullRequest(@RequestBody PullRequestRequest request) {
        return ResponseEntity.ok(rulesManagerService.createPullRequest(request));
    }
}
