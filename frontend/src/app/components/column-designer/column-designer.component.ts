import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ColumnsService } from '../../services/columns.service';
import { RuleColumn } from '../../models/rule.model';

@Component({
  selector: 'app-column-designer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './column-designer.component.html',
  styleUrl: './column-designer.component.css'
})
export class ColumnDesignerComponent implements OnInit {
  columns: RuleColumn[] = [];
  editingColumn: RuleColumn | null = null;
  newColumn: RuleColumn | null = null;
  loading = false;

  dataTypes = ['STRING', 'NUMBER', 'BOOLEAN', 'DATE'];
  columnKinds = ['CONDITION', 'ACTION'];

  constructor(private columnsService: ColumnsService) {}

  ngOnInit(): void {
    this.loadColumns();
  }

  loadColumns(): void {
    this.loading = true;
    this.columnsService.getColumns().subscribe({
      next: (columns) => {
        this.columns = columns.sort((a, b) => a.index - b.index);
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading columns:', err);
        this.loading = false;
      }
    });
  }

  startEdit(column: RuleColumn): void {
    this.editingColumn = { ...column };
  }

  cancelEdit(): void {
    this.editingColumn = null;
  }

  saveEdit(): void {
    if (this.editingColumn) {
      this.columnsService.updateColumn(this.editingColumn.id, this.editingColumn).subscribe({
        next: () => {
          this.editingColumn = null;
          this.loadColumns();
        },
        error: (err) => console.error('Error updating column:', err)
      });
    }
  }

  deleteColumn(column: RuleColumn): void {
    if (confirm(`Delete column "${column.displayName}"? This will affect all rules.`)) {
      this.columnsService.deleteColumn(column.id).subscribe({
        next: () => this.loadColumns(),
        error: (err) => console.error('Error deleting column:', err)
      });
    }
  }

  startAddNew(): void {
    this.newColumn = {
      id: '',
      identifier: 'new_column',
      displayName: 'New Column',
      kind: 'CONDITION',
      dataType: 'STRING',
      operator: '',
      drlTemplate: '$param',
      index: this.columns.length
    };
  }

  cancelAddNew(): void {
    this.newColumn = null;
  }

  saveNew(): void {
    if (this.newColumn) {
      this.columnsService.addColumn(this.newColumn).subscribe({
        next: () => {
          this.newColumn = null;
          this.loadColumns();
        },
        error: (err) => console.error('Error adding column:', err)
      });
    }
  }

  moveUp(column: RuleColumn): void {
    const index = this.columns.findIndex(c => c.id === column.id);
    if (index > 0) {
      const newIndex = column.index - 1;
      this.columnsService.reorderColumn(column.id, newIndex).subscribe({
        next: () => this.loadColumns(),
        error: (err) => console.error('Error reordering column:', err)
      });
    }
  }

  moveDown(column: RuleColumn): void {
    const index = this.columns.findIndex(c => c.id === column.id);
    if (index < this.columns.length - 1) {
      const newIndex = column.index + 1;
      this.columnsService.reorderColumn(column.id, newIndex).subscribe({
        next: () => this.loadColumns(),
        error: (err) => console.error('Error reordering column:', err)
      });
    }
  }
}
