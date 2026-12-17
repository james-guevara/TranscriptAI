# Transcript AI Files

This fork of [TranscriptAI](https://github.com/1abhishekpandey/TranscriptAI) installs separately as `com.abhishek.transcriptai.files`. It has its own preferences and prompts.

## Podcast transcripts

- **Share → Share as .txt** opens Android’s chooser with a UTF-8 transcript. **Save as .txt** opens the system file picker. Both include the title when available, a YouTube link and the transcript in the selected timestamp format. Both omit the AI prompt.
- **Auto-forward from YouTube** and the direct AI buttons attach a file when the combined text exceeds 16,000 UTF-16 code units. Shorter messages use the original text route. The selected prompt travels separately with the file. A prompt over the limit goes inside the file.
- Some apps only accept one part of a share. Check that the file appears before sending. If it is missing, go back to the transcript, save the file and attach it directly in your chat.
- Shared files use temporary read access. The app removes cached exports older than a day the next time you share a file. Saved copies remain in the location you choose.

## Features

### Get a transcript

- Paste a YouTube link, or use **Share → Transcript AI Files** in the YouTube app.
- Works with `youtube.com`, `youtu.be`, mobile and live links.

### Pick the language

- **Auto-generated** (default): the captions YouTube makes from the video's speech.
- **Your last pick**: the language you chose last, shown in its own script (for example हिन्दी).
- **Other languages**: opens a settings page with 40+ languages, each written in its own script, with search.
- Your choice is remembered.
- Home has a "Try a sample video" link (a TED talk with 50+ caption languages) so you can try it out.

### Read the transcript

- Video title, and a button to open the video in YouTube.
- Switch to any caption language the video has.
- A note when your language is not available, telling you which one is shown instead.
- Search inside the transcript.
- Copy it, with a word count.

### Add an AI prompt

- Turn on the AI summariser to put a prompt in front of the transcript, for example "Summarise this".
- Pick from saved prompts, or add and edit your own.
- **Settings**: manage AI prompts (including reset to defaults), YouTube client version, About.

### Share

- Send to **ChatGPT** or **Claude**, or copy to the clipboard.
- If the app does not accept shared text directly, the transcript is copied and the app opens, so you can paste it.
- **Auto-forward**: when on, sharing a video from YouTube goes straight to ChatGPT, Claude, DeepSeek or Gemini with your prompt. You choose which app.

### Keeps working

- YouTube sometimes rejects the client version the app uses. The app tries newer versions by itself.
- If that fails, a **Fix version** screen lets you enter a version by hand.

## How to use

1. Open a video in the YouTube app and tap **Share → Transcript AI Files**. Or paste the link in the app.
2. Pick a language if you do not want auto-generated captions.
3. Read the transcript, or add a prompt.
4. Tap **Share** and choose a file option, an AI app or the clipboard.

## Build and test

Use JDK 21 and the Android SDK with platform 36 installed. The app requires Android 7.1 or newer.

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug
# With a device or emulator connected
./gradlew :app:connectedDebugAndroidTest
```

Install the APK at `app/build/outputs/apk/debug/app-debug.apk`. Upstream release APKs do not contain these changes.

## Also see

[FastScribe](https://github.com/1abhishekpandey/FastScribe/) turns video files into text on a PC, using OpenAI's Whisper, with fast parallel transcription.

## License

MIT License.

---

**Made with ❤️ by Vibe Coding!**
