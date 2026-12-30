(ns lending-lab.schema-test
  (:require [clojure.test :refer [deftest is testing]]
            [lending-lab.schema :as schema])
  )

(def raw {:applicant-id "prime" :product "heloc" :occupancy "primary"
          :property-value 50000000 :first-lien 35000000 :loan-amount 7000000
          :heloc-limit 7000000 :annual-rate-bps 850 :term-months 240
          :monthly-income 1500000 :monthly-debts 250000})

(deftest decoding
  (let [app (schema/decode-json raw)]
    (is (= :heloc (:product app)))
    (is (nil? (schema/explain app)))
    )
  )

(deftest readable-errors
  (let [app (schema/decode-json raw)]
    (is (= {:term-months ["should be at least 12"]}
           (schema/explain (assoc app :term-months 6))
           ))
    (is (some? (schema/explain (dissoc app :heloc-limit))))
    ))