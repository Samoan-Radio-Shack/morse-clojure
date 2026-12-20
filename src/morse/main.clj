(ns morse.main
  "morse: converts text to Morse code and back, and can play it as tones.
  A command-line port of https://github.com/Samoan-Radio-Shack/morse."
  (:require [morse.cli :as cli]
            [morse.player :as player])
  (:import (java.io FileDescriptor FileOutputStream PrintStream))
  (:gen-class))

(defn -main [& args]
  ;; UTF-8 whatever the system's own encoding is, so the frame prints the same everywhere.
  (let [out (PrintStream. (FileOutputStream. FileDescriptor/out) false "UTF-8")
        err (PrintStream. (FileOutputStream. FileDescriptor/err) true "UTF-8")
        {:keys [exit play] :as outcome} (cli/run (vec args))]
    (.print err ^String (:err outcome))
    (.print out ^String (:out outcome))
    (.flush out)
    (when play
      (player/play play #(.print err (str % "\n")))
      (.print out "♪ Done.\n"))
    (.flush out)
    (shutdown-agents)
    (System/exit exit)))
