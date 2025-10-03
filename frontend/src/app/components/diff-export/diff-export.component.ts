import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DiffService } from '../../services/diff.service';
import { ExportService } from '../../services/export.service';
import { GitService } from '../../services/git.service';
import { DiffSummary, PullRequestRequest, PullRequestResponse } from '../../models/rule.model';

@Component({
  selector: 'app-diff-export',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './diff-export.component.html',
  styleUrl: './diff-export.component.css'
})
export class DiffExportComponent implements OnInit {
  diff: DiffSummary | null = null;
  loading = false;
  exporting = false;
  submittingPr = false;
  prRequest: PullRequestRequest = {
    title: '',
    description: '',
    branchName: '',
    commitMessage: ''
  };

  constructor(
    private diffService: DiffService,
    private exportService: ExportService,
    private gitService: GitService
  ) {}

  ngOnInit(): void {
    this.loadDiff();
    this.initializePrRequest();
  }

  loadDiff(): void {
    this.loading = true;
    this.diffService.getDiff().subscribe({
      next: (diff) => {
        this.diff = diff;
        this.loading = false;
      },
      error: (err: any) => {
        console.error('Error loading diff:', err);
        this.loading = false;
      }
    });
  }

  initializePrRequest(): void {
    const timestamp = Date.now();
    this.prRequest.branchName = `devin/${timestamp}-rules-update`;
    this.prRequest.commitMessage = 'Update Drools decision table rules';
    this.prRequest.title = 'Update Decision Table Rules';
    this.prRequest.description = 'This PR updates the Drools decision table rules.';
  }

  downloadExcel(): void {
    this.exporting = true;
    this.exportService.exportExcel().subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'EligibilityRules.xlsx';
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        window.URL.revokeObjectURL(url);
        this.exporting = false;
      },
      error: (err: any) => {
        console.error('Error exporting Excel:', err);
        this.exporting = false;
      }
    });
  }

  submitPullRequest(): void {
    if (!this.prRequest.branchName || !this.prRequest.commitMessage || 
        !this.prRequest.title) {
      alert('Please fill in all required fields');
      return;
    }

    this.submittingPr = true;
    this.gitService.createPullRequest(this.prRequest).subscribe({
      next: (response: PullRequestResponse) => {
        alert(`Pull Request created successfully!\nPR URL: ${response.prUrl}`);
        this.submittingPr = false;
      },
      error: (err: any) => {
        alert(`Error creating Pull Request: ${err.error?.message || err.message}`);
        this.submittingPr = false;
      }
    });
  }

  get hasDiff(): boolean {
    return this.diff !== null && (
      this.diff.rowsAdded > 0 || 
      this.diff.rowsModified > 0 || 
      this.diff.rowsDeleted > 0 ||
      this.diff.columnsAdded > 0 ||
      this.diff.columnsModified > 0 ||
      this.diff.columnsDeleted > 0
    );
  }
}
