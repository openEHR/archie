# Moving CI to GitHub Actions

## Local check

Run the [CI workflow](../.github/workflows/ci.yml) commands on Linux with JDK 17.

```sh
./gradlew clean build
./gradlew jacocoRootReport
test -s build/reports/jacoco/jacocoRootReport/jacocoRootReport.xml
```

## Maintainer cutover and hosted checks

1. Copy the repository upload token from Semaphore’s `Archie codecov token` secret
   into the GitHub Actions repository secret `CODECOV_TOKEN`. Add it under the
   same name to Dependabot secrets for dependency PRs. Keep the Semaphore project
   available until the checks below pass.
2. On the migration PR, confirm that GitHub Actions reports **Java 17** under
   **CI**. Check the upload log and verify that Codecov reports `codecov/patch`
   and `codecov/project` against the PR commit. A green build alone doesn't
   confirm that Codecov received the report.
3. Before queuing the migration PR, update the rules protecting `master` in one
   change. Select **Java 17** from GitHub Actions as the only required status
   check. Remove `ci/semaphoreci/push: Java` and `ci/semaphoreci/pr: Java`.
   Keep the merge queue and review requirements enabled. This PR removes the
   Semaphore configuration, so waiting for those checks can block the cutover.
4. Queue the PR and verify that **Java 17** runs on the merge group SHA.
   The queue builds and verifies the report but skips the upload. After merge,
   verify that the `master` push runs **Java 17** and Codecov receives the
   report for the new base commit.
5. Use a public fork PR with a change to covered code. Verify **Java 17**, a
   tokenless upload and both Codecov statuses against the new base. Approve and
   queue it normally. Confirm that the same check passes on the merge group
   and the PR merges without a temporary branch or further rule changes.
6. Once these checks pass, retire the Archie project in Semaphore, disconnect
   its repository integration and remove the old secret if no other project uses it.
