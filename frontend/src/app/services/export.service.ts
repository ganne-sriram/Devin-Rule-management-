import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';

@Injectable({
  providedIn: 'root'
})
export class ExportService {
  constructor(private api: ApiService) {}

  exportExcel(): Observable<Blob> {
    return this.api.downloadFile('/export');
  }

  downloadExcel(blob: Blob, filename: string = 'decision-table.xlsx'): void {
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.click();
    window.URL.revokeObjectURL(url);
  }
}
