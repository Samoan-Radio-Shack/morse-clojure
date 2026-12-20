(ns morse.converter
  "Converts text to Morse code and back. Letters are separated by one space,
  words by \" / \". A port of org.tauasa.apps.morse.MorseConverter."
  (:require [clojure.string :as str]))

(def encode-map
  "The table, character to code, each character a one-character string."
  (array-map
   ;; Letters
   "A" ".-"    "B" "-..."  "C" "-.-."  "D" "-.."
   "E" "."     "F" "..-."  "G" "--."   "H" "...."
   "I" ".."    "J" ".---"  "K" "-.-"   "L" ".-.."
   "M" "--"    "N" "-."    "O" "---"   "P" ".--."
   "Q" "--.-"  "R" ".-."   "S" "..."   "T" "-"
   "U" "..-"   "V" "...-"  "W" ".--"   "X" "-..-"
   "Y" "-.--"  "Z" "--.."
   ;; Digits
   "0" "-----" "1" ".----" "2" "..---" "3" "...--"
   "4" "....-" "5" "....." "6" "-...." "7" "--..."
   "8" "---.." "9" "----."
   ;; Punctuation
   "." ".-.-.-" "," "--..--" "?" "..--.."
   "!" "-.-.--" "-" "-....-" "/" "-..-."
   "@" ".--.-." "(" "-.--."  ")" "-.--.-"))

(def ^:private decode-map (into {} (map (fn [[ch code]] [code ch])) encode-map))

(defn- refuse [message]
  (throw (ex-info message {:morse/error message})))

(defn- characters
  "A string's characters, a code point at a time, each as a string."
  [^String s]
  (map #(String. (Character/toChars (int %))) (iterator-seq (.iterator (.codePoints s)))))

(defn encode
  "Encodes plain text. Case doesn't matter, and any run of whitespace is one
  word break. Throws ex-info with :morse/error for blank text or a character
  with no code."
  [text]
  (when (str/blank? text) (refuse "Input text must not be empty."))
  (->> (str/split (str/upper-case (str/trim text)) #"\s+")
       (map (fn [word]
              (->> (characters word)
                   (map-indexed (fn [i ch]
                                  (or (encode-map ch)
                                      (refuse (str "Unsupported character: '" ch "' (position " (inc i)
                                                   " in word \"" word "\").")))))
                   (str/join " "))))
       (str/join " / ")))

(defn decode
  "Decodes Morse code: '.' and '-', one space between letters, \" / \" between
  words. Throws ex-info with :morse/error for blank input or a sequence with
  no character."
  [morse]
  (when (str/blank? morse) (refuse "Input Morse code must not be empty."))
  (->> (str/split (str/replace (str/trim morse) #" {2,}" " ") #" / ")
       (map (fn [word]
              (->> (str/split (str/trim word) #" ")
                   (remove str/blank?)
                   (map #(or (decode-map %) (refuse (str "Unknown Morse sequence: '" % "'."))))
                   (apply str))))
       (str/join " ")))
