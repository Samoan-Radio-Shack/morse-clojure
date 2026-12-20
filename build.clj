(ns build
  "Builds target/morse.jar, which runs with `java -jar` and holds Clojure itself."
  (:require [clojure.tools.build.api :as b]))

(def class-dir "target/classes")
(def jar-file "target/morse.jar")

(defn clean [_]
  (b/delete {:path "target"}))

(defn uber [_]
  (clean nil)
  (let [basis (b/create-basis {:project "deps.edn"})]
    (b/copy-dir {:src-dirs ["src"] :target-dir class-dir})
    (b/compile-clj {:basis basis :ns-compile '[morse.main] :class-dir class-dir})
    (b/uber {:class-dir class-dir :uber-file jar-file :basis basis :main 'morse.main})))
