# Expense Tracker MCP Server

An MCP (Model Context Protocol) server built with Java 21 and Spring Boot that lets Claude track expenses through natural language, e.g. "Add ₹250 for lunch".

## Tech stack

Java 21, Spring Boot 3.5.x, Spring AI MCP Server (stdio), Spring Data JPA, H2, Maven

## Build and run

Requires JDK 21.

```bash
mvn clean package -DskipTests
npx @modelcontextprotocol/inspector java -jar target/expense-tracker-mcp-0.0.1-SNAPSHOT.jar
```

## Tools

| Tool | Description |
|---|---|
| `ping` | Checks that the server is reachable |
| `add_expense(amount, category, note)` | Adds an expense dated today |
| `list_expenses(month)` | Lists a month's expenses with a total (defaults to the current month) |
| `get_summary(category, month)` | Total spent on a category in a month |

## Use with Claude Desktop

Add this under `mcpServers` in `claude_desktop_config.json`, using the absolute path to your jar (backslashes doubled on Windows):

```json
"expense-tracker": {
  "command": "java",
  "args": ["-jar", "C:\\path\\to\\expense-tracker-mcp-0.0.1-SNAPSHOT.jar"]
}
```

Then fully quit and reopen Claude Desktop and try: "Add ₹250 for lunch".

## Data

Expenses are stored in an H2 file database at `~/expense-tracker/expenses`.
