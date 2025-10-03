package com.drools.rulesmanager.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PullRequestResponse {
    private String prNumber;
    private String prUrl;
    private String branchName;
    private String status;
}
