#!/usr/bin/env bash
# Run on the Fedora machine that signed the previous Readrops OLED release.
# Usage: bash finish-oled-release.sh v2.1.1-oled.5 [path/to/keystore]
set -euo pipefail
umask 077
repo=pflavio/Readrops
workflow=oled-release.yml
asset=Readrops-OLED.apk
signer=5f8daa77a8edb8ef6a822114c577a4d185f3aa99d8c5bbf3329a1209ad9f61be
die() { echo "$*" >&2; exit 1; }
tag=${1:-}
[[ $tag =~ ^v[0-9]+\.[0-9]+\.[0-9]+-oled\.[0-9]+$ && $# -le 2 ]] || die "Usage: bash $0 vX.Y.Z-oled.N [keystore]"
# Force the same GitHub host for API and CLI commands regardless of current checkout.
export GH_HOST=github.com
current_head() { gh api "repos/$repo/git/ref/heads/develop" --jq '.object.sha'; }
draft_info() {
    gh api --paginate "repos/$repo/releases?per_page=100" --jq ".[] | select(.tag_name == \"$tag\" and .draft) | [.id,.target_commitish,(.assets | length)] | @tsv"
}
info=$(draft_info)
[[ -n $info && $info != *$'\n'* ]] || die "No unique draft for $tag. Check the OLED release workflow and gh authentication."
read -r id sha assets <<< "$info"
[[ $sha =~ ^[0-9a-f]{40}$ && $(current_head) == "$sha" ]] || die 'Draft target differs from develop. Check the candidate before signing.'
[[ $assets == 0 ]] || die 'Draft already has an asset. No file was overwritten. Use the existing release verification workflow.'
run=$(gh api "repos/$repo/actions/artifacts?name=oled-local-signing&per_page=100" --jq "[.artifacts[] | select(.name == \"oled-local-signing\" and .expired == false and .workflow_run.head_sha == \"$sha\" and .workflow_run.head_branch == \"develop\")] | sort_by(.id) | last | .workflow_run.id // empty")
[[ $run =~ ^[0-9]+$ ]] || die "No current signing artifact for $sha. Check the build/retention before continuing."
identity=$(gh api "repos/$repo/actions/runs/$run" --jq '[.path,.head_sha,.head_branch,.conclusion] | join("|")')
[[ $identity == ".github/workflows/$workflow|$sha|develop|success" ]] || die 'Artifact did not come from the successful release workflow at the draft commit.'

# Compare public certificate fingerprints locally. Only the matching APK leaves this computer.
cert() { keytool -exportcert -alias androiddebugkey -storepass android -keystore "$1" 2>/dev/null | sha256sum | cut -d' ' -f1; }
key=${2:-}
if [[ -z $key ]]; then
    # Standard debug key first. Also look for the OLED backup if it was saved under a custom name.
    if [[ -f $HOME/.android/debug.keystore && $(cert "$HOME/.android/debug.keystore") == "$signer" ]]; then
        key=$HOME/.android/debug.keystore
    else
        while IFS= read -r -d '' candidate; do
            if [[ $(cert "$candidate") == "$signer" ]]; then key=$candidate; break; fi
        done < <(find "$HOME" -xdev \( -name .cache -o -name .gradle -o -name node_modules -o -name .git \) -prune -o -type f -ipath '*readrops*' \( -iname '*.jks' -o -iname '*.keystore' -o -iname '*.p12' \) -print0 2>/dev/null)
    fi
fi
[[ -f $key && $(cert "$key") == "$signer" ]] || die 'Matching OLED signing key not found. Pass the path to the original key as the second argument.'

tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
printf 'Signing %s from commit %s (workflow run %s).\n' "$tag" "$sha" "$run"
gh run download "$run" -R "$repo" -n oled-local-signing -D "$tmp"
[[ -f $tmp/to-sign.apk && -f $tmp/apksigner.jar ]] || die 'Signing inputs are incomplete.'
# Prefer the local Android SDK tool; the official release job also bundles the SDK signer.
if command -v apksigner >/dev/null; then tool=(apksigner); else tool=(java -jar "$tmp/apksigner.jar"); fi
"${tool[@]}" sign --ks "$key" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out "$tmp/$asset" "$tmp/to-sign.apk"
actual=$("${tool[@]}" verify --print-certs "$tmp/$asset" | sed -nE 's/^Signer #[0-9]+ certificate SHA-256 digest: ([[:xdigit:]]{64})$/\1/p')
[[ $actual == "$signer" ]] || die 'Signed APK certificate does not match the installed app.'
[[ $(current_head) == "$sha" && $(draft_info) == "$info" ]] || die 'Branch or draft changed during signing. Nothing was uploaded.'
gh release upload "$tag" "$tmp/$asset" -R "$repo"
gh workflow run "$workflow" --ref develop -R "$repo"
printf 'Signed APK attached. The release will become public after its in-place upgrade check passes.\nhttps://github.com/%s/actions/workflows/%s\n' "$repo" "$workflow"
