package com.drools.rulesmanager.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GitStatus {
    private String repositoryUrl;
    private String currentBranch;
    private String lastFetchTime;
    private String lastCommitHash;
    private boolean hasUncommittedChanges;
}
