# Assignment 3: Git Fundamentals and Collaboration

Local Git repository (`student-record-app/`) demonstrating repository initialization, `.gitignore`, feature branching, deliberate merge conflict resolution, and remote push/pull workflow.

---

## 📁 Structure
- [student-record-app/](student-record-app/) — Git repository (`main`, `feature/add-search`, `conflict-a`, `conflict-b`)
- [student-record-app/.gitignore](student-record-app/.gitignore) — Ignores `target/`, `*.class`, `*.jar`, `.idea/`, `.vscode/`, `.DS_Store`
- [student-record-app/README.md](student-record-app/README.md) — Project README (with resolved merge conflict)
- [remote-repo.git/](remote-repo.git/) — Local bare remote repository

---

## 🔀 Workflow Executed

1. **Initialize repo & initial commit:**
   ```bash
   git init -b main
   git add .
   git commit -m "chore: initial student record app with README and .gitignore"
   ```
2. **Feature branch & merge:**
   ```bash
   git checkout -b feature/add-search
   # updated README.md with search feature note
   git commit -am "feat: document student search feature"
   git checkout main
   git merge --no-ff feature/add-search -m "merge: feature/add-search into main"
   ```
3. **Deliberate merge conflict & resolution:**
   - Created `conflict-a` and `conflict-b` from `main`, both modifying the `Status:` line in `README.md`.
   - Merged `conflict-a` into `main` (fast-forward), then merged `conflict-b` into `main`:
     ```text
     Auto-merging README.md
     CONFLICT (content): Merge conflict in README.md
     Automatic merge failed; fix conflicts and then commit the result.
     ```
   - **Resolution:** Edited `README.md` to combine both updates (`Grading Module` and `Attendance Module`), removed conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`), and committed:
     ```bash
     git add README.md
     git commit -m "fix: resolve merge conflict between conflict-a and conflict-b"
     ```
4. **Remote push & pull:**
   ```bash
   git remote add origin ../remote-repo.git
   git push -u origin main
   git pull origin main
   ```

---

## 📜 Verified Commit History (`git log --oneline --graph --all`)

```text
*   0eeefde fix: resolve merge conflict between conflict-a and conflict-b
|\
| * fd4ea9f feat(b): update status in README
* | 8c06167 feat(a): update status in README
|/
*   909daf8 merge: feature/add-search into main
|\
| * fa96b92 feat: document student search feature
|/
* 37ae221 chore: initial student record app with README and .gitignore
```
