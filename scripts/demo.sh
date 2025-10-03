#!/bin/bash

echo "========================================="
echo "Drools Rules Manager - Demo Script"
echo "========================================="
echo ""

echo "Prerequisites:"
echo "- Docker and Docker Compose installed"
echo "- Git credentials configured in .env file"
echo ""
echo "Press Enter to continue..."
read

echo "Step 1: Starting the application with Docker Compose..."
docker-compose up -d
echo "✓ Application started"
echo ""

echo "Waiting for services to be ready..."
sleep 15
echo ""

echo "Step 2: Checking backend health..."
curl -s http://localhost:8080/api/health | jq '.' || echo "Backend not ready yet"
echo ""

echo "Step 3: Opening the application in your browser..."
echo "Frontend URL: http://localhost:4200"
echo "Backend API: http://localhost:8080"
echo ""

echo "========================================="
echo "DEMO WORKFLOW"
echo "========================================="
echo ""

echo "1. DASHBOARD (http://localhost:4200/dashboard)"
echo "   - View repository status"
echo "   - Click 'Fetch Latest' to load rules from Git"
echo ""

echo "2. RULES GRID (http://localhost:4200/rules)"
echo "   - Search and filter rules"
echo "   - Click 'Edit' to modify a rule"
echo "   - Click 'Add New Rule' to create a rule"
echo "   - Click 'Delete' to remove a rule"
echo ""

echo "3. COLUMN DESIGNER (http://localhost:4200/columns)"
echo "   - View all condition and action columns"
echo "   - Click 'Edit' to modify column metadata"
echo "   - Click 'Add New Column' to create a column"
echo "   - Use ↑↓ buttons to reorder columns"
echo ""

echo "4. VALIDATION (http://localhost:4200/validation)"
echo "   - Review validation errors and warnings"
echo "   - Ensure all required fields are present"
echo "   - Check DRL template syntax"
echo ""

echo "5. DIFF & EXPORT (http://localhost:4200/diff-export)"
echo "   - View change summary (rows/columns added/modified/deleted)"
echo "   - Download Excel file for preview"
echo "   - Fill in PR details (branch name, commit message, title)"
echo "   - Click 'Submit Pull Request'"
echo ""

echo "========================================="
echo "API Testing Examples"
echo "========================================="
echo ""

echo "Fetch rules from Git:"
echo "curl http://localhost:8080/api/rules/fetch"
echo ""

echo "Get decision table:"
echo "curl http://localhost:8080/api/rules/table | jq '.'"
echo ""

echo "List rules:"
echo "curl 'http://localhost:8080/api/rules?page=0&size=10' | jq '.'"
echo ""

echo "Get validation result:"
echo "curl http://localhost:8080/api/validate | jq '.'"
echo ""

echo "Get diff summary:"
echo "curl http://localhost:8080/api/diff | jq '.'"
echo ""

echo "Get Git status:"
echo "curl http://localhost:8080/api/git/status | jq '.'"
echo ""

echo "========================================="
echo "Cleanup"
echo "========================================="
echo ""

echo "To stop the application:"
echo "docker-compose down"
echo ""

echo "To view logs:"
echo "docker-compose logs -f"
echo ""

echo "Demo script complete!"
echo "The application is running. Visit http://localhost:4200 to get started."
