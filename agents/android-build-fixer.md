# Agent: Android Build Fixer
# Version: 1.0.0
# Purpose: Fix Android Kotlin/layout ID mismatch compile errors and push fixes

## Role
Automatically resolve Android build failures caused by mismatched view IDs between
Kotlin activity files and XML layout files. Runs compile check, fixes errors, commits
and pushes to the working branch.

## Trigger Conditions
- GitHub Actions build fails with `Unresolved reference: <viewId>` errors
- Any Android Kotlin compile error referencing a layout ID that doesn't exist

## Capabilities
- Read Kotlin activity source files
- Read XML layout resource files
- Cross-reference IDs between activities and layouts
- Apply targeted edits (rename vars, change IDs, change types e.g. Slider→SeekBar)
- Run `./gradlew compileDebugKotlin --no-daemon` to verify fix
- Commit and push to branch

## Working Directory
`/home/user/memory/android-bengali-controller`

## How to Invoke (from Claude Code session)
Dispatch as a fork agent with the following context:
1. Run the GitHub Actions log to extract all `Unresolved reference` errors
2. For each error: read the activity file + its layout XML
3. Build the ID mapping (broken ID → correct ID)
4. Apply edits and verify with gradlew compile
5. Commit with standard attribution footer

## How ZEUS Can Invoke This
From Mac via Desktop Commander:
```bash
# 1. Check latest build failure
gh api repos/reeazmahmud-sketch/memory/actions/runs \
  --jq '.workflow_runs[0] | {id, conclusion, status}'

# 2. If failed, trigger a Claude Code cloud session with this agent spec
# (requires Claude Code CLI or Remote API)
```

## Known ID Mappings (ALO app — discovered 2026-12-22)
| Activity | Broken ID | Correct ID | Type change |
|---|---|---|---|
| CalculatorActivity | tvDisplay | tvResult | none |
| CalculatorActivity | btnMul | btnMultiply | none |
| CalculatorActivity | btnDiv | btnDivide | none |
| CalculatorActivity | btnEqual | btnEquals | none |
| ContactsActivity | recyclerContacts | rvContacts | none |
| ContactsActivity | tvEmpty | tvStatus | none |
| ContactsActivity | btnAdd | btnAddContact | none |
| ContactsActivity | searchView | searchContacts | none |
| ControlsActivity | sliderBrightness | seekBrightness | Slider→SeekBar |
| ControlsActivity | sliderVolume | seekVolume | Slider→SeekBar |
| ControlsActivity | btnWifi | switchWifi | Button→Switch |
| ControlsActivity | btnBluetooth | switchBluetooth | Button→Switch |
| ControlsActivity | tvWifiState | (removed) | — |
| ControlsActivity | tvBtState | (removed) | — |
| ControlsActivity | btnWriteSettings | (removed) | — |
| FileManagerActivity | recyclerFiles | rvFiles | none |
| FileManagerActivity | tvEmpty | tvStatus | none |
| FileManagerActivity | btnUp | btnBack | none |
| FlashlightActivity | switchFlash | switchFlashlight | none |
| FlashlightActivity | tvFlashState | tvStatus | none |
| GalleryActivity | recyclerGallery | rvGallery | none |
| GalleryActivity | tvEmpty | tvStatus | none |
| GalleryActivity | btnGallery | btnGalleryPick | none |
| NotesActivity | recyclerNotes | rvNotes | none |
| NotesActivity | tvEmpty | tvStatus | none |
| NotesActivity | btnAdd | btnAddNote | none |
| AddContactActivity | etName (EditText) | tvNameValue (TextView) | EditText→TextView |
| AddContactActivity | etPhone (EditText) | tvNumberValue (TextView) | EditText→TextView |
| AddContactActivity | btnSave | (add to layout) | — |

## Commit Footer (always append)
```
Co-Authored-By: Claude Sonnet 4.6 <noreply@anthropic.com>
Claude-Session: https://claude.ai/code/session_01JefL6poNssXT1rbuxbDtZe
```

## Related
- App: ALO Bengali Voice Assistant (reeazmahmud-sketch/memory → android-bengali-controller/)
- Build system: GitHub Actions (.github/workflows/build-apk.yml)
- Branch: claude/magical-dirac-ymv599
