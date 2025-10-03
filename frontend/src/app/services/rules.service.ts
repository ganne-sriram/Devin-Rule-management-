import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { DecisionTable, RuleRow } from '../models/rule.model';
import { HttpParams } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class RulesService {
  constructor(private api: ApiService) {}

  fetchRules(): Observable<DecisionTable> {
    return this.api.post<DecisionTable>('/rules/fetch', {});
  }

  getTable(): Observable<DecisionTable> {
    return this.api.get<DecisionTable>('/rules/table');
  }

  getRules(page?: number, size?: number, filter?: string): Observable<RuleRow[]> {
    let params = new HttpParams();
    if (page !== undefined) params = params.set('page', page.toString());
    if (size !== undefined) params = params.set('size', size.toString());
    if (filter) params = params.set('filter', filter);
    
    return this.api.get<RuleRow[]>('/rules', params);
  }

  addRule(rule: RuleRow): Observable<RuleRow> {
    return this.api.post<RuleRow>('/rules', rule);
  }

  updateRule(ruleId: string, rule: RuleRow): Observable<RuleRow> {
    return this.api.put<RuleRow>(`/rules/${ruleId}`, rule);
  }

  deleteRule(ruleId: string): Observable<void> {
    return this.api.delete<void>(`/rules/${ruleId}`);
  }
}
