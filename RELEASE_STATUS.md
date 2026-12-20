# Release checklist — 0.3.0

- [x] Kotlin/Compose Android project structure
- [x] Room entities and DAOs for core records
- [x] Hardware step-counter sensor integration with day baseline handling
- [x] Basic local activity history and exercise-template CRUD
- [x] Pace/duration helper
- [x] GPS foreground-service declaration and in-memory distance filtering helper (not wired to location updates)
- [x] GitHub Actions workflow for debug APK artifact
- [x] Russian user instructions
- [ ] Official Gradle Wrapper binary/scripts
- [ ] Compile and unit/instrumented tests
- [ ] GPS permission flow, location updates, pause/resume/finish timer and persisted session recovery
- [ ] Full exercise set/repetition logging and editing
- [ ] Program editor, weekday schedule and completion tracking
- [ ] Multiple reminders, exact-alarm fallback, boot rescheduling
- [ ] Full history detail/delete flows for all record types
- [ ] Real statistics aggregations and personal records
- [ ] Transaction-safe complete JSON export/import through Storage Access Framework
- [ ] Room migrations and migration tests
- [ ] Redmi Note 13 / Android 15 / HyperOS device validation

Do not label this archive a completed release until every unchecked item is implemented and tested.
