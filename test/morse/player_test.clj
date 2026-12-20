(ns morse.player-test
  (:require [clojure.test :refer [deftest is testing]]
            [morse.player :as p]))

;; 44.1 kHz, 16-bit mono: 2 bytes a sample.
(defn- bytes-for [ms] (* 2 (int (/ (* 44100 ms) 1000.0))))

(deftest timing
  (is (= (bytes-for 60) (alength (p/pcm "."))) "a dot is 60 ms")
  (is (= (bytes-for 180) (alength (p/pcm "-"))) "a dash is 180 ms")
  (is (= (* 3 (bytes-for 60)) (alength (p/pcm ".."))) "symbols in a letter are 60 ms apart")
  (is (= (+ (* 2 (bytes-for 60)) (bytes-for 180)) (alength (p/pcm ". ."))) "letters are 180 ms apart")
  (is (= (+ (* 2 (bytes-for 60)) (bytes-for 420)) (alength (p/pcm ". / ."))) "words are 420 ms apart"))

(deftest shape
  (let [pcm (p/pcm ".")
        samples (for [i (range (quot (alength pcm) 2))]
                  (short (bit-or (bit-and (aget pcm (* 2 i)) 0xFF) (bit-shift-left (aget pcm (inc (* 2 i))) 8))))
        peak (apply max (map #(Math/abs (int %)) samples))]
    (testing "a tone starts silent, so it does not click"
      (is (zero? (first samples))))
    (testing "and peaks at about half of full scale"
      (is (< 16000 peak 16385))))
  (testing "a gap is silent"
    (is (every? zero? (take (bytes-for 180) (drop (bytes-for 60) (seq (p/pcm ". ."))))))))
