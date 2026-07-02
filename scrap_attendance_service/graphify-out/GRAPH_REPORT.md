# Graph Report - attendance_service  (2026-06-15)

## Corpus Check
- 15 files · ~2,027 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 68 nodes · 110 edges · 12 communities (7 shown, 5 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 2 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- [[_COMMUNITY_Community 0|Community 0]]
- [[_COMMUNITY_Community 1|Community 1]]
- [[_COMMUNITY_Community 2|Community 2]]
- [[_COMMUNITY_Community 3|Community 3]]
- [[_COMMUNITY_Community 4|Community 4]]
- [[_COMMUNITY_Community 5|Community 5]]
- [[_COMMUNITY_Community 6|Community 6]]
- [[_COMMUNITY_Community 7|Community 7]]
- [[_COMMUNITY_Community 8|Community 8]]
- [[_COMMUNITY_Community 9|Community 9]]
- [[_COMMUNITY_Community 10|Community 10]]

## God Nodes (most connected - your core abstractions)
1. `IAttendanceService` - 9 edges
2. `AttendanceService` - 8 edges
3. `AsistenciaResponse` - 6 edges
4. `AttendanceController` - 5 edges
5. `GetMapping` - 4 edges
6. `AsistenciaResponse` - 4 edges
7. `AsistenciaResponse` - 4 edges
8. `Override` - 4 edges
9. `AsistenciaRepository` - 3 edges
10. `Asistencia` - 3 edges

## Surprising Connections (you probably didn't know these)
- `IAttendanceService` --implements--> `AttendanceService`  [EXTRACTED]
  src/main/java/cl/patria/attendance_service/service/impl/IAttendanceService.java → src/main/java/cl/patria/attendance_service/service/AttendanceService.java

## Import Cycles
- None detected.

## Communities (12 total, 5 thin omitted)

### Community 0 - "Community 0"
Cohesion: 0.29
Nodes (8): IAttendanceService, Override, Asistencia, AsistenciaResponse, List, Sesion, SesionResponse, WebClient

### Community 1 - "Community 1"
Cohesion: 0.44
Nodes (5): AttendanceController, GetMapping, AsistenciaResponse, List, SesionResponse

### Community 2 - "Community 2"
Cohesion: 0.44
Nodes (4): AttendanceService, AsistenciaResponse, List, SesionResponse

### Community 3 - "Community 3"
Cohesion: 0.60
Nodes (3): AsistenciaRepository, Asistencia, List

### Community 4 - "Community 4"
Cohesion: 0.60
Nodes (3): Bean, WebClientConfig, WebClient

### Community 5 - "Community 5"
Cohesion: 0.60
Nodes (3): SesionRepository, List, Sesion

## Knowledge Gaps
- **3 isolated node(s):** `String`, `Asistencia`, `Sesion`
  These have ≤1 connection - possible missing edges or undocumented components.
- **5 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AttendanceService` connect `Community 2` to `Community 0`, `Community 1`?**
  _High betweenness centrality (0.218) - this node is a cross-community bridge._
- **Why does `IAttendanceService` connect `Community 0` to `Community 2`?**
  _High betweenness centrality (0.145) - this node is a cross-community bridge._
- **What connects `String`, `Asistencia`, `Sesion` to the rest of the system?**
  _3 weakly-connected nodes found - possible documentation gaps or missing edges._