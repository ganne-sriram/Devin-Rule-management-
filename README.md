# Drools Rules Manager

> **Note**: Repository access and PR workflow verified ✓

A production-ready web application for maintaining Drools Decision Table rules stored in Excel files within a Git repository, featuring a clean Pull Request workflow.

## Features

- **Git Integration**: Clone, fetch, branch, commit, and push changes to your Git repository
- **Excel Parsing**: Load Drools decision tables from Excel with full metadata preservation
- **Visual Editor**: Grid-based UI for viewing, searching, and editing rules
- **Column Designer**: Add, edit, and reorder condition and action columns
- **Validation**: Pre-export validation to ensure Drools compatibility
- **Diff Preview**: Human-readable summary of changes before creating PRs
- **Pull Request Workflow**: Automated PR creation with change summaries
- **Role-Based Access Control**: Three roles - Viewer, Editor, and Approver
- **Docker Support**: Full containerization with docker-compose
- **CI/CD**: Automated builds, tests, and Drools verification

## Tech Stack

### Frontend
- Angular 18 (standalone components)
- TypeScript
- RxJS
- Angular Router
- CSS for styling

### Backend
- Java 17
- Spring Boot 3
- Apache POI (Excel handling)
- JGit (Git operations)
- Spring Security (RBAC)
- Maven

## Architecture

```
drools-rules-manager/
├── frontend/           # Angular 18 application
├── backend/            # Spring Boot 3 application
├── samples/            # Sample decision tables
├── scripts/            # Helper scripts
├── docker-compose.yml  # Docker orchestration
└── .github/workflows/  # CI/CD pipelines
```

## Prerequisites

- Java 17+
- Node.js 20+
- Maven 3.8+
- Docker & Docker Compose (for containerized deployment)
- Git credentials (PAT or SSH key)

## Quick Start

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd drools-rules-manager
   ```

2. **Configure Git credentials**
   
   Create a `.env` file in the root directory:
   ```env
   GIT_PROVIDER=github
   GIT_REPO_URL=https://github.com/your-org/your-repo.git
   GIT_DEFAULT_BRANCH=main
   GIT_EXCEL_PATH=rules/EligibilityRules.xlsx
   GIT_TOKEN=your_personal_access_token
   ```

3. **Start with Docker Compose**
   ```bash
   docker-compose up
   ```
   
   The application will be available at:
   - Frontend: http://localhost:4200
   - Backend API: http://localhost:8080

### Manual Development Setup

#### Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend will start on port 8080.

#### Frontend

```bash
cd frontend
npm install
npm start
```

Frontend will start on port 4200.

## Configuration

### Backend Configuration

Edit `backend/src/main/resources/application.properties`:

```properties
# Server
server.port=8080

# Git Configuration
git.provider=github
git.repository.url=${GIT_REPO_URL}
git.default.branch=${GIT_DEFAULT_BRANCH:main}
git.excel.path=${GIT_EXCEL_PATH}
git.token=${GIT_TOKEN}

# Security
security.default.username=admin
security.default.password=admin123
```

### Frontend Configuration

Edit `frontend/src/environments/environment.ts`:

```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```

## User Roles

### Viewer
- View rules and decision tables
- View diffs and validation reports
- Read-only access

### Editor
- All Viewer permissions
- Add, edit, and delete rules
- Add, edit, and delete columns
- Run validation
- Export Excel files

### Approver
- All Editor permissions
- Submit Pull Requests

## API Documentation

### Rules Endpoints

- `GET /api/rules/fetch` - Fetch latest rules from Git
- `GET /api/rules/table` - Get current decision table
- `GET /api/rules` - List all rules with pagination
- `POST /api/rules` - Create new rule
- `PUT /api/rules/{id}` - Update existing rule
- `DELETE /api/rules/{id}` - Delete rule

### Columns Endpoints

- `GET /api/columns` - List all columns
- `POST /api/columns` - Add new column
- `PUT /api/columns/{id}` - Update column
- `DELETE /api/columns/{id}` - Delete column
- `PUT /api/columns/{id}/reorder` - Reorder column

### Validation & Export

- `GET /api/validate` - Validate current decision table
- `GET /api/export/excel` - Export as Excel file
- `GET /api/diff` - Get diff summary

### Git Operations

- `GET /api/git/status` - Get repository status
- `POST /api/git/pull-request` - Create pull request

## Workflow

### Standard Workflow

1. **Fetch Rules**: Click "Fetch Latest" on the dashboard
2. **Edit Rules**: Navigate to Rules Grid to add/edit/delete rules
3. **Manage Columns**: Use Column Designer to modify decision table structure
4. **Validate**: Check validation report for any errors
5. **Preview Changes**: View diff summary to see all changes
6. **Export**: Download Excel file for preview (optional)
7. **Create PR**: Submit Pull Request with change summary

### Pull Request Naming Convention

Default branch name format: `devin/{timestamp}-{feature-description}`

Example: `devin/1234567890-update-eligibility-rules`

## Testing

### Backend Tests

```bash
cd backend
mvn test
```

### Frontend Tests

```bash
cd frontend
npm test
```

### Drools Verification

```bash
cd backend
mvn exec:java -Dexec.mainClass="com.drools.rulesmanager.util.DroolsVerifier" \
  -Dexec.args="../samples/EligibilityRules.xlsx"
```

## CI/CD

The project includes GitHub Actions workflows for:

1. **Backend CI**: Build, test, and Drools verification
2. **Frontend CI**: Lint, build, and test
3. **Docker Build**: Build and test Docker images

Workflows run on:
- Push to `main` branch
- Pull requests to `main`
- Push to branches matching `devin/**`

## Excel Format Requirements

Drools decision tables must include:

1. **Metadata Rows**:
   - `RuleSet` (required)
   - `Import` (optional)
   - `Variables` (optional)

2. **Header Rows**:
   - Row with `CONDITION` and `ACTION` labels
   - Row with column names
   - Row with DRL templates

3. **Rule Rows**: One row per rule

### Sample Structure

```
Row 1: RuleSet eligibility.rules
Row 2: Import java.util.*
Row 3: 
Row 4: CONDITION          | CONDITION    | ACTION
Row 5: age               | income       | result
Row 6: age > $param      | income > $p  | setResult($p)
Row 7: 18                | 50000        | "APPROVED"
Row 8: 65                | 30000        | "REVIEW"
```

## Security Best Practices

1. **Never commit secrets**: Use environment variables or secret managers
2. **Git credentials**: Store in `.env` file (gitignored) or use secret manager
3. **HTTPS over SSH**: Use HTTPS with personal access tokens for Git operations
4. **RBAC**: Assign appropriate roles to users
5. **Audit logs**: Enable logging for all modifications

## Troubleshooting

### Common Issues

**Issue**: Backend can't connect to Git repository
- **Solution**: Check `GIT_TOKEN` environment variable and repository URL

**Issue**: Excel parsing fails
- **Solution**: Verify Excel file follows Drools decision table format

**Issue**: Frontend can't reach backend
- **Solution**: Check `apiUrl` in environment configuration matches backend port

**Issue**: Docker containers fail to start
- **Solution**: Check Docker logs with `docker-compose logs`

### Logs

View backend logs:
```bash
docker-compose logs backend
```

View frontend logs:
```bash
docker-compose logs frontend
```

## Demo Script

See `scripts/demo.sh` for a complete walkthrough of the application features.

## Contributing

1. Fork the repository
2. Create a feature branch: `devin/{timestamp}-feature-name`
3. Make changes and test locally
4. Run all tests and validation
5. Create a Pull Request with detailed description

## License

MIT License - See LICENSE file for details

## Support

For issues, questions, or contributions, please create an issue in the repository.

## Roadmap

- [ ] OIDC authentication integration
- [ ] Persistent database support
- [ ] Advanced Drools rule editing
- [ ] Conflict resolution for concurrent edits
- [ ] Audit trail and history
- [ ] Advanced search and filtering
- [ ] Bulk operations
- [ ] Rule templates
- [ ] Export to multiple formats
