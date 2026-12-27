# ORBIT

A Godot 4 3D space-flight sandbox prototype.

### Included in this first build
- 3D lunar outpost scene with a distant planet and stars.
- Detailed procedural crew capsule, suited astronaut and utility aircraft.
- EVA oxygen meter, spacewalk toggle and return/refill loop.
- Capsule oxygen-maker toggle.
- Aircraft flight-test animation.
- Android APK export workflow.

Open with Godot 4.4.1 or newer. This is an early prototype; the GitHub Actions workflow attempts an Android debug export and uploads the APK as a workflow artifact if successful.
## ChatGPT Bridge (Godot Editor)

The repository includes an editor plugin at `addons/orbit_chat_bridge/`. It adds an **ORBIT · ChatGPT Bridge** dock. Use **Export project context** to generate `ORBIT_CHAT_CONTEXT.md`, a reviewable snapshot of project scripts and configuration. Review the generated file before sharing it by committing/uploading it to this repository. The bridge does not create a live connection to the ChatGPT Android app and does not upload files automatically.
