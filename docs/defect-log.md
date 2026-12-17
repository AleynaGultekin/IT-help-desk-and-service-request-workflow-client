# Defect Log – Group 9 IT Help Desk

> Owner: Esra Sepik. Every defect found in the product, the tests or the pipeline is recorded here, with its cause, the fix and how we prevent it from coming back. The Week 5 defect analysis uses this table.
>
> Severity: **High** = blocks a release or breaks a main scenario · **Medium** = blocks work (e.g. merging) but no product impact · **Low** = cosmetic or easy workaround.

| ID | Date found | Where / found by | Description | Severity | Root cause | Fix / workaround | Prevention | Status |
|---|---|---|---|---|---|---|---|---|
| DEF-1 | 11 Dec 2026 | CI `build` check, pull_request run for commit `dc325ac` on PR #50 (HD-85); noticed by Esra | `./mvnw -B verify` failed before any test ran: the Maven wrapper could not download the Maven 3.10.2 distribution from `repo.maven.apache.org` (download failed, exit code 1). The PR could not be merged until CI was green. | Medium | Transient network failure while downloading the Maven distribution. CI downloads it on every run, because `setup-java` with `cache: maven` caches only `~/.m2/repository`, not the wrapper distribution in `~/.m2/wrapper`. | Re-ran the failed job; it passed and PR #50 was merged (v0.1). Recurred on 17 Dec 2026 (pull_request run 50007833731 on PR #52, before HD-90 was merged); fixed again by re-run. | Cache `~/.m2/wrapper` in CI so the distribution is downloaded only when `maven-wrapper.properties` changes (HD-90, PR #53). | Closed – prevented by HD-90 (cache restored on the PR #53 re-run) |
