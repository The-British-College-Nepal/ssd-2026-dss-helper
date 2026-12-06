# 📡 Wire Protocol Specification (`docs/PROTOCOL.md`)

All communication between `SimulatorClient` (`App.Client`) and `DataStructureServer` (`App.Server`) uses `App.DataChannel.sendString()` and `receiveString()`.

## 1. Request Format (Client $\rightarrow$ Server)
```text
PING
STACK:PUSH:<int> | STACK:POP | STACK:PEEK
QUEUE:ENQUEUE:<int> | QUEUE:DEQUEUE | QUEUE:PEEK
LL:INSERT_AT:<index>:<int> | LL:DELETE:<int> | LL:SEARCH:<int>
BST:INSERT:<int> | BST:SEARCH:<int> | BST:INORDER | BST:PREORDER
```

## 2. Response Format (Server $\rightarrow$ Client)
- **Success:**
  ```text
  OK|<stepCount>
  STEP|0|<ACTION>|<description>|<stateSnapshot>|<highlightIndices>
  ...
  ```
- **Domain Error (e.g. Empty Stack Pop / Invalid Index):**
  ```text
  ERR|<descriptive error message>
  ```
*(Role 1 & Role 2: expand this document with your exact `stateSnapshot` encoding for Linked List and BST nodes!)*
