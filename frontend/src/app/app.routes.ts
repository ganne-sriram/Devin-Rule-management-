import { Routes } from '@angular/router';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { RulesGridComponent } from './components/rules-grid/rules-grid.component';
import { ColumnDesignerComponent } from './components/column-designer/column-designer.component';
import { ValidationReportComponent } from './components/validation-report/validation-report.component';
import { DiffExportComponent } from './components/diff-export/diff-export.component';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'rules', component: RulesGridComponent },
  { path: 'columns', component: ColumnDesignerComponent },
  { path: 'validation', component: ValidationReportComponent },
  { path: 'diff-export', component: DiffExportComponent }
];
