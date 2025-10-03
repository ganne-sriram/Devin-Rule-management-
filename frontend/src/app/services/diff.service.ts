import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { DiffSummary } from '../models/rule.model';

@Injectable({
  providedIn: 'root'
})
export class DiffService {
  constructor(private api: ApiService) {}

  getDiff(): Observable<DiffSummary> {
    return this.api.get<DiffSummary>('/diff');
  }
}
