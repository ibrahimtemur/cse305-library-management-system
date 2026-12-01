<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Live progress tracker for user story LMS-001 (Domain model and persistence skeleton).
-->
# LMS-001 Progress Tracker — Domain Model and Persistence Skeleton

- **Story:** `LMS-001` (Sprint 1, Must, 3 pts, 3.5 planned human h)
- **Branch:** `feature/lms-001-domain-model` (branched from `develop`)
- **Owner:** Ibrahim Temur (`231805033`)
- **Reviewer:** Omer Faruk Kuş (`231805026`)
- **Status:** `In Progress` (TDD Red complete — starting Green phase)

## Checklist & Milestones
- [x] Branch `feature/lms-001-domain-model` created from `develop`; local Git author set to `Ibrahim Temur`
- [x] Trello card `LMS-001` moved to `In Progress`
- [x] `T-001-1` — Write failing JUnit 5 persistence and invariant tests first (TDD Red verified via `.\mvnw.cmd test-compile`)
- [ ] `T-001-2` — Implement 6 enums (18 values), 7 JPA entities, and 7 Spring Data JPA repositories (TDD Green)
- [ ] `T-001-4` — Run `.\mvnw.cmd test` & `.\mvnw.cmd -q test`, update docs, AI log, and `PROJECT_STATE.md`
- [ ] `T-001-3` — Peer review by Omer Faruk Kuş (pending before merge to `develop`)

## TDD & Commit Log
| Step | Phase | Commit | Notes |
|---|---|---|---|
| 1 | Setup | `51863ce` | Initialized `feature/lms-001-domain-model` and `LMS-001_PROGRESS.md` |
| 2 | Trello | — | Moved `LMS-001` card to `In Progress` |
| 3 | TDD Red | `b135b43` | Added 7 test classes (`EnumValuesTest`, `SchemaGenerationTest`, `EntityMappingTest`, `AssociationTest`, `ConstraintTest`, `SingleActiveLoanInvariantTest`, `RepositoryQueryTest`); `.\mvnw.cmd test-compile` failed as expected |
| 4a | TDD Green (Enums) | `68e5fb9` | Added 6 HW01 enums (18 constants total) under `edu.adu.lms.domain.enums` |
| 4b | TDD Green (Entities) | `0b6a308` | Added 7 JPA entities (`Book`, `BookCopy`, `Member`, `Librarian`, `Loan`, `Fine`, `Reservation`) under `edu.adu.lms.domain` |
| 4c | TDD Green (Repositories) | pending | Added 7 Spring Data JPA repositories under `edu.adu.lms.repository` |
