# 🏗️ SSD Component 1 Project Plan: Java Swing Data Structure Simulator
**Course:** Software Systems Development (CRN 12391) · Level 5 · 20 Credits  
**Institution:** The British College (in partnership with Leeds Beckett University)  
**Module Lecturer:** Sudan Pudasaini · **Module Leader:** Mark Dixon  
**Official Topic:** #45 — *Data Structure Simulator* (Client–Server Architecture extending `SSD Comms Framework`)

---

## 1. Architectural Compliance (University Requirements)

To satisfy **100% of the LBU Component 1 brief**, the application **MUST** use a distributed **Client–Server TCP Socket Architecture** extending the official `SSD Comms Framework` (`App` package):

```
┌─────────────────────────────────────────────────────────────────────────┐
│ ROLE 3: Java Swing Client (SimulatorClient extends App.Client)          │
│  ├─ ControlPanel (Structure tabs: Stack, Queue, LinkedList, BST)        │
│  ├─ SimulatorCanvas (extends JPanel, custom Graphics2D rendering)       │
│  ├─ PlaybackToolbar (Next Step, Prev Step, Play/Pause Timer, Speed)     │
│  └─ StepLogPanel (Displays algorithm narration per step)                │
└───────────────────────────────┬─────────────────────────────────────────┘
                                │ TCP Socket (App.DataChannel)
                                │ Commands: "STACK:PUSH:42" / "BST:INORDER"
                                │ Responses: Serialized SimulationTrace (Steps)
┌───────────────────────────────▼─────────────────────────────────────────┐
│ ROLE 2: Multi-Threaded Server (DataStructureServer extends App.Server)  │
│  ├─ ClientHandler (parses protocol, throws ProtocolViolationException)  │
│  ├─ LinearStructures (StackModel, QueueModel, SinglyLinkedListModel)    │
│  ├─ TreeStructures (BinarySearchTreeModel + recursive (x,y) layout)     │
│  └─ StepRecorder (captures micro-steps: COMPARE, POINTER_CHANGE, etc.)  │
└───────────────────────────────▲─────────────────────────────────────────┘
                                │ Automated Socket Verification
┌───────────────────────────────┴─────────────────────────────────────────┐
│ ROLE 4: QA / Test Engineer (DataStructureServerTest extends ServerTest) │
│  └─ JUnit 5 Dummy Client tests via App.DataChannel (no direct model ref)│
└─────────────────────────────────────────────────────────────────────────┘
```

### Core Engineering Principle
The **Server** owns the data structures and algorithms and emits a **step-by-step execution trace** (`List<SimulationStep>`). The **Swing Client** is a pure visualizer & playback controller that renders each `SimulationStep` on `JPanel` using `Graphics2D`.

---

## 2. Team Size & Role Mapping (Min 2, Max 4 Students)

Every student is graded **individually** (5-minute live technical demo + Git commit/PR evidence). Use this mapping depending on your team size:

| Role | 4-Member Team (Standard) | 3-Member Team | 2-Member Team |
| :--- | :--- | :--- | :--- |
| **Role 1: Team Manager / Architect** | Student A (Repo, Kanban, Docs, Protocol, Integration) | Shared by Student A (with Server or Client) | Student A owns **Role 1 + Role 2 (Server)** |
| **Role 2: Server-Side Programmer** | Student B (`App.Server`, DS Models, StepRecorder) | Student A (`App.Server` + Architecture) | Student A (`App.Server` + DS Models) |
| **Role 3: Client-Side Programmer** | Student C (`App.Client`, Swing Canvas, Playback) | Student B (`App.Client` + Swing UI) | Student B owns **Role 3 (Swing) + Role 4 (Tests)** |
| **Role 4: QA / Test Engineer** | Student D (`App.ServerTest`, JUnit 5 Dummy Client) | Student C (`App.ServerTest` + GitHub Project QA) | Student B (`App.ServerTest` + UI) |

---

## 3. Private GitHub Repo & GitHub Project Setup Guide (Step-by-Step)

> [!IMPORTANT]
> Your project repository and Kanban board live under the **Team Lead's personal GitHub account** as a **Private Repository** (NOT inside `The-British-College-Nepal`).

### Step 3.1 — Create the Private Repository (Team Lead / Role 1)
1. Log into GitHub $\rightarrow$ Click **`+`** (top right) $\rightarrow$ **New repository**.
2. **Repository name:** `ssd-2026-dss-team-<group-number>` (e.g. `ssd-2026-dss-team-04`).
3. **Visibility:** Select **Private** 🔒.
4. Initialize with `.gitignore` (Java) and `README.md` (or push `SSDFramework-master` as the initial `main` commit).

### Step 3.2 — Add Teammates & Lecturer as Collaborators (Zero Access Trouble!)
1. Inside the repository, go to **Settings** $\rightarrow$ **Collaborators** $\rightarrow$ **Add people**.
2. Add all **2–4 team members** with **Write** (or **Admin**) access.
3. Add your Lecturer (`Sudan23`) with **Read** (or **Triage**) access for grading & commit verification.
4. **Every teammate must open their email / GitHub notifications and click "Accept invitation"** before they can push branches or view the Kanban board!

### Step 3.3 — Create the 4 Active Branches & Branch Protection (`main`, `server`, `client`, `QA`)

Every project repository **MUST** maintain **4 active long-lived branches** with a strict promotion/merge pattern:

```text
  server/issue-* ──(PR)──▶ server ──┐
                                    ├──(PR + Integration)──▶ QA ──(PR + Full CI Green)──▶ main
  client/issue-* ──(PR)──▶ client ──┘
                                                              ▲
                                    QA/issue-* ──(PR)─────────┘
```

1. **Initialize the 4 active branches** (Role 1 runs once after initial `main` commit):
   ```bash
   git checkout -b server && git push -u origin server
   git checkout -b client main && git push -u origin client
   git checkout -b QA main && git push -u origin QA
   git checkout main
   ```
2. **Branch Responsibilities & Merge Rules:**
   - **`server` (Role 2):** Server-side models (`Stack`, `Queue`, `SinglyLinkedList`, `BST`) and `App.Server` protocol handlers. Feature branches (`server/issue-*`) merge here via PR.
   - **`client` (Role 3):** `App.Client` and Java Swing UI (`SimulatorCanvas`, `PlaybackToolbar`). Feature branches (`client/issue-*`) merge here via PR.
   - **`QA` (Role 4):** Integration & verification branch. `server` and `client` merge into `QA` via PR; Role 4 merges `QA/issue-*` test suites here and verifies `mvn test` across the integrated system, then **opens** a Release PR (`QA -> main`) once all tests pass.
   - **`main` (Role 1 — Team Manager):** Protected release branch. **Only Role 1 (Team Manager) approves and merges `QA -> main`** after verifying Role 4's green CI/JUnit test report. Direct pushes to `main` (and bypassing `QA` from `server`/`client`) are forbidden.
3. **Protect `main` (and optionally `QA`) in GitHub Settings:**
   - Go to **Settings** $\rightarrow$ **Branches** $\rightarrow$ **Add branch protection rule** for `main`.
   - Enable ✅ **Require a pull request before merging** and ✅ **Require status checks to pass before merging** (`mvn test`).

### Step 3.4 — Create & Link the Private GitHub Project (Kanban Board)
1. Inside your **Private Repository**, click the **Projects** tab $\rightarrow$ click the dropdown next to **Link a project** $\rightarrow$ **New project**.
2. Choose **Board** template $\rightarrow$ Name it `SSD-DSS Kanban Board`.
3. Set up **4 columns**:
   - `📋 Todo`
   - `🚧 In Progress`
   - `👀 In Review`
   - `✅ Done`
4. **Grant Team Access to the Board (CRITICAL!):**
   - On the Project Board, click **`...`** (top right) $\rightarrow$ **Settings** $\rightarrow$ **Manage access**.
   - Add each teammate (by GitHub username) with **Write** access! *(In personal private repos, adding collaborators to the repo does NOT automatically grant write access to the Project board unless you add them in Project Settings $\rightarrow$ Manage access!)*
5. **Enable Built-in Automations:**
   - Click **`...`** $\rightarrow$ **Workflows**:
     - `Item added to project` $\rightarrow$ Set status `Todo`
     - `Pull request linked` $\rightarrow$ Set status `In Review`
     - `Item closed` $\rightarrow$ Set status `Done`

### Step 3.5 — Daily Team Git Workflow (4-Branch Pattern)
```bash
# Role 2 (Server) example:
git checkout server && git pull origin server
git checkout -b server/issue-4-stack-queue
mvn test
git add . && git commit -m "feat(server): add Stack & Queue step traces (Closes #4)"
git push -u origin server/issue-4-stack-queue
# -> Open PR: server/issue-4-stack-queue -> server

# Role 3 (Client) example:
git checkout client && git pull origin client
git checkout -b client/issue-6-swing-canvas
mvn test
git add . && git commit -m "feat(client): render Stack & Queue boxes in Swing (Closes #6)"
git push -u origin client/issue-6-swing-canvas
# -> Open PR: client/issue-6-swing-canvas -> client

# Role 4 (QA) verification & Role 1 (Team Manager) release merge:
# 1. Role 4 opens PRs: server -> QA  (and)  client -> QA
# 2. On QA/issue-7-tests, Role 4 runs full `mvn test` -> merges PR -> QA
# 3. Once QA is 100% green, Role 4 opens Release PR: QA -> main
# 4. Role 1 (Team Manager) reviews the QA test report, approves, and merges QA -> main!
```

---

## 4. Complete Multi-Phase Kanban Backlog (All Tasks to Secure Full Marks)

Unlike the 3-step weekly labs, this project is structured into **6 Milestones (18 Granular Issues)** so every team member has clear, verifiable tickets mapped to the LBU grading rubric.

### Milestone 1: Foundation, Architecture, CI & Wire Protocol *(Week 1)*
| Issue | Title | Owner | Acceptance Criteria |
| :---: | :--- | :---: | :--- |
| **#1** | **Private Repo, 4 Branches & `SSDFramework` Setup** | Role 1 | Private repo created, 4 active branches (`main`, `server`, `client`, `QA`) pushed, `pom.xml` builds `SSDFramework`, teammates added to repo & Kanban board. |
| **#2** | **Automated CI Pipeline with GitHub Actions (`.github/workflows/ci.yml`)** | **Role 4 (QA)** | QA authors a GitHub Actions workflow using `actions/checkout@v4` + `actions/setup-java@v4` (Java 21) that runs `mvn -B test` automatically on every `push` and `pull_request` to `server`, `client`, `QA`, and `main`, posting test results to the GitHub Actions summary. |
| **#3** | **System Architecture & Wire Protocol Spec (`docs/PROTOCOL.md`)** | Role 1 | Defines exact socket commands (e.g., `STACK:PUSH:10`, `QUEUE:DEQUEUE`, `LL:INSERT_AT:1:25`, `BST:INSERT:50`, `BST:INORDER`) and serialized `StepSnapshot` format; UML Class & Sequence diagrams included. |

### Milestone 2: Step-by-Step Engine & Linear Structures *(Weeks 2–3)*
| Issue | Title | Owner | Acceptance Criteria |
| :---: | :--- | :---: | :--- |
| **#3** | **Design `SimulationStep` & `StepRecorder` Model** | Role 2 | Immutable step snapshot class (`stepNumber`, `actionType`, `message`, `highlightedIndices/Ids`, `serializedState`) so every algorithm records micro-steps instead of jumping to final state. |
| **#4** | **Server: `StackModel` & `QueueModel` with Step Traces** | Role 2 | Supports `push`, `pop`, `peek` (Stack) and `enqueue`, `dequeue`, `peek` (Queue). Throws `ErrorReportException` on underflow/overflow; records steps. |
| **#5** | **Swing UI: Main Window, `DataChannel` Client & Playback Toolbar** | Role 3 | `SimulatorClient extends App.Client` connects to server; `PlaybackToolbar` has **Next Step**, **Prev Step**, **Play / Pause** (`javax.swing.Timer`), **Reset**, and **Speed Slider**. |
| **#6** | **Swing Canvas: Stack & Queue Visualizers** | Role 3 | Renders vertical Stack boxes (`TOP` pointer arrow) and horizontal Queue boxes (`FRONT` / `REAR` arrows) with color highlights during active `SimulationStep`. |
| **#7** | **JUnit 5 Dummy-Client Tests: Stack & Queue** | Role 4 | `StackQueueServerTest extends App.ServerTest` verifies `push`/`pop`/`enqueue`/`dequeue` step traces and underflow `ErrorReportException` over `App.DataChannel`. |

### Milestone 3: Singly Linked List & Pointer Visualization *(Week 4)*
| Issue | Title | Owner | Acceptance Criteria |
| :---: | :--- | :---: | :--- |
| **#8** | **Server: `SinglyLinkedListModel` with Micro-Step Pointer Traces** | Role 2 | Supports `insertAt(index, value)`, `delete(value)`, `search(value)`. Records step-by-step traversal comparisons (`COMPARE`) and pointer reassignments (`REWIRE_NEXT`). |
| **#9** | **Swing Canvas: Split `[data \| next]` Boxes & Arrow Renderer** | Role 3 | Draws each node as a split rectangle (`data` cell + `next` pointer cell) with directional `Graphics2D` arrows, `HEAD` label, `null` terminator, and animated pointer reassignment highlights. |
| **#10** | **JUnit 5 Dummy-Client Tests: Singly Linked List** | Role 4 | Tests `insertAt(0, x)` (head insert), middle insert, `delete(x)`, invalid index `ErrorReportException`, and step trace order over socket. |

### Milestone 4: Binary Search Tree (BST) & Recursive Layout *(Week 5)*
| Issue | Title | Owner | Acceptance Criteria |
| :---: | :--- | :---: | :--- |
| **#11** | **Server: `BinarySearchTreeModel` (`insert`, `search`, `inOrder`, `preOrder`)** | Role 2 | Records every node comparison (`GO_LEFT`, `GO_RIGHT`, `FOUND`, `INSERT_LEAF`, `VISIT`) as `SimulationStep` frames. |
| **#12** | **Swing Canvas: Recursive `(x, y)` Tree Layout & Path Highlighting** | Role 3 | Computes `(x, y)` recursively from tree depth and horizontal spread (`spread / 2` per level); draws parent-child edges and highlights active traversal/search paths step-by-step. |
| **#13** | **JUnit 5 Dummy-Client Tests: BST Operations & Traversals** | Role 4 | Verifies BST insertion, search hit/miss, exact `inOrder` (sorted) and `preOrder` traversal step sequences via `App.DataChannel`. |

### Milestone 5: Defensive Engineering, Error Handling & Polish *(Week 6)*
| Issue | Title | Owner | Acceptance Criteria |
| :---: | :--- | :---: | :--- |
| **#14** | **Protocol Violation & Input Validation Hardening** | Role 2 & 3 | Malformed commands throw `ProtocolViolationException` without crashing server threads; Swing UI validates non-numeric inputs and displays friendly `JOptionPane` / status bar errors. |
| **#15** | **Server Concurrency & Multi-Client Stress Tests** | Role 4 | JUnit tests verify multiple sequential/concurrent dummy clients and clean error recovery. |
| **#16** | **Javadoc & Code Quality Audit** | All Roles | Every public class and method has complete Javadoc (`@param`, `@return`, `@throws`, `@author`); zero compiler warnings; `.gitignore` clean. |

### Milestone 6: Final Integration & 5-Minute Technical Presentation *(Assessment Week)*
| Issue | Title | Owner | Acceptance Criteria |
| :---: | :--- | :---: | :--- |
| **#17** | **End-to-End Integration Dry Run & `README.md` Guide** | Role 1 | Clean build (`mvn test` 100% green), launch instructions verified on fresh clone, GitHub Kanban board shows all tickets in `Done`. |
| **#18** | **Individual 5-Minute Technical Presentation Prep** | All Roles | Each member prepares 4–5 technical slides + live IDE code walkthrough + live `mvn test` / Swing demo following `presentation-guide.md`. |

---

## 5. Wire Protocol & Step Snapshot Design (Quick Reference)

To keep socket communication simple over `App.DataChannel` (using `sendString` / `receiveString`), encode responses cleanly as structured lines or pipe-delimited frames:

```text
# Example Client -> Server Command
LL:INSERT_AT:1:42

# Example Server -> Client Response (Step Trace)
OK|4
STEP|0|TRAVERSE|Start at HEAD (node 10)|nodes=[10,20,30]|highlight=0|arrow=-1
STEP|1|COMPARE|Index 1 reached at node 20; allocate new node 42|nodes=[10,20,30]|highlight=1|arrow=-1
STEP|2|REWIRE|Set 42.next -> 20, then update 10.next -> 42|nodes=[10,42,20,30]|highlight=1|arrow=1->2
STEP|3|DONE|Inserted 42 at index 1|nodes=[10,42,20,30]|highlight=-1|arrow=-1
```

This keeps `App.DataChannel` **100% text-safe**, easy to debug in unit tests (Role 4), and trivial for the Swing `SimulatorCanvas` (Role 3) to parse and animate step-by-step!

---

## 6. Role 4 (QA) Industry-Standard GitHub Actions CI Guide (`.github/workflows/ci.yml`)

Role 4 authors this workflow on `QA/issue-2-ci-pipeline` and merges it into `QA` (Role 1 then promotes it to `main`). It teaches **5 industry CI/CD best practices**:

1. **Least-Privilege `permissions`:** Restricts `GITHUB_TOKEN` to only `contents: read`, `checks: write`, and `pull-requests: write`.
2. **Concurrency Control:** Cancels redundant queued runs when a developer pushes a quick fix to the same PR branch (`cancel-in-progress: true`).
3. **Maven Dependency Caching:** Uses `cache: maven` in `actions/setup-java@v4` for fast builds.
4. **Multi-Stage Quality Gate:** Runs compilation, JUnit 5 tests (`mvn -B test`), and Javadoc validation (`mvn -B javadoc:javadoc`).
5. **Test Artifacts & PR Reporting:** Uploads `target/surefire-reports` (`if: always()`) and writes a test summary to `$GITHUB_STEP_SUMMARY` + PR checks so Role 1 has full visibility before approving `QA -> main`.

```yaml
name: "SSD Team Project — CI Quality Gate"

on:
  push:
    branches: [main, QA, server, client]
  pull_request:
    branches: [main, QA, server, client]

permissions:
  contents: read
  checks: write
  pull-requests: write

concurrency:
  group: ${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: true

jobs:
  build-and-test:
    name: "Compile, JUnit 5 Tests & Javadoc"
    runs-on: ubuntu-latest

    steps:
      - name: Checkout Code
        uses: actions/checkout@v4

      - name: Set up Java 21 (Temurin) with Maven Cache
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
          cache: maven

      - name: Run Automated JUnit 5 Suite
        run: mvn -B test

      - name: Verify Javadoc Generation
        run: mvn -B javadoc:javadoc

      - name: Publish Surefire Test Summary
        if: always()
        run: |
          echo "### 🧪 JUnit 5 Test Results" >> "$GITHUB_STEP_SUMMARY"
          for f in target/surefire-reports/*.txt; do
            [ -f "$f" ] && echo '```' >> "$GITHUB_STEP_SUMMARY" && cat "$f" >> "$GITHUB_STEP_SUMMARY" && echo '```' >> "$GITHUB_STEP_SUMMARY"
          done

      - name: Upload Test Reports Artifact
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: surefire-test-reports
          path: target/surefire-reports/
          retention-days: 14
```

### Industry Governance Rules (Role 1 Configures in GitHub Settings)
- **Branch Protection on `main`:** Require Pull Request approval from Role 1 + require **`Compile, JUnit 5 Tests & Javadoc`** status check to pass + require branches to be up to date before merging.
- **Optional `.github/CODEOWNERS` (Role 1):** Assign `@role2-user` to `/src/main/java/**/server/**`, `@role3-user` to `/src/main/java/**/client/**`, and `@role4-user` to `/src/test/**` and `/.github/**` so GitHub auto-requests the right reviewer on every PR!

---

## 7. Team Registration & Instructor Progress Tracking

Because your repository and Kanban board are **private** under the Team Lead's account, your lecturer (`Sudan23`) can only track your progress if you complete all 3 registration steps in Week 1:

1. **Add `Sudan23` as a Collaborator on BOTH:**
   - **Private Repo:** `Settings` $\rightarrow$ `Collaborators` $\rightarrow$ `Add people` $\rightarrow$ `Sudan23` (`Read` or `Triage`).
   - **Private GitHub Project (Kanban Board):** `...` $\rightarrow$ `Settings` $\rightarrow$ `Manage access` $\rightarrow$ `Sudan23` (`Read`).
2. **Submit Team Details to Lecturer:**
   - Team Name / Group Number & Chosen Project Topic
   - Private Repository Slug (e.g., `studentA/ssd-2026-dss-team-01`)
   - Kanban Board URL
   - Member List (2–4 students) with GitHub usernames and assigned Roles (1–4)
3. **Weekly Automated Progress Checks:**
   - Your lecturer tracks every team via `neo_SSD/scripts/track_team_projects.sh`, verifying:
     - All **4 branches** (`main`, `server`, `client`, `QA`) are active.
     - **Issues & PRs** are moving across the Kanban board.
     - **GitHub Actions CI** is green on PRs and `main`.
     - **Individual commits** on `main` / branches match each student's assigned role for the 5-minute viva.
