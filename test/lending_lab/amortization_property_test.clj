(ns lending-lab.amortization-property-test
  (:require [clojure.test :refer :all]
            [clojure.test.check.clojure-test :refer [defspec]]
            [clojure.test.check.generators :as gen]
            [clojure.test.check.properties :as prop]
            [lending-lab.domain.amortization :as amort]))

(defspec schedule-always-repays-principal 100
         (prop/for-all [principal (gen/choose 100000 100000000)
                        bps   (gen/choose 0 1500)
                        term  (gen/elements [60 120 180 240 360])]
                       (let [rows (amort/schedule principal bps term)]
                         (and (== principal  (transduce (map :principal) + 0M rows))
                              (zero? (:balance (last rows)))))))

(last (amort/schedule 100000 0 120))   ; use your own :smallest numbers
