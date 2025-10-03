import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ValidationService } from '../../services/validation.service';
import { ValidationResult } from '../../models/rule.model';

@Component({
  selector: 'app-validation-report',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './validation-report.component.html',
  styleUrl: './validation-report.component.css'
})
export class ValidationReportComponent implements OnInit {
  result: ValidationResult | null = null;
  loading = false;

  constructor(private validationService: ValidationService) {}

  ngOnInit(): void {
    this.runValidation();
  }

  runValidation(): void {
    this.loading = true;
    this.validationService.validate().subscribe({
      next: (result) => {
        this.result = result;
        this.loading = false;
      },
      error: (err: any) => {
        console.error('Error running validation:', err);
        this.loading = false;
      }
    });
  }

  get hasErrors(): boolean {
    return (this.result?.errors.length ?? 0) > 0;
  }

  get hasWarnings(): boolean {
    return (this.result?.warnings.length ?? 0) > 0;
  }
}
