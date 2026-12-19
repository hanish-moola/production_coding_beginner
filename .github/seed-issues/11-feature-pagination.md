title: FEATURE: Paginate GET /api/transfers
labels: enhancement
---
## Problem
`GET /api/transfers` returns only the latest 50 rows, and there's no way to see older ones.

## Proposed behaviour
`GET /api/transfers?page=0&size=20`, plus optional `?status=FAILED` filtering.

## Acceptance criteria
- [ ] Sensible defaults and a maximum page size
- [ ] Integration test covering two pages
