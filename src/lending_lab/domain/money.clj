(ns lending-lab.domain.money
  (:import (java.math RoundingMode)))

(defn pct
  "num / den as percetage, 4 decimals, HALF_UP. nil when den is not positive."
  [num den]
  (when (pos? den)
    (-> (bigdec num)
        (.multiply 100M)
        (.divide (bigdec den) 4
                 RoundingMode/HALF_UP))))


