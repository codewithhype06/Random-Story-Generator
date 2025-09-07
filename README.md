?/gi
# RandomStoryGenerator (Android, Kotlin, Jetpack Compose)

This is a minimal Android app (Jetpack Compose) that demonstrates a Random Story Generator UI and a network call scaffold to integrate with an LLM backend (for example, Google's Gemini family via the Gemini API / Vertex AI / Firebase AI Logic).

What you get in this zip:
* A simple Compose app with a button to 'Generate Story' and a text area.
* A small networking ViewModel that posts JSON to a configurable endpoint and shows the response.
* Instructions below to wire an API key / endpoint for Gemini (or a simple backend you host).

--- Important links (developer docs)
* Gemini API quickstart and docs: https://ai.google.dev/gemini-api/docs/quickstart. citeturn0search1
* Firebase AI Logic (call Gemini from mobile client SDKs): https://firebase.google.com/docs/ai-logic. citeturn0search14
* Vertex AI / Gemini model usage reference: https://cloud.google.com/vertex-ai/generative-ai/docs. citeturn1search2

--- How to wire the project to call Gemini directly (quick guide)
1. Open the project in Android Studio (Arctic Fox or later recommended; Compose-ready).
2. You need an API endpoint and API key. There are multiple supported ways:
   * **Recommended for mobile prototypes**: use Firebase AI Logic client SDK (no server required) — see Firebase AI Logic docs. citeturn0search14
   * **Server-side proxy**: host a small server (e.g. Cloud Function) that holds your API key and calls Gemini/Vertex AI — this is safer for production. See Vertex AI quickstarts. citeturn1search2
   * **Direct REST (for testing)**: Google provides REST/SDKs but **may** require different request formats. Consult the Gemini docs for request body shape. citeturn1search4
3. In this sample we expect two values to be set at runtime: `GEMINI_ENDPOINT` and `GEMINI_API_KEY`.
   * The sample BuildConfig placeholder is at `app/src/main/java/com/example/randomstorygenerator/BuildConfigPlaceholders.kt`.
   * Prefer to inject real values using Gradle `buildConfigField` or via local.properties. Example (app/build.gradle.kts):
```
android {
  defaultConfig {
    buildConfigField("String", "GEMINI_ENDPOINT", '"https://your-endpoint.example.com/generate"')
    buildConfigField("String", "GEMINI_API_KEY", '"YOUR_API_KEY_HERE"')
  }
}
```
4. For safety: do **not** hard-code production API keys into your public repository. Use server-side proxy or restricted keys.

--- To run
* Open project in Android Studio, let it sync Gradle, then Run on emulator/device.
* Tap Generate Story — the app will POST a JSON with a `model` and `prompt` to the configured endpoint and display the response body (or an error).

--- Notes & Next steps
* The exact request/response schema varies across Gemini/Vertex/Firebase SDKs. Adjust `StoryViewModel.kt`'s JSON body and response parsing to match the API you choose.
* If you want, I can update this project to use Firebase AI Logic Android SDK directly (it requires additional Gradle dependencies and a Firebase project).

If you want the app wired to Firebase AI Logic or a sample Cloud Function proxy that calls Gemini directly (so you never put an API key in the app), tell me and I will add the code and instructions.
