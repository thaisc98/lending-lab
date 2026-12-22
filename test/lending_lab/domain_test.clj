(ns lending-lab.domain-test
  (:require [clojure.test :refer [deftest is testing]]
            [lending-lab.domain.ratios :as ratios]
            [lending-lab.domain.amortization :as amort]
            ))

(def heloc-app
  {:applicant-id    "prime" :product :heloc :occupancy :primary
   :property-value  50000000 :first-lien 35000000
   :heloc-limit     10000000 :heloc-drawn 0 :loan-amount 10000000
   :annual-rate-bps 850 :term-months 240
   :monthly-income  1500000 :monthly-debts 250000}

  )

(deftest ratios-test
  (let [r (ratios/all-ratios heloc-app)]
    (is (== 70 (:ltv r)))
    (is (== 70 (:cltv r)))
    (is (== 90 (:hcltv r))))
  (testing "a drawn balance moves CLTV"
    (is (== 78 (:cltv (ratios/all-ratios (assoc heloc-app :heloc-drawn 4000000)))))
    )

  )

(deftest schedule-test
  (let [rows (amort/schedule 30000000 600 360)]
    (testing "shape"
      (is (= 360 (count rows)))
      (is (= 1 (:n (first rows))))
      (is (= 360 (:n (last rows)))))
    (testing "first month: interest first, the rest is principal"
      (is (== 150000 (:interest (first rows))))
      (is (== 29865 (:principal (first rows))))
      (is (== 179865 (:payment (first rows)))))
    (testing "interest goes down every month"
      (is (apply > (map :interest rows))))
    (testing "the loan ends at exactly zero"
      (is (zero? (:balance (last rows)))))
    (testing "principal paid adds up to the amount borrowed"
      (is (== 30000000 (reduce + (map :principal rows)))))))

(deftest total-interest-test
  (is (== 34751544 (amort/total-interest (amort/schedule 30000000 600 360))))
  (testing "a 0% loan has no interest"
    (is (zero? (amort/total-interest (amort/schedule 1200000 0 12)))))
  )

  (clojure.test/run-tests 'lending-lab.domain-test)