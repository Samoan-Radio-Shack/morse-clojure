# morse-clojure

Converts text to Morse code and back from the command line, and can play it as tones. It's a Clojure port of [morse](https://github.com/Samoan-Radio-Shack/morse), without the GUI, and runs on macOS, Windows and Linux with Java 17 or later.

```
$ clojure -M:run encode "Hello World"
┌─ Input (Text) ────────────────────────────────────────
│  Hello World
├─ Output (Morse) ──────────────────────────────────────
│  .... . .-.. .-.. --- / .-- --- .-. .-.. -..
└────────────────────────────────────────────────────────
```

## Run it

You need a JDK 17 or later and the [Clojure CLI](https://clojure.org/guides/install_clojure). Then, from this folder:

```bash
clojure -M:run encode "Hello World"
clojure -M:run decode ".... . .-.. .-.. --- / .-- --- .-. .-.. -.."
clojure -M:run encode --play "SOS"
clojure -M:run --help
```

To build one jar that runs with only Java installed:

```bash
clojure -T:build uber
java -jar target/morse.jar encode "Hello World"
```

On Windows, an older console shows the frame wrongly until you run `chcp 65001`; Windows Terminal shows it as it is.

## Morse format

`.` is a dot and `-` a dash, one space separates letters, and ` / ` separates words. It knows A to Z in either case, 0 to 9, and `. , ? ! - / @ ( )`. [SPEC.md](SPEC.md) has every rule, and every error message.

## Sound

`--play` plays a 700 Hz tone at about 20 words a minute through the Java Sound API, as the Java version does. With no audio output, it prints a warning and skips the sound.

## Tests

```bash
clojure -M:test
```

They cover the conversion, the tones and the command line, and CI runs them on macOS, Ubuntu and Windows. None plays sound.

## License

MIT, as [morse](https://github.com/Samoan-Radio-Shack/morse) is. See [LICENSE](LICENSE).
