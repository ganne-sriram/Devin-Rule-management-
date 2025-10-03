import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { GitStatus, PullRequestRequest, PullRequestResponse } from '../models/rule.model';

@Injectable({
  providedIn: 'root'
})
export class GitService {
  constructor(private api: ApiService) {}

  getStatus(): Observable<GitStatus> {
    return this.api.get<GitStatus>('/git/status');
  }

  createPullRequest(request: PullRequestRequest): Observable<PullRequestResponse> {
    return this.api.post<PullRequestResponse>('/git/pull-request', request);
  }
}
