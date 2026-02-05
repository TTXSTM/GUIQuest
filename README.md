# Quests Plugin (Trial Task)

Paper 1.21.8 quests plugin with MongoDB async persistence, paginated GUI, and PlaceholderAPI integration.

## Commands
1. `/quests` - Opens the quests GUI.
1. `/questadmin setprogress <player> <id> <value>`
1. `/questadmin reset <player> <id>`
1. `/questadmin reload`

## Placeholders
Internal GUI placeholders:
1. `%progress%`
1. `%required%`
1. `%percentage%` (progress bar, e.g. `■■■■■□□□□□`)
1. `%status%` (`Completed`, `In Progress`, `Locked`)

PlaceholderAPI expansion (identifier: `quests`):
1. `%quests_completed_total%`
1. `%quests_progress_<id>%` (also supports `%quests_progress<id>%` where the param is `progress<id>`)

PlaceholderAPI expansion (identifier: `questsprogress`):
1. `%questsprogress<id>%`

## Assumptions
1. `RUNNING` increments by block-to-block distance (whole blocks).
1. `EXPLORING` increments when a player enters a new biome; target is the biome enum name (e.g., `PLAINS`).
