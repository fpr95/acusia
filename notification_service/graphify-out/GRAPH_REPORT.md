# Graph Report - notification_service  (2026-06-24)

## Corpus Check
- 14 files · ~2,621 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 89 nodes · 183 edges · 14 communities (7 shown, 7 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 4 edges (avg confidence: 0.8)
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
- [[_COMMUNITY_Community 11|Community 11]]
- [[_COMMUNITY_Community 13|Community 13]]

## God Nodes (most connected - your core abstractions)
1. `INotificationService` - 15 edges
2. `NotificationService` - 14 edges
3. `NotificationController` - 11 edges
4. `Override` - 10 edges
5. `GetMapping` - 8 edges
6. `NotificacionResponse` - 7 edges
7. `DiputadoResponse` - 6 edges
8. `NotificacionResponse` - 6 edges
9. `DiputadoResponse` - 6 edges
10. `NotificacionResponse` - 6 edges

## Surprising Connections (you probably didn't know these)
- `INotificationService` --implements--> `NotificationService`  [EXTRACTED]
  src/main/java/cl/patria/notification_service/service/impl/INotificationService.java → src/main/java/cl/patria/notification_service/service/NotificationService.java

## Import Cycles
- None detected.

## Communities (14 total, 7 thin omitted)

### Community 0 - "Community 0"
Cohesion: 0.29
Nodes (7): NotificationController, GetMapping, PostMapping, DiputadoResponse, List, NotificacionResponse, String

### Community 1 - "Community 1"
Cohesion: 0.29
Nodes (5): NotificationService, DiputadoResponse, List, NotificacionResponse, String

### Community 2 - "Community 2"
Cohesion: 0.45
Nodes (4): INotificationService, Override, DiputadoResponse, List

### Community 3 - "Community 3"
Cohesion: 0.43
Nodes (4): NotificacionRepository, List, Notificacion, String

### Community 4 - "Community 4"
Cohesion: 0.60
Nodes (3): SwaggerConfig, OpenAPI, Bean

### Community 5 - "Community 5"
Cohesion: 0.60
Nodes (3): WebClientConfig, Bean, WebClient

## Knowledge Gaps
- **4 isolated node(s):** `cl.patria:notification_service`, `String`, `Notificacion`, `Integer`
  These have ≤1 connection - possible missing edges or undocumented components.
- **7 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NotificationService` connect `Community 1` to `Community 0`, `Community 2`, `Community 7`?**
  _High betweenness centrality (0.356) - this node is a cross-community bridge._
- **Why does `INotificationService` connect `Community 2` to `Community 8`, `Community 1`, `Community 6`, `Community 7`?**
  _High betweenness centrality (0.247) - this node is a cross-community bridge._
- **What connects `cl.patria:notification_service`, `String`, `Notificacion` to the rest of the system?**
  _4 weakly-connected nodes found - possible documentation gaps or missing edges._