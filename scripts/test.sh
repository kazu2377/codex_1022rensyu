#!/usr/bin/env bash
set -euo pipefail
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
"$PROJECT_DIR/scripts/build.sh"
java -ea -cp "$PROJECT_DIR/out/main:$PROJECT_DIR/out/test" com.example.todo.TodoServiceTest
