import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { RuleColumn } from '../models/rule.model';

@Injectable({
  providedIn: 'root'
})
export class ColumnsService {
  constructor(private api: ApiService) {}

  getColumns(): Observable<RuleColumn[]> {
    return this.api.get<RuleColumn[]>('/columns');
  }

  addColumn(column: RuleColumn): Observable<RuleColumn> {
    return this.api.post<RuleColumn>('/columns', column);
  }

  updateColumn(columnId: string, column: RuleColumn): Observable<RuleColumn> {
    return this.api.put<RuleColumn>(`/columns/${columnId}`, column);
  }

  deleteColumn(columnId: string): Observable<void> {
    return this.api.delete<void>(`/columns/${columnId}`);
  }

  reorderColumn(columnId: string, newIndex: number): Observable<void> {
    return this.api.put<void>(`/columns/${columnId}/reorder`, { newIndex });
  }
}
