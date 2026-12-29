# GitHub

How to open and update a pull request from the command line.

## Before starting

```bash
gh auth status
gh repo view --json viewerPermission,visibility
gh pr create --help | grep -- --attach
```

- The account needs permission to write. `READ` is not enough to attach a file.
- If the last command shows nothing, this version of `gh` cannot attach files. Ask the
  requester to update it.

## Images and videos

`--attach` sends a file and changes its path in the text to a link. It works in
`gh pr create`, `gh pr edit` and `gh pr comment`.

- Write the path in the description as an image: `![What it shows](C-1-home.png)`. The
  path starts from the folder where the description is.
- A video goes alone in its paragraph, as `![](C-2-check.mp4)`. If not, it becomes only a
  link.
- A file that is not in the text goes to the end of it.
- Use PNG, JPG or GIF for images and MP4 (H.264), MOV or WebM for videos, up to 10 MB each.
- In a public repository, anyone with the link can see the file, even without an account.
  Do not count on deleting it later.

## Opening

```bash
gh pr create --base develop --head feature/05-home --title "05: Home and completed day" \
  --body-file .evidence/05-home/pull-request.md \
  --attach .evidence/05-home/C-1-home.png --attach .evidence/05-home/C-2-check.mp4
```

If a file fails, the pull request is still opened and the command ends with an error. Look
at it before trying again, so that a second one is not created.

## Checks on GitHub

`.github/workflows/checks.yml` runs on each pull request, with the same command as on the
computer: format, unit tests and build. It does not run the tests that need an emulator.
When it fails, the reports are kept in the run for some days:

```bash
gh run view RUN --log-failed
gh run download RUN --name reports --dir .evidence/reports
```

## After opening

```bash
gh pr view NUMBER --json url,state,body,mergeable,comments,reviews
gh pr checks NUMBER
gh pr edit NUMBER --body-file FILE --attach IMAGE
```

- The text with the links is the one on GitHub. Get it with `gh pr view` before changing
  it: the local file still has the paths, and would send everything again.
- `gh pr view` does not bring the comments made on a line of the code. Get them with
  `gh api repos/{owner}/{repo}/pulls/NUMBER/comments`.
