# Contributing to Bloom

Thanks for helping. This page is short on purpose. If something here is unclear, that is a bug in this page: open an issue.

## Before you start

- **Bugs and small fixes:** open a pull request directly.
- **New features or big changes:** open an issue first and wait for a reply, so you don't spend days on something that doesn't fit. Bloom's API is not stable yet, so some changes will be declined.
- **Security problems:** do not open a public issue. See [SECURITY.md](SECURITY.md).

## Set up

You need **JDK 25** (some modules build with different java versions, check each module). Then:

```
git clone https://github.com/restonic4/Bloom.git
cd Bloom
./gradlew build
```

## Make a change

1. Branch from `master`. Name it `type/short-description`, in lower case with hyphens:
   `fix/swapchain-resize-crash`, `feat/audio-module`, `docs/contributing-typo`.
   Types: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`.
2. Keep each commit to one logical change. If the message needs "and", it is probably two commits.
3. Run `./gradlew test` and make sure it passes. There is no automatic CI: tests run on your machine, and the maintainers run them again before merging.
4. Open a pull request against `master` and fill in the template.

### Types
- **feat**: new behaviour that users can see or use. This could be a new module, a new public method or a new option. Example: feat/audio-module.
- **fix**: something that was wrong now works. If it had a bug report, link it. Example: fix/swapchain-resize-crash.
- **docs**: changes to documentation only, such as the README, Javadoc, guides and templates. No code behaviour changes. Example: docs/contributing-typo.
- **refactor**: a change to the code's structure with no change in behaviour, such as renaming, splitting a class, removing duplication, etc. If a test would have to change, it's probably not a refactor. Example: refactor/split-scene-resources.
- **test**: adding or fixing tests only, with no change to the code under test. Example: test/deferred-disposer-ordering.
- **chore**: upkeep that isn't code behaviour, such as dependency bumps, build scripts, .gitignore and tooling. This is the "everything else" type. Example: chore/bump-lwjgl.

## Commit messages

One line, imperative mood, no trailing period, 72 characters or fewer:

```
Fix swapchain recreation when the window is minimized
```

Add a body only when the reason is not obvious from the diff. Explain why, not what. No prefixes like `fix:` are needed; the branch name already carries the type.

## Pull requests

- The title follows the same rules as a commit message.
- One pull request does one thing. Unrelated cleanups go in their own pull request.
- Say what changed and why, and how you tested it. Screenshots help for anything visual.
- Add or update tests when behaviour changes.
- A new dependency needs a reason in the description: what it does, why the code can't do without it, its license. Pull requests that add dependencies without one are sent back.
- Don't force-push after a review has started. Add commits instead; it keeps the discussion readable.
- Every pull request needs the approval of a maintainer. An automated first pass may comment and add labels; it does not replace a human review.

We merge with a merge commit, so your individual commits stay in the history. Please make them worth keeping.

## Code

- Match the style of the file you are editing.
- Public API gets Javadoc.
- No generated files, build output or IDE settings in a commit.
- Never commit secrets, keys or tokens. If you did by mistake, tell us right away, and rotate your tokens.

## AI assistance

AI tools may be used for code and tests, with two rules.

1. **Disclose it in the pull request.** Say that AI helped, how much, and what it produced (code, tests, documentation). A couple of sentences is enough. It does not need to be in every commit message.
2. **No AI-generated assets.** Images, sounds, music, models, fonts and similar files must be made by a person, even as temporary placeholders. If you need a placeholder, draw it yourself in Paint or GIMP. It is fine if it looks bad: we prefer human-made art, because it is valuable.

You are responsible for everything you submit, so read and understand AI-written code before you open the pull request.

## Reporting bugs

Use the bug template. Include the OS, GPU and driver, Java version, which backend (OpenGL or Vulkan), and the smallest steps that reproduce it. Vulkan validation layer output is very useful.

## License

By contributing you agree that your contribution is licensed under the project's [license](LICENSE.MD).
