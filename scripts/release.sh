#!/usr/bin/env bash
# Cut a release of the INFIY Edition.
#
# The APK is built on GitHub's runners by .github/workflows/release.yml, which
# installs JDK 21, platform 37, build-tools 37.0.0, NDK 27.2.12479018 and CMake
# 3.22.1, reuses the Gradle build cache, verifies the package, label, ABIs,
# signing certificate and sha256 in the log, and publishes the GitHub release
# itself when a v* tag is pushed. Nothing is built on this machine.
#
# Usage:
#   scripts/release.sh 4.5-cached-downloads
#
# The version must already be in app/build.gradle.kts as both versionName and a
# bumped versionCode; this script refuses to tag a mismatch so the APK and the
# tag can never disagree.
set -euo pipefail

cd "$(dirname "$0")/.."

VERSION="${1:-}"
if [[ -z "$VERSION" ]]; then
  echo "usage: scripts/release.sh <version>   e.g. scripts/release.sh 4.5-cached-downloads" >&2
  exit 2
fi
TAG="v$VERSION"

if [[ -n "$(git status --porcelain)" ]]; then
  echo "working tree is dirty; commit the release first" >&2
  exit 1
fi

if ! grep -q "versionName = \"$VERSION\"" app/build.gradle.kts; then
  echo "app/build.gradle.kts does not declare versionName = \"$VERSION\"" >&2
  exit 1
fi

BRANCH=$(git rev-parse --abbrev-ref HEAD)
if [[ "$BRANCH" != "perf/no-lag-network" ]]; then
  echo "warning: releasing from '$BRANCH', not perf/no-lag-network" >&2
fi

git tag -a "$TAG" -m "Android Harness INFIY Edition $VERSION"
git push origin "$TAG"

echo
echo "pushed $TAG — the workflow builds and publishes it."
echo "watch:"
echo "  GH_TOKEN=\$GITHUB_TOKEN gh run watch --repo INFIYCOOL/AndroidHarness-INFIY-edition \\"
echo "    \$(GH_TOKEN=\$GITHUB_TOKEN gh run list --repo INFIYCOOL/AndroidHarness-INFIY-edition \\"
echo "      --workflow release.yml --limit 1 --json databaseId --jq '.[0].databaseId')"
