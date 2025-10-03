import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RulesService } from '../../services/rules.service';
import { GitService } from '../../services/git.service';
import { GitStatus, DecisionTable } from '../../models/rule.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  gitStatus: GitStatus | null = null;
  table: DecisionTable | null = null;
  loading = false;
  error: string | null = null;

  constructor(
    private rulesService: RulesService,
    private gitService: GitService
  ) {}

  ngOnInit(): void {
    this.loadGitStatus();
    this.loadTable();
  }

  loadGitStatus(): void {
    this.gitService.getStatus().subscribe({
      next: (status) => this.gitStatus = status,
      error: (err: any) => console.error('Error loading git status:', err)
    });
  }

  loadTable(): void {
    this.rulesService.getTable().subscribe({
      next: (table) => this.table = table,
      error: (err: any) => console.error('Error loading table:', err)
    });
  }

  fetchRules(): void {
    this.loading = true;
    this.error = null;
    this.rulesService.fetchRules().subscribe({
      next: (table) => {
        this.table = table;
        this.loading = false;
        this.loadGitStatus();
      },
      error: (err) => {
        this.error = err.error?.message || 'Failed to fetch rules';
        this.loading = false;
      }
    });
  }
}
