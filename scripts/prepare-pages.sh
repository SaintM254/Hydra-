#!/usr/bin/env bash
set -euo pipefail
: "${GITHUB_REPOSITORY:?Set GITHUB_REPOSITORY to owner/repository}"
: "${GH_TOKEN:?Set GH_TOKEN to a GitHub token with read access to releases}"
root="$(cd "$(dirname "$0")/.." && pwd)"
out="${1:-$root/_site}"
mkdir -p "$out/docs"
cp "$root/index.html" "$root/website.css" "$root/website.js" "$out/"
cp "$root/docs/app mockup.png" "$out/docs/app mockup.png"
cp "$root/docs/app icon.jpeg" "$out/docs/app icon.jpeg"

# A release event can arrive before its APK is attached. Wait rather than
# deploying a broken link. The Pages file always represents GitHub's latest
# non-draft, non-prerelease release, not the rolling test prerelease.
metadata=''
for attempt in 1 2 3 4 5 6 7 8; do
  metadata="$(gh api "repos/$GITHUB_REPOSITORY/releases/latest" 2>/dev/null || true)"
  if printf '%s' "$metadata" | jq -e '[.assets[]? | select(.name | ascii_downcase | endswith(".apk"))] | length == 1' >/dev/null 2>&1; then break; fi
  echo "Waiting for one APK on the latest release (attempt $attempt/8)..."
  sleep 10
done
if ! printf '%s' "$metadata" | jq -e '[.assets[]? | select(.name | ascii_downcase | endswith(".apk"))] | length == 1' >/dev/null; then
  echo 'Expected exactly one APK on the latest published release; refusing to deploy a broken or ambiguous download.' >&2
  exit 1
fi
tag="$(printf '%s' "$metadata" | jq -er '.tag_name')"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
gh release download "$tag" --repo "$GITHUB_REPOSITORY" --pattern '*.apk' --dir "$tmp"
mapfile -d '' files < <(find "$tmp" -maxdepth 1 -type f -iname '*.apk' -print0)
if [ "${#files[@]}" -ne 1 ] || [ ! -s "${files[0]:-}" ]; then
  echo 'The latest release did not contain exactly one nonempty APK.' >&2
  exit 1
fi
cp "${files[0]}" "$out/hydra-plus.apk"
printf '%s' "$metadata" | jq '{version: .tag_name, published_at: .published_at}' > "$out/release.json"
echo "Prepared Pages with released APK $tag."
