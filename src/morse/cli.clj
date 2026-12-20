(ns morse.cli
  "The command line: what to print, where, and what to play, for a list of
  arguments. morse.main does the printing and the playing."
  (:require [clojure.string :as str]
            [morse.converter :as converter]))

(def ^:private width 56)

(def ^:private help
  (str/join "\n"
            ["╔══════════════════════════════════════════════════╗"
             "║           Morse Code Converter v1.0.0            ║"
             "╚══════════════════════════════════════════════════╝"
             ""
             "USAGE:"
             "  morse <command> [options] <input>"
             ""
             "COMMANDS:"
             "  encode    Convert plain text to Morse code"
             "  decode    Convert Morse code to plain text"
             ""
             "OPTIONS:"
             "  --play    Play audio tones while printing output"
             "  --help    Show this help message"
             ""
             "MORSE FORMAT:"
             "  . = dot      - = dash"
             "  (space)  = letter separator"
             "  /        = word separator"
             ""
             "EXAMPLES:"
             "  morse encode \"Hello World\""
             "  morse encode --play \"SOS\""
             "  morse decode \"... --- ...\""
             "  morse decode --play \".... . .-.. .-.. --- / .-- --- .-. .-.. -..\""
             ""
             "SUPPORTED CHARACTERS:"
             "  A-Z, 0-9, and punctuation: . , ? ! - / @ ( )"
             ""]))

(defn- failure [message] {:exit 1 :out "" :err (str "ERROR: " message "\n")})

(defn- rule
  "A heading line, filled with rules to the Java version's width."
  [heading]
  (str heading (apply str (repeat (- width (count heading)) "─")) "\n"))

(defn run
  "What to do for these arguments: {:exit :out :err}, and :play with the Morse
  code to play once :out is printed, after which main prints \"♪ Done.\"."
  [args]
  (let [[first-arg & rest-args] args
        command (some-> first-arg str/lower-case)]
    (cond
      (empty? args) (assoc (failure "No command specified.") :out "Run with --help for usage information.\n")
      (#{"--help" "-h"} first-arg) {:exit 0 :out help :err ""}
      (= command "gui") (failure "morse-clojure has no GUI. Use 'encode' or 'decode'.")
      (not (#{"encode" "decode"} command))
      (failure (str "Unknown command: '" first-arg "'. Expected 'encode' or 'decode'."))
      (some #{"--help"} rest-args) {:exit 0 :out help :err ""}
      :else
      (let [encoding (= command "encode")
            input (str/trim (str/join " " (remove #{"--play"} rest-args)))]
        (if (str/blank? input)
          (failure "No input provided.")
          (try
            (let [output (if encoding (converter/encode input) (converter/decode input))
                  frame (str (rule (str "┌─ Input (" (if encoding "Text" "Morse") ") "))
                             "│  " input "\n"
                             (rule (str "├─ Output (" (if encoding "Morse" "Text") ") "))
                             "│  " output "\n"
                             "└" (apply str (repeat width "─")) "\n")]
              (if (some #{"--play"} rest-args)
                {:exit 0 :out (str frame "\n♪ Playing Morse tones...\n") :err ""
                 :play (if encoding output input)}
                {:exit 0 :out frame :err ""}))
            (catch clojure.lang.ExceptionInfo e
              (if-let [message (:morse/error (ex-data e))]
                (failure message)
                (throw e)))))))))
