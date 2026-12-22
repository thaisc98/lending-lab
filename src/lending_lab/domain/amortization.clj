(ns lending-lab.domain.amortization
  (:import (java.math BigDecimal MathContext RoundingMode)))

(def ^:private mc (MathContext. 20 RoundingMode/HALF_UP))

(defn monthly-rate
  "Basis points a year to a monthly rate. 600 bps -> 0.005"
  [annual-rate-bps]
  (.divide (bigdec annual-rate-bps) 120000M mc))

(defn monthly-payment
  "Fixed monthly payment in cents."
  [principal annual-rate-bps term-months]
  (let [p (bigdec principal)
        r (monthly-rate annual-rate-bps)]
    (if (zero? r)
      (.divide p (bigdec term-months) 0 RoundingMode/HALF_UP)
      (let [f (.pow (.add BigDecimal/ONE r)  (int term-months) mc)]
        (-> (.multiply p (.multiply r f mc) mc)
            (.divide (.subtract f BigDecimal/ONE) 0 RoundingMode/HALF_UP))))))

(monthly-payment 30000000 600 360)


(defn schedule [principal annual-rate-bps term-months]
  (let [r (monthly-rate annual-rate-bps)
        pmt (monthly-payment principal annual-rate-bps term-months)
        step (fn step [n balance]
               (lazy-seq
                 (when (and (<= n term-months) (pos? balance))
                   (let [interest (.setScale (.multiply balance r) 0 RoundingMode/HALF_UP)
                         principal (if (= n term-months)
                                     balance (min balance (- pmt interest)))
                         ending (- balance principal)]
                     (cons {:n n :payment (+ principal interest) :interest interest
                            :principal principal :balance ending}
                           (step (inc n) ending))))))]
      (step 1 (bigdec principal))))

(defn total-interest [rows]
  (transduce (map :interest) + 0M rows))