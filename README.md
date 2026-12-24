<div align="center">

<img src=".github/assets/icon.svg" alt="Android Harness INFIY Edition" width="128">

# Android Harness INFIY Edition

**An AI coding agent and chat assistant that runs on your Android phone — rebuilt for speed.**

No PC needed. No root needed.

<p>
  <a href="https://github.com/INFIYCOOL/AndroidHarness-INFIY-edition/releases/latest"><img src=".github/assets/download-from-github.png" alt="Download the APK" height="54"></a>
</p>

[![Version](https://img.shields.io/badge/version-4.3--infiye-blue)](https://github.com/INFIYCOOL/AndroidHarness-INFIY-edition/releases/latest)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3ddc84)](https://developer.android.com/about/versions/oreo)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

</div>

## Credits — read this first

**This app is [AndroidHarness](https://github.com/Sanuu7/AndroidHarness), made by [Sanuu7](https://github.com/Sanuu7).** All of the design, the agent engine, the tooling, the providers, the translations and the documentation are his work. Go star the original, and if the app is useful to you, [buy him a coffee](https://buymeacoffee.com/sanuj7) or join the [Discord](https://discord.gg/NdC5K3XeWF).

The **INFIY Edition** is an unofficial rebuild of that project by [INFIYCOOL](https://github.com/INFIYCOOL). It is the same app with a performance pass over the network stack, the Kotlin/Compose compilation, the native compute kernels and the UI threading, plus a new launcher name. It is not affiliated with, endorsed by, or supported by Sanuu7 — please report INFIY-specific problems here, and upstream problems upstream.

Licensed under the MIT License, as the original is. Copyright for the original work remains with its author.

## What the INFIY Edition changes

**4.2 — network and startup**

- One process-wide OkHttp core instead of a separate client (and connection pool) per feature, so HTTP/2 connections are actually reused between requests.
- Larger, longer-lived connection pool, HTTP/2 with HTTP/1.1 fallback, and connection-failure retry on by default.
- Per-token disk tracing removed from the streaming hot path.
- Baseline profile installed with the APK, so the launcher, chat surface and first request are compiled ahead of time instead of JIT-compiled on every cold start.

**4.3 — compiler, native code and threading**

- Native code (llama.cpp, ggml, KleidiAI) now builds with `-O3 -DNDEBUG` and is link-stripped. Android's Gradle plugin was silently using `-O2` plus full debug info.
- R8 full mode with `-allowaccessmodification`, dex packed for startup, Compose compiler no longer emitting source information, coroutine debug probes and tooling metadata dropped from the APK.
- `onResume` no longer blocks the main thread on a settings read for the biometric lock timeout.
- Model catalog and GitHub tool output reuse cached `Json` instances.
- The root service re-binds within 10 seconds of a transient failure instead of 60.
- Launcher label is **Android Harness INFIY Edition** in every language.

Everything else — features, settings, providers, tools, storage format — is unchanged.

## Install

1. Download `AndroidHarness-4.3-infiye-universal.apk` from [Releases](https://github.com/INFIYCOOL/AndroidHarness-INFIY-edition/releases/latest).
2. Open it on the phone and allow installing from that app when Android asks.

The APK contains all four ABIs (arm64-v8a, armeabi-v7a, x86, x86_64), minSdk 26, targetSdk 36.

**Upgrading:** this build installs **over** earlier INFIY builds (`4.2-perf` and newer) without uninstalling — same package name `com.androidharness.app`, same signing key, higher version code. Chats, settings, keys and workspaces are kept.

**Coming from the Play Store or upstream GitHub release?** Uninstall that copy first. It is signed with a different key, and Android refuses an update whose signature differs. Back up first: Settings → Backup & restore.

## GitHub sign-in setup

GitHub's device sign-in cannot start without an OAuth App **Client ID**, and this build ships without one baked in (a Client ID is per-publisher, and none is committed here). Setup takes two minutes, once:

### 1. Create the OAuth App

Open <https://github.com/settings/developers> → **OAuth Apps** → **New OAuth App** (or **Register a new application**) and fill the form exactly like this:

| Field | Value |
| --- | --- |
| **Application name** | `Android Harness INFIY` (anything you will recognize) |
| **Homepage URL** | `https://github.com` |
| **Application description** | optional, anything |
| **Redirect URI** | `https://github.com/login/device` |
| **Allow wildcard matching** (checkbox next to that URI) | **leave unchecked** |
| **Enable Device Flow** | **check it** — required |
| **Expire user access tokens** | leave **checked** (the app refreshes tokens itself) |

Then click **Register application**.

About the two boxes people ask about:

- **Redirect URI** is never used by device flow — the user types a code on github.com and the app polls GitHub directly. GitHub only requires a valid `https://` URL, so `https://github.com/login/device` is the safe filler. Leave any extra URI row empty or delete it.
- **Allow wildcard matching** lets tokens be sent to every subdomain and sub-path of the redirect URI. Device flow never redirects, so it adds nothing and only widens where your tokens could go. Keep it off.

### 2. Copy the Client ID

On the app's page, copy **Client ID** (it looks like `Ov23li…` or `Iv1.…`). It is public — it appears in every authorization URL. Do **not** generate a client secret; this app never uses one.

### 3. Paste it into the app

Settings → **Integrations** → **GitHub** → paste into **OAuth App client ID** → **Save client ID**.

The sign-in button turns on. Tap **Sign in with GitHub**, then enter the code it shows at <https://github.com/login/device>.

### Personal access token instead

If you would rather not create an OAuth App: on the same Settings → GitHub page tap **Use personal access token** and paste a token from <https://github.com/settings/tokens?type=beta> with **Contents: read and write** on the repositories you want, plus **Workflows** access if the agent should edit GitHub Actions files. Fine-grained tokens are recommended; organizations may still need approval or SSO authorization.

### Baking the Client ID into your own build

Put `GITHUB_CLIENT_ID=<your id>` in the git-ignored `local.properties` and build. The value lands in `BuildConfig` and the app then works on a fresh install with no setup step. A Client ID saved in Settings still wins over the compiled-in one.

## First run

1. Grant file access if you want it. All-files access lets the shell and file tools use real paths; without it the app stays in its own folder and asks when a task needs your files.
2. Pick a model: the built-in keyless provider works without an account, add a cloud API key in Settings, or download a GGUF model in Settings → Local models.
3. Optional but recommended for shell work: install [Shizuku](https://github.com/RikkaApps/Shizuku), pair Wireless ADB in Settings → Terminal & device, or install the built-in Linux environment. Rooted devices can enable direct root on the same page.

Then open a workspace and ask for a change, or open Chat for anything that does not need a project. `/doctor` tests every tool family.

## Highlights

- **A real coding agent.** File edits, shell, git, tests, browser control and subagents, with a card for every tool call showing exactly what happened.
- **An assistant everywhere.** Use it as the phone's digital assistant and ask about any screen without leaving the app you are in.
- **Goals that finish the job.** `/goal` keeps the agent working until a separate check agrees the task is done.
- **A real shell.** Shizuku, Wireless ADB, optional root, a Termux-based Linux toolchain or a toybox fallback, behind a shell policy and a secret redactor.
- **Free to start.** The built-in keyless provider needs no sign-up and local GGUF models run offline.
- **Many providers.** Anthropic, Gemini, ChatGPT accounts, any OpenAI-compatible endpoint, and fallback chains that switch models when one fails.
- **Plugins, skills and MCP.** Install from npm, GitHub, marketplaces, archives or a folder, and connect MCP servers over stdio or HTTP.
- **Built for long runs.** Foreground service, resume cards, a saved message queue and optional auto-continue.
- **Safe by default.** The agent stays inside the workspace, sensitive actions ask first, and every change can be reviewed as a diff and undone.
- **21 languages**, switchable at any time without a restart.

The complete feature reference is in [FEATURES.md](FEATURES.md).

## Shell access

Commands run in the strongest environment the device allows.

| Command target | Runs as | Environment |
| --- | --- | --- |
| Privileged commands | shell uid via Shizuku | system access, like `adb shell` |
| Privileged commands, no Shizuku | shell uid (2000) via Wireless ADB | system access, like `adb shell` |
| Explicit root requests | UID 0 via the verified root service | full device access, when root is enabled |
| Workspace commands | app uid | Linux toolchain with bash, git, python and node |
| Fallback | app uid | toybox sh when nothing else is installed |

Root is optional and opt-in. When a root service is live it is preferred over Shizuku and over Device Owner, and it now re-binds within ten seconds of a dropped grant instead of waiting a minute.

## Build from source

Requirements: **JDK 21**, Android SDK with **platform 37**, **build-tools 37.0.0**, **NDK 27.2.12479018** and **CMake 3.22.1**.

```bash
export JAVA_HOME=/path/to/jdk-21
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

Notes for this fork:

- The native build needs `glslc`, which ships inside the NDK. `app/build.gradle.kts` passes `-DHOST_GLSLC=<ndk>/shader-tools/<host>/glslc` automatically; without it CMake's `find_program(HOST_GLSLC ... REQUIRED)` aborts the configure.
- Release builds are signed with the keystore in `signing-keys/`. Replace it with your own for a public build — and keep it, because Android will not install an update signed with a different key.
- Release native code is compiled with `-O3 -DNDEBUG` and link-stripped via the `CMAKE_*_FLAGS_RELWITHDEBINFO` overrides in `app/build.gradle.kts`.
- `lint { checkReleaseBuilds = false }` is set because AGP 9's `lintVitalAnalyzeRelease` crashes on one of the Kotlin sources; run `./gradlew :app:lintDebug` for lint.
- Unit tests: `./gradlew :app:testDebugUnitTest`.

A full `:app:assembleRelease` takes roughly 20 minutes on a cold machine because four ABIs of llama.cpp are compiled.

## Troubleshooting

**GitHub says sign-in is not available.** The build has no Client ID. Do the three steps in [GitHub sign-in setup](#github-sign-in-setup), or use a personal access token.

**GitHub says `device_flow_disabled`.** Tick **Enable Device Flow** on the OAuth App page and save.

**Sign-in code expired.** Codes last about 15 minutes. Tap sign-in again for a fresh one.

**Android refuses to install the APK.** An older copy signed with a different key is installed (the Play Store build, or upstream's release). Uninstall it, back up first.

**Root is not used even though the phone is rooted.** Grant root once in Settings → Terminal & device, then check the tier shown there. Root is only used when a root service is bound; Shizuku or Wireless ADB is used otherwise.

**Local model is slow.** Check that the model fits in RAM and that GPU acceleration is enabled in Settings → Local models. The INFIY build compiles the kernels at `-O3`, so a slow model is usually a model-too-big problem, not a build problem.

**A push fails.** Open the automation's history for the real cause: wrong workspace, missing git, an SSH remote, missing token permissions, newer commits on the remote, or branch protection.

## Documentation

- [FEATURES.md](FEATURES.md) — complete feature reference
- [Configuration guide](docs/configuration/README.md) and [JSON Schema](docs/harness.schema.json) for `harness.json`
- [Plugin guide](docs/configuration/plugin-manager.md)
- [Upstream repo wiki](https://github.com/Sanuu7/AndroidHarness/tree/main/repowiki) — architecture of the agent engine, tools, providers, MCP and workspaces
- [CHANGELOG.md](CHANGELOG.md), [PRIVACY.md](PRIVACY.md), [SECURITY.md](SECURITY.md)

## Credits and acknowledgements

- **[Sanuu7](https://github.com/Sanuu7) — creator of [AndroidHarness](https://github.com/Sanuu7/AndroidHarness)**, the app this edition is built from. Design, code and documentation are his.
- [INFIYCOOL](https://github.com/INFIYCOOL) — the INFIY Edition performance pass, rename and release packaging.

AndroidHarness in turn takes ideas and design inspiration from:
[Hermes Agent](https://github.com/NousResearch/hermes-agent),
[Aider](https://github.com/Aider-AI/aider),
[pi (ohmypi)](https://github.com/earendil-works/pi),
[OpenCode](https://github.com/anomalyco/opencode),
[Claude Code](https://github.com/anthropics),
[Roo Code](https://github.com/RooCodeInc/Roo-Code),
[Cline](https://github.com/cline/cline),
[browser-use](https://github.com/browser-use/browser-use),
[Termux](https://github.com/termux),
[Shizuku](https://github.com/RikkaApps/Shizuku),
[CodeGraph](https://github.com/colbymchenry/codegraph),
[Caveman](https://github.com/JuliusBrussee/caveman),
[llama.cpp](https://github.com/ggerganov/llama.cpp),
[sora-editor](https://github.com/Rosemoe/sora-editor) and
[Eruda](https://github.com/liriliri/eruda).

## License

MIT, as the original. See [LICENSE](LICENSE). Original copyright belongs to the AndroidHarness author.
