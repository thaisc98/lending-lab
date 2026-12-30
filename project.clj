(defproject lending-lab "0.1.0-SNAPSHOT"
  :description "Mini lending platform"
  :dependencies [[org.clojure/clojure "1.12.2"]]
  :main ^:skip-aot lending-lab.core
  :target-path "target/%s"
  :profiles {:dev {:source-paths ["dev"]
                   :dependencies [[org.clojure/test.check "1.1.1"]
                                  [metosin/malli "0.16.4"]
                                  ]}
             :uberjar {:aot :all}})