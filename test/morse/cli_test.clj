(ns morse.cli-test
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [morse.cli :as cli]))

(deftest encode-prints-the-java-versions-frame
  (is (= {:exit 0 :err ""
          :out (str "┌─ Input (Text) ────────────────────────────────────────\n"
                    "│  Hello World\n"
                    "├─ Output (Morse) ──────────────────────────────────────\n"
                    "│  .... . .-.. .-.. --- / .-- --- .-. .-.. -..\n"
                    "└────────────────────────────────────────────────────────\n")}
         (cli/run ["encode" "Hello" "World"]))))

(deftest decode-is-not-case-sensitive-and-plays-the-input-as-typed
  (is (= {:exit 0 :err "" :play "-- --- .-. ... ."
          :out (str "┌─ Input (Morse) ───────────────────────────────────────\n"
                    "│  -- --- .-. ... .\n"
                    "├─ Output (Text) ───────────────────────────────────────\n"
                    "│  MORSE\n"
                    "└────────────────────────────────────────────────────────\n"
                    "\n♪ Playing Morse tones...\n")}
         (cli/run ["DECODE" "-- --- .-. ... ." "--play"]))))

(deftest encode-plays-the-morse
  (is (= "... --- ..." (:play (cli/run ["encode" "--play" "sos"]))))
  (is (nil? (:play (cli/run ["encode" "sos"])))))

(deftest failures-print-only-the-error-and-exit-1
  (doseq [[args message] [[["decode" "..---."] "Unknown Morse sequence: '..---.'."]
                          [["encode" "ab#"] "Unsupported character: '#' (position 3 in word \"AB#\")."]
                          [["translate" "x"] "Unknown command: 'translate'. Expected 'encode' or 'decode'."]
                          [["gui"] "morse-clojure has no GUI. Use 'encode' or 'decode'."]
                          [["encode" "--play"] "No input provided."]]]
    (testing (str/join " " args)
      (is (= {:exit 1 :out "" :err (str "ERROR: " message "\n")} (cli/run args))))))

(deftest no-command-points-at-help
  (is (= {:exit 1 :out "Run with --help for usage information.\n" :err "ERROR: No command specified.\n"}
         (cli/run []))))

(deftest help-prints-the-usage
  (doseq [args [["--help"] ["-h"] ["encode" "--help" "x"]]]
    (let [{:keys [exit out]} (cli/run args)]
      (is (zero? exit))
      (is (str/includes? out "USAGE:\n  morse <command> [options] <input>\n")))))
