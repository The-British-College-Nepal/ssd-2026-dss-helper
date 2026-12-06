# 🏗️ SSD Component 1 Helper: Java Swing Data Structure Simulator
**Software Systems Development (CRN 12391) · Level 5 · The British College (Leeds Beckett University)**  
**Module Lecturer:** Sudan Pudasaini · **Official Topic #45:** *Data Structure Simulator*

---

## 📌 How to Use This Helper Template (Private Team Repo)

1. **Role 1 (Team Lead)** clicks **"Use this template"** $\rightarrow$ **"Create a new repository"** under their **personal GitHub account**:
   - **Visibility:** **Private** 🔒
   - **Check:** ✅ **"Include all branches"** *(this copies `main`, `server`, `client`, and `QA`!)*
   - **Name:** `ssd-2026-dss-team-<group-number>`
2. **Add Collaborators:**
   - **Repository:** `Settings` $\rightarrow$ `Collaborators` $\rightarrow$ Add your **2–4 teammates** (`Write`) and **`Sudan23`** (`Read`).
   - **Kanban Board:** Create a 4-column **GitHub Project** (`Todo`, `In Progress`, `In Review`, `Done`) and add teammates + `Sudan23` under Project `Settings` $\rightarrow$ `Manage access`!
3. **One-Click Backlog Creation (18 Kanban Issues):**
   - Go to **Actions** $\rightarrow$ **Initialize 18 Kanban Issues** $\rightarrow$ **Run workflow** (`main`).
   - GitHub Actions will automatically create all Role labels (`role-1-manager`..`role-4-qa`) and all **18 project tickets** from [`docs/PROJECT_PLAN.md`](docs/PROJECT_PLAN.md)! Link them to your Kanban board!

---

## 🌿 4-Branch Promotion & Merge Pattern

```text
  server/issue-* ──(PR)──▶ server ──┐
                                    ├──(PR + Integration)──▶ QA ──(PR + Full CI Green)──▶ main
  client/issue-* ──(PR)──▶ client ──┘                                                   ▲
                                                                                   (Role 1 Merges)
                                    QA/issue-* ──(PR)─────────┘
```

* **`server` (Role 2):** `DataStructureServer` + `Stack`, `Queue`, `SinglyLinkedList`, `BST` models + `SimulationStep` traces.
* **`client` (Role 3):** `SimulatorClient` + `SimulatorFrame` Java Swing canvas (`Next Step`, `Prev Step`, `Play/Pause`).
* **`QA` (Role 4):** Integrates `server` + `client`, authors JUnit 5 dummy-client tests (`DataStructureServerTest`), maintains `.github/workflows/ci.yml`, and opens Release PR `QA -> main`.
* **`main` (Role 1 — Team Manager):** Protected release branch. **Only Role 1 approves and merges `QA -> main`** once CI is 100% green.

---

## 🛠️ Local Build & Run

```bash
# Run JUnit 5 socket & protocol tests
mvn test

# Verify Javadoc generation
mvn javadoc:javadoc

# Launch Server + Swing Simulator UI
mvn compile exec:java -Dexec.mainClass="dss.Driver"
```
