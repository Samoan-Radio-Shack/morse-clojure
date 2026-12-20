(ns morse.test-runner
  "Runs every test namespace and exits 1 if any test fails."
  (:require [clojure.test :as t]
            morse.converter-test
            morse.player-test
            morse.cli-test))

(defn -main [& _]
  (let [{:keys [fail error]} (t/run-tests 'morse.converter-test 'morse.player-test 'morse.cli-test)]
    (shutdown-agents)
    (System/exit (if (zero? (+ fail error)) 0 1))))
