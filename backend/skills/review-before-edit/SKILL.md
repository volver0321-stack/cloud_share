---
name: review-before-edit
description: Review existing code before making localized edits. Use this skill for small changes to existing implementation when you should inspect surrounding code first, leave traceable comments near modified sections, and comment out code instead of fully deleting it.
---

# Review Before Edit

## Overview

Use this skill for small, targeted changes to existing code. Inspect the current implementation and nearby related code before editing, then make the smallest change that fits the existing structure and leaves a visible trace for later review.

## Workflow

1. Inspect the target code and nearby related code before changing anything.
2. Check surrounding logic, existing patterns, and likely impact before editing.
3. Apply this skill only to localized edits in existing code.
4. Do not use this skill for full-feature builds, full-file generation, or large rewrites.
5. Keep edits aligned with the existing style and structure unless the user explicitly asks for a different approach.
6. Leave short traceable comments near modified sections so the changed area is easy to find later.
7. When code needs to be removed, comment it out instead of deleting it.

## Notes

Use explicit invocation such as `$review-before-edit` when the user wants this behavior. Prefer short, functional comments that mark the changed area without obscuring the code.
