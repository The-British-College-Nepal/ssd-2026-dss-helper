#!/usr/bin/env bash
# Creates Role labels and all 18 Kanban Issues for the Data Structure Simulator Team Project.
# Safe to re-run: skips any issue whose title already exists.

set -e

echo "🏷️  Creating Role & Milestone labels..."
create_label() {
  gh label create "$1" --color "$2" --description "$3" --force 2>/dev/null || true
}

create_label "role-1-manager" "0e8a16" "Role 1: Team Manager / System Architect"
create_label "role-2-server"  "1d76db" "Role 2: Server-Side Programmer"
create_label "role-3-client"  "5319e7" "Role 3: Client-Side & Java Swing UI"
create_label "role-4-qa"      "d93f0b" "Role 4: QA & Automated Testing"

create_issue() {
  local title="$1"
  local labels="$2"
  local body="$3"
  local existing
  existing=$(gh issue list --state all --search "\"$title\" in:title" --json number -q '.[0].number' 2>/dev/null || echo "")
  if [ -n "$existing" ]; then
    echo "ℹ️  Skipping existing issue #$existing: $title"
  else
    gh issue create --title "$title" --label "$labels" --body "$body"
    echo "✅ Created: $title"
  fi
}

# Milestone 1
create_issue "[#1] Private Repo, 4 Branches & SSDFramework Setup" "role-1-manager" \
"### Acceptance Criteria\n- Private repo created from \`ssd-2026-dss-helper\` with all 4 branches (\`main\`, \`server\`, \`client\`, \`QA\`).\n- All 2-4 teammates added as Write collaborators + \`Sudan23\` added as Read collaborator on both repo and Kanban board.\n- Branch protection enabled on \`main\`."

create_issue "[#2] Automated CI Pipeline & 4-Branch Policy Gate" "role-4-qa" \
"### Acceptance Criteria\n- Verify \`.github/workflows/ci.yml\` runs \`mvn -B test\` and \`mvn -B javadoc:javadoc\` on PRs.\n- Confirm \`branch-policy\` blocks direct merges to \`main\` from anywhere except \`QA\`."

create_issue "[#3] System Architecture & Wire Protocol Spec (docs/PROTOCOL.md)" "role-1-manager" \
"### Acceptance Criteria\n- Expand \`docs/PROTOCOL.md\` with exact request/response formats for Stack, Queue, Singly Linked List, and BST.\n- Include UML Class Diagram and Client-Server Sequence Diagram."

# Milestone 2
create_issue "[#4] Design SimulationStep & StepRecorder Engine" "role-2-server" \
"### Acceptance Criteria\n- Build a \`StepRecorder\` helper on the server that captures micro-step \`SimulationStep\` frames (\`COMPARE\`, \`PUSH\`, \`POP\`, \`REWIRE_NEXT\`, \`GO_LEFT\`, \`VISIT\`) for every operation."

create_issue "[#5] Server: StackModel & QueueModel with Step Traces" "role-2-server" \
"### Acceptance Criteria\n- Implement Stack (\`PUSH\`, \`POP\`, \`PEEK\`) and Queue (\`ENQUEUE\`, \`DEQUEUE\`, \`PEEK\`) with step-by-step traces.\n- Return \`ERR|...\` on underflow/overflow without crashing the server thread."

create_issue "[#6] Swing UI: Client Socket Adapter & Playback Toolbar" "role-3-client" \
"### Acceptance Criteria\n- Wire \`SimulatorClient\` to \`SimulatorFrame\`.\n- Ensure **Prev Step**, **Next Step**, **Play / Pause** (\`javax.swing.Timer\`), **Reset**, and speed control work smoothly."

create_issue "[#7] Swing Canvas: Stack & Queue Visualizers" "role-3-client" \
"### Acceptance Criteria\n- Render vertical Stack boxes with \`TOP\` pointer arrow.\n- Render horizontal Queue boxes with \`FRONT\` and \`REAR\` arrows.\n- Highlight active elements during each \`SimulationStep\`."

create_issue "[#8] JUnit 5 Dummy-Client Tests: Stack & Queue" "role-4-qa" \
"### Acceptance Criteria\n- Extend \`App.ServerTest\` to test \`STACK:PUSH/POP/PEEK\` and \`QUEUE:ENQUEUE/DEQUEUE\` over \`App.DataChannel\`.\n- Verify step trace counts and underflow error handling."

# Milestone 3
create_issue "[#9] Server: SinglyLinkedListModel with Pointer Reassignment Traces" "role-2-server" \
"### Acceptance Criteria\n- Implement \`insertAt(index, val)\`, \`delete(val)\`, and \`search(val)\`.\n- Record traversal comparisons and pointer rewiring steps."

create_issue "[#10] Swing Canvas: Split [data|next] Boxes & Arrow Renderer" "role-3-client" \
"### Acceptance Criteria\n- Draw each Linked List node as a split rectangle (\`data\` + \`next\`) with directional \`Graphics2D\` arrows, \`HEAD\` label, and \`null\` terminator.\n- Highlight pointer reassignments step-by-step."

create_issue "[#11] JUnit 5 Dummy-Client Tests: Singly Linked List" "role-4-qa" \
"### Acceptance Criteria\n- Test head insert (\`index = 0\`), middle insert, delete, invalid index error, and step sequence over socket."

# Milestone 4
create_issue "[#12] Server: BinarySearchTreeModel (insert, search, inOrder, preOrder)" "role-2-server" \
"### Acceptance Criteria\n- Implement BST \`insert\`, \`search\`, \`inOrder\`, and \`preOrder\`.\n- Record every comparison (\`GO_LEFT\`, \`GO_RIGHT\`, \`FOUND\`, \`INSERT_LEAF\`, \`VISIT\`) as \`SimulationStep\` frames."

create_issue "[#13] Swing Canvas: Recursive (x, y) BST Layout & Path Highlighting" "role-3-client" \
"### Acceptance Criteria\n- Compute node \`(x, y)\` coordinates recursively from tree depth and horizontal spread.\n- Draw parent-child edges and highlight active traversal/search paths step-by-step."

create_issue "[#14] JUnit 5 Dummy-Client Tests: BST Operations & Traversals" "role-4-qa" \
"### Acceptance Criteria\n- Verify BST insertion, search hit/miss, exact sorted \`inOrder\`, and \`preOrder\` sequences over \`App.DataChannel\`."

# Milestone 5
create_issue "[#15] Protocol Violation & Defensive Input Hardening" "role-2-server,role-3-client" \
"### Acceptance Criteria\n- Malformed socket payloads throw \`ProtocolViolationException\` without crashing server threads.\n- Swing UI validates non-numeric inputs and displays friendly error dialogs."

create_issue "[#16] Server Concurrency & Multi-Client Stress Tests" "role-4-qa" \
"### Acceptance Criteria\n- JUnit 5 tests verify multiple sequential/concurrent dummy clients and clean error recovery."

create_issue "[#17] Javadoc & Code Quality Audit" "role-1-manager,role-2-server,role-3-client,role-4-qa" \
"### Acceptance Criteria\n- All public classes/methods have complete Javadoc (\`@param\`, \`@return\`, \`@throws\`, \`@author\`).\n- \`mvn test\` and \`mvn javadoc:javadoc\` pass cleanly."

# Milestone 6
create_issue "[#18] Final Integration Release (QA -> main) & 5-Min Presentation Prep" "role-1-manager,role-4-qa" \
"### Acceptance Criteria\n- Release PR \`QA -> main\` approved and merged by Role 1 with 100% green CI.\n- All 18 Kanban cards in \`Done\`.\n- Each member ready for 5-minute individual technical demo."

echo "🎉 All 18 Kanban Issues processed!"
