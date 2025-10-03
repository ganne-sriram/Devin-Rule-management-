export interface RuleColumn {
  id: string;
  identifier: string;
  displayName: string;
  kind: 'CONDITION' | 'ACTION';
  dataType: 'STRING' | 'NUMBER' | 'BOOLEAN' | 'DATE';
  operator?: string;
  drlTemplate: string;
  index: number;
}

export interface RuleRow {
  id: string;
  ruleName: string;
  cellValues: { [key: string]: any };
  salience?: number;
  enabled?: boolean;
  noLoop?: boolean;
  rowNumber: number;
}

export interface DecisionTable {
  ruleSet: string;
  ruleSetName?: string;
  imports: string[];
  variables: { [key: string]: string };
  columns: RuleColumn[];
  rows: RuleRow[];
  sheetName: string;
}

export interface ValidationError {
  message: string;
  location: string;
  type: 'MISSING_HEADER' | 'MISSING_TEMPLATE' | 'TYPE_MISMATCH' | 'INVALID_STRUCTURE';
}

export interface ValidationWarning {
  message: string;
  location: string;
}

export interface ValidationResult {
  valid: boolean;
  message: string;
  errors: string[];
  warnings: string[];
}

export interface DiffChange {
  type: 'ROW_ADDED' | 'ROW_MODIFIED' | 'ROW_DELETED' | 'COLUMN_ADDED' | 'COLUMN_MODIFIED' | 'COLUMN_DELETED';
  description: string;
  location: string;
}

export interface DiffSummary {
  rowsAdded: number;
  rowsModified: number;
  rowsDeleted: number;
  columnsAdded: number;
  columnsModified: number;
  columnsDeleted: number;
  changes: DiffChange[];
  details?: string[];
}

export interface GitStatus {
  repositoryUrl: string;
  currentBranch: string;
  lastFetchTime: string;
  lastCommitHash: string;
  hasUncommittedChanges: boolean;
}

export interface PullRequestRequest {
  title: string;
  description: string;
  branchName?: string;
  commitMessage?: string;
}

export interface PullRequestResponse {
  prNumber: string;
  prUrl: string;
  branchName: string;
  status: string;
}
