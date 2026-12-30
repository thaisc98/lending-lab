(ns lending-lab.domain.underwriting
  (:require [lending-lab.domain.amortization :as amort]
            [lending-lab.domain.money :as money]
            [lending-lab.domain.products :as products]
            )
  )

(defn conditions [{:keys [score dti]}]
  (cond-> []
          (> score 700) (conj :verify-income)
          (< dti 36M) (conj :verify-reserves))
  )

(defn decide [app ratios score mi]
  (let [payment (amort/monthly-payment (:loan-amount app) (:annual-rate-bps app) (:term-months app))
        dti (money/pct (+ (:monthly-debts app) payment) (:monthly-income app))
        facts {:ratios ratios :score score :dti dti :monthly-payment payment :mi mi}
        {:keys [eligible? reasons]} (products/eligibility (assoc app :score score :dti dti) ratios)
        conds (conditions facts)]
    (merge facts
           (cond
             (not eligible?) {:decision :declined :reasons reasons}
             (and (products/requires-mi? app ratios) (nil? mi))
             {:decision :pending :reasons [:mi-quote-unavailable]}
             (seq conds) {:decision :approved-with-conditions :conditions conds}
             :else {:decision :approved}
             )
           )
    )
  )