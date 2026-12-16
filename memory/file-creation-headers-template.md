FILE: file-creation-headers-template.md
DATE: 12-04-2026
CREATED BY: Scout
PROJECT: The Weaver Engine v4.0.1 / File Creation Headers
VERSION: 1.0.2
================================================================================

Description:
The template for file creation headers. Copy the header that fits your file,
fill in the blanks, and follow the naming rules below. For all users and
AI agents.

================================================================================

# File Creation Headers Template

## How to use this file

1. Pick the header that fits the file you are creating.
2. Copy it to the top of your file.
3. Fill in each line. The FILE line must name your file exactly.
4. Follow the naming rules below.

## Regular File Header

Use this for a document, a rule, a template, or any other regular file.

```
FILE: <filename and extension>
DATE: MM-DD-YYYY
CREATED BY: <AI-agent or author name>
PROJECT: <Project Name>
VERSION: <document version>
================================================================================

Description:
<brief description of the file's purpose>

================================================================================
```

## CLI-Project File Header

Use this only for a file that belongs to a command-line tool project. Do not
use it for a regular file.

```
FILE: <filename>
DATE: MM-DD-YYYY
CREATED BY: AI-AGENT-NAME
PROJECT: <Project Name>
VERSION: 1.0.0
================================================================================

Description:
<brief description of file purpose>

Features:
- <feature 1>
- <feature 2>
- <feature 3>

Dependencies:
- <list of dependencies>

Usage:
<usage examples>

================================================================================
```

## Python CLI Script Template

```python
#!/usr/bin/env python3
"""
FILE: <name>.py
DESC: <one-line description>
"""
import argparse, sys, json, os

def main():
    p = argparse.ArgumentParser(prog="<name>", description="<desc>")
    sub = p.add_subparsers(dest="cmd")
    # subcommands...
    args = p.parse_args()
    if not args.cmd: p.print_help(); return
    # dispatch...

if __name__ == "__main__":
    sys.exit(main())
```

## Zsh Wrapper Template

```zsh
# <Project> <Name> — zsh wrapper
# source this file or add to .zshrc:
#   source ~/PROJECT_DIR/<name>.zsh

_<PROJECT>_DIR="${0:A:h}"
_<PROJECT>_PY="$_<PROJECT>_DIR/<name>.py"

<name>() {
    if [[ $# -eq 0 ]]; then
        python3 "$_<PROJECT>_PY" --help
        return
    fi
    python3 "$_<PROJECT>_PY" "$@"
}

compdef _<name> <name>
```

## Session Record Template

```
FILE: <PROJECT>_SESSION_RECORD.md
DATE: MM-DD-YYYY
CREATED BY: <AI-agent or author name>
PROJECT: <Project Name>
VERSION: 1.0.0
================================================================================

SESSION TRIGGER
  "<what admin asked>"

================================================================================

DELIVERABLES

  <module/feature 1>
    FILE:   <path>
    DESC:   <description>
    CLI:    <command>

================================================================================

VERIFICATION

  $ <command to test>
  → <expected result>

================================================================================

NEXT AGENT RESUME CUE

  Done:
    ✓ <completed item 1>
    ✓ <completed item 2>
  Next:
    - <next task 1>
    - <next task 2>
  Files: <list of file paths>

================================================================================

Note: if a project has more than one session record, tell them apart by
topic in the filename (e.g. <PROJECT>_SESSION_RECORD_<topic>.md) — never by
date. The date in the header says when the session happened.
```

## Naming rules

- Lowercase file names. No capital letters.
- No date in the file name. The date lives in the header.
- Version: MAJOR.MINOR.PATCH. MAJOR for rewrites, MINOR for new features,
  PATCH for fixes. Session records and config files are not versioned; the
  date in their header is their version.

## Do not hardcode

Do not write file paths, model names, user names, machine names, port
numbers, or platform commands in a file. Those values come from an
environment variable, a config file, a command-line argument, or platform
detection — in that order.
