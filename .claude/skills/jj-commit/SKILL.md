---
name: jj-commit
description: Commit the current working-copy change with Jujutsu (jj) in this colocated repo.
disable-model-invocation: true
argument-hint: "[optional message]"
---

# Commit with jj

This repo is jj-colocated: git HEAD is detached, and `git commit` is the wrong tool.

1. Run `jj st` and `jj diff --stat`. Make sure every new file you expect is listed, especially
   screenshot reference PNGs: jj leaves files over `snapshot.max-new-file-size` untracked with only a warning.
   Other sessions may share this working copy, so check `jj log -r ::@ -n 5` for changes you didn't make.
2. Write a short message in the repo's style (see `jj log`), or use `$ARGUMENTS` if given.
   End it with the attribution line from the session's instructions, if there is one.
3. `jj describe -m "<message>"`, then `jj new` to start a fresh empty change.
4. Don't push. If asked to, use `jj git push` and confirm with the user first.
