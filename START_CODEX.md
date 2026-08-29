# Start Here — Safe Codex Handoff

1. Extract/open this repository folder in Codex.
2. Select **GPT-5.6 Sol** and **Ultra** mode.
3. Keep Codex scoped to this repository/workspace.
4. Paste the instruction below.

```text
Read CODEX_KICKOFF.md in full and treat it as the controlling task specification. Implement the project end-to-end inside this repository, but obey the strict computer-use boundary: do not control my mouse or keyboard, do not open or operate any GUI, browser, launcher, Minecraft client, or persistent server, do not close my applications, and do not make system-wide changes. You may use bounded noninteractive terminal commands for editing, research, compilation, static checks, and packaging. Leave the final full build, client launch, world creation, and gameplay test for me. Finish by creating the build/export scripts and MANUAL_TEST_HANDOFF.md, then stop at the human test gate. Publish the GitHub repository and Pages site only through already-authenticated noninteractive terminal commands; otherwise leave a safe publication script for me.
```

Codex should finish with a build-ready candidate and tell you the exact first command to run. It must not launch Minecraft or take control of the desktop.
