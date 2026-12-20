(ns morse.converter-test
  "The cases from the Java version's MorseConverterTest, then a few more."
  (:require [clojure.test :refer [deftest is testing]]
            [morse.converter :as c]))

(defn- error [f input]
  (try (f input) nil (catch clojure.lang.ExceptionInfo e (:morse/error (ex-data e)))))

(deftest encoding
  (is (= ".-" (c/encode "A")))
  (is (= "... --- ..." (c/encode "SOS")))
  (is (= ".... .. / - .... . .-. ." (c/encode "HI THERE")))
  (is (= ".-" (c/encode "a")) "lower case is the same as upper")
  (is (= ".---- ..--- ...--" (c/encode "123")))
  (is (= ".-.-.-" (c/encode ".")))
  (is (= "Unsupported character: '#' (position 1 in word \"#WORLD\")." (error c/encode "Hello #World")))
  (is (= "Input text must not be empty." (error c/encode "   "))))

(deftest decoding
  (is (= "A" (c/decode ".-")))
  (is (= "SOS" (c/decode "... --- ...")))
  (is (= "HI THERE" (c/decode ".... .. / - .... . .-. .")))
  (is (= "123" (c/decode ".---- ..--- ...--")))
  (is (= "Unknown Morse sequence: '..---.'." (error c/decode "..---.")))
  (is (= "Input Morse code must not be empty." (error c/decode ""))))

(deftest round-trips
  (is (= "HELLO WORLD" (c/decode (c/encode "HELLO WORLD"))))
  (is (= "MEETING AT 3PM" (c/decode (c/encode "MEETING AT 3PM")))))

(deftest more
  (testing "any whitespace between words is one break"
    (is (= "- .-- --- / .-- --- .-. -.. ..." (c/encode "  two\t\n words  "))))
  (testing "extra spaces in Morse are ignored"
    (is (= "SOS I" (c/decode "  ...   ---   ...  /  ..  "))))
  (testing "a letter outside the table is named"
    (is (= "Unsupported character: 'Ñ' (position 1 in word \"Ñ\")." (error c/encode "ñ"))))
  (testing "a character outside 16 bits is one character"
    (is (= "Unsupported character: '📡' (position 2 in word \"A📡\")." (error c/encode "a📡"))))
  (testing "45 characters, each with its own code, each round-tripping"
    (is (= 45 (count c/encode-map)))
    (is (= 45 (count (set (vals c/encode-map)))))
    (doseq [[ch code] c/encode-map]
      (is (= ch (c/decode code))))))
