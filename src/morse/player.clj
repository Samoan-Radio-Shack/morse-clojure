(ns morse.player
  "Plays Morse code as a 700 Hz tone at about 20 words a minute, through the
  Java Sound API, which the JVM has on macOS, Windows and Linux.
  A port of org.tauasa.apps.morse.MorsePlayer."
  (:require [clojure.string :as str])
  (:import (java.io ByteArrayOutputStream)
           (javax.sound.sampled AudioFormat AudioSystem DataLine$Info LineUnavailableException SourceDataLine)))

(def ^:private sample-rate 44100)
(def ^:private dot-ms 60)
(def ^:private dash-ms (* 3 dot-ms))
(def ^:private symbol-gap-ms dot-ms)
(def ^:private letter-gap-ms (* 3 dot-ms))
(def ^:private word-gap-ms (* 7 dot-ms))
(def ^:private ramp-ms 10)

(defn- samples [ms] (int (/ (* sample-rate ms) 1000.0)))

(defn- tone [^ByteArrayOutputStream out ms]
  (let [total (samples ms)
        ramp (samples ramp-ms)]
    (dotimes [i total]
      (let [envelope (cond (< i ramp) (/ (double i) ramp)
                           (> i (- total ramp)) (/ (double (- total i)) ramp)
                           :else 1.0)
            sample (int (* 0.5 envelope (Math/sin (/ (* 2 Math/PI 700 i) sample-rate)) Short/MAX_VALUE))]
        (.write out (bit-and sample 0xFF))
        (.write out (bit-and (bit-shift-right sample 8) 0xFF))))))

(defn- silence [^ByteArrayOutputStream out ms]
  (.write out (byte-array (* 2 (samples ms)))))

(defn pcm
  "The 16-bit mono little-endian samples at 44.1 kHz for a Morse string, with no header."
  ^bytes [morse]
  (let [out (ByteArrayOutputStream.)]
    (doseq [[w word] (map-indexed vector (str/split morse #" / "))]
      (when (pos? w) (silence out word-gap-ms))
      (doseq [[l letter] (map-indexed vector (str/split (str/trim word) #" "))]
        (when (pos? l) (silence out letter-gap-ms))
        (doseq [[s symbol] (map-indexed vector letter)]
          (when (pos? s) (silence out symbol-gap-ms))
          (case symbol
            \. (tone out dot-ms)
            \- (tone out dash-ms)
            nil))))
    (.toByteArray out)))

(defn play
  "Plays a Morse string and waits until it ends. Returns false, after calling
  warn with a warning, when the system has no audio output."
  [morse warn]
  (let [format (AudioFormat. (float sample-rate) 16 1 true false)
        info (DataLine$Info. SourceDataLine format)]
    (if-not (AudioSystem/isLineSupported info)
      (do (warn "Warning: Audio output line not supported on this system. --play will be skipped.") false)
      (let [line (try
                   (doto ^SourceDataLine (AudioSystem/getLine info)
                     (.open format (quot sample-rate 10))
                     (.start))
                   (catch LineUnavailableException e
                     (warn (str "Warning: Audio unavailable (" (.getMessage e) "). --play will be skipped.")) nil)
                   (catch IllegalArgumentException e
                     (warn (str "Warning: Audio unavailable (" (.getMessage e) "). --play will be skipped.")) nil))]
        (if-not line
          false
          (with-open [^SourceDataLine l line]
            (let [data (pcm morse)]
              (.write l data 0 (alength data))
              (.drain l)
              (.stop l)
              true)))))))
