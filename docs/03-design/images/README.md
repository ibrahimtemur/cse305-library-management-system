<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Directory index and regeneration commands for Sprint 1 SSD and DCD Mermaid diagrams under docs/03-design/images.
-->
# Sprint 1 Design Diagrams (`docs/03-design/images`)

Contains the Mermaid source files (`*.mmd`) and their pre-rendered vector (`*.svg`) and high-resolution raster (`*.png`) exports embedded in [`../SPRINT1_SSD.md`](../SPRINT1_SSD.md), [`../SPRINT1_DCD.md`](../SPRINT1_DCD.md), and [`../../04-sprints/sprint-1/HW03_Sprint1.md`](../../04-sprints/sprint-1/HW03_Sprint1.md).

## Files in This Directory

| Diagram Base Name | Type | Description |
|---|---|---|
| `ssd-lms-003-login-rbac` | Mermaid `sequenceDiagram` | Black-box SSD for `LMS-003` authentication, role landing redirects, `ROLE_LIBRARIAN`/`ROLE_MEMBER` RBAC, and `BR-011` `SUSPENDED` member circulation block (`UC-02`, `UC-10`). |
| `ssd-lms-004-catalog-search` | Mermaid `sequenceDiagram` | Black-box SSD for `LMS-004` catalog search, category/availability filtering, pagination, and book detail lookup (`UC-01`). |
| `ssd-lms-005a-book-crud` | Mermaid `sequenceDiagram` | Black-box SSD for `LMS-005` librarian Book create, update, and safe-delete integrity guard (`UC-03`). |
| `ssd-lms-005b-copy-lifecycle` | Mermaid `sequenceDiagram` | Black-box SSD for `LMS-005` copy registration, GoF `BookCopyState` manual transitions, locked statuses, and `BR-017` closed-`LOST` loan guard (`UC-03`, `BR-017`). |
| `dcd-1-domain-persistence` | Mermaid `classDiagram` | White-box DCD-1 for `edu.adu.lms.domain.*`, `domain.enums.*`, `AccountCredential`, and Spring Data JPA repositories. |
| `dcd-2a-web-application-security` | Mermaid `classDiagram` | White-box DCD-2a for Spring MVC controllers, application services, `BookSpecifications`, DTOs, and Spring Security components. |
| `dcd-2b-gof-book-copy-state` | Mermaid `classDiagram` | White-box DCD-2b for the GoF `BookCopyState` hierarchy, `BookCopyStates`, `BookCopy`, and `CopyLifecycleService` (`BR-017`). |

> **File Header Note:** The `.mmd` source files carry the mandatory CSE305 authorship header using Mermaid `%%` comments. Vector (`*.svg`) and raster (`*.png`) outputs are generated directly from these sources.

## Regeneration Commands (PowerShell from Repository Root)

```powershell
$diagrams = @(
  'ssd-lms-003-login-rbac',
  'ssd-lms-004-catalog-search',
  'ssd-lms-005a-book-crud',
  'ssd-lms-005b-copy-lifecycle',
  'dcd-1-domain-persistence',
  'dcd-2a-web-application-security',
  'dcd-2b-gof-book-copy-state'
)

foreach ($name in $diagrams) {
  npx --yes @mermaid-js/mermaid-cli -i "docs/03-design/images/$name.mmd" -o "docs/03-design/images/$name.svg" -b white
  npx --yes @mermaid-js/mermaid-cli -i "docs/03-design/images/$name.mmd" -o "docs/03-design/images/$name.png" -b white -s 2
}
```
