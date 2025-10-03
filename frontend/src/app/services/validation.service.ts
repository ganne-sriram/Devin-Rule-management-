import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { ValidationResult } from '../models/rule.model';

@Injectable({
  providedIn: 'root'
})
export class ValidationService {
  constructor(private api: ApiService) {}

  validate(): Observable<ValidationResult> {
    return this.api.get<ValidationResult>('/validation');
  }
}
