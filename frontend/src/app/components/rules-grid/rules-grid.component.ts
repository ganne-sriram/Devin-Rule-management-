import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RulesService } from '../../services/rules.service';
import { RuleRow, DecisionTable } from '../../models/rule.model';

@Component({
  selector: 'app-rules-grid',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rules-grid.component.html',
  styleUrl: './rules-grid.component.css'
})
export class RulesGridComponent implements OnInit {
  table: DecisionTable | null = null;
  rules: RuleRow[] = [];
  filteredRules: RuleRow[] = [];
  searchText = '';
  currentPage = 0;
  pageSize = 20;
  loading = false;
  editingRule: RuleRow | null = null;
  newRule: RuleRow | null = null;

  constructor(private rulesService: RulesService) {}

  ngOnInit(): void {
    this.loadTable();
  }

  loadTable(): void {
    this.loading = true;
    this.rulesService.getTable().subscribe({
      next: (table) => {
        this.table = table;
        this.rules = table.rows;
        this.applyFilter();
        this.loading = false;
      },
      error: (err: any) => {
        console.error('Error loading table:', err);
        this.loading = false;
      }
    });
  }

  applyFilter(): void {
    if (!this.searchText) {
      this.filteredRules = this.rules;
    } else {
      const search = this.searchText.toLowerCase();
      this.filteredRules = this.rules.filter(rule =>
        rule.ruleName.toLowerCase().includes(search) ||
        Object.values(rule.cellValues).some(val =>
          String(val).toLowerCase().includes(search)
        )
      );
    }
  }

  get paginatedRules(): RuleRow[] {
    const start = this.currentPage * this.pageSize;
    return this.filteredRules.slice(start, start + this.pageSize);
  }

  get totalPages(): number {
    return Math.ceil(this.filteredRules.length / this.pageSize);
  }

  startEdit(rule: RuleRow): void {
    this.editingRule = { ...rule };
  }

  cancelEdit(): void {
    this.editingRule = null;
  }

  saveEdit(): void {
    if (this.editingRule) {
      this.rulesService.updateRule(this.editingRule.id, this.editingRule).subscribe({
        next: () => {
          this.editingRule = null;
          this.loadTable();
        },
        error: (err: any) => console.error('Error updating rule:', err)
      });
    }
  }

  deleteRule(rule: RuleRow): void {
    if (confirm(`Delete rule "${rule.ruleName}"?`)) {
      this.rulesService.deleteRule(rule.id).subscribe({
        next: () => this.loadTable(),
        error: (err: any) => console.error('Error deleting rule:', err)
      });
    }
  }

  startAddNew(): void {
    this.newRule = {
      id: '',
      ruleName: 'New Rule',
      cellValues: {},
      rowNumber: this.rules.length + 1
    };
  }

  cancelAddNew(): void {
    this.newRule = null;
  }

  saveNew(): void {
    if (this.newRule) {
      this.rulesService.addRule(this.newRule).subscribe({
        next: () => {
          this.newRule = null;
          this.loadTable();
        },
        error: (err: any) => console.error('Error adding rule:', err)
      });
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
    }
  }

  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
    }
  }
}
