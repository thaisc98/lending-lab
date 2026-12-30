(ns lending-lab.schema
  (:require [malli.core :as m]
            [malli.error :as me]
            [malli.transform :as mt]
            )
  )

(def Cents [:int {:min 0}])
(def PositiveCents [:int {:min 1}])

(def Application
  [:map
   [:applicant-id [:string {:min 1}]]
   [:product [:enum :conventional :jumbo :heloc]]
   [:occupancy [:enum :primary :second-home :investment]]
   [:property-value PositiveCents]
   [:first-lien Cents]
   [:loan-amount PositiveCents]
   [:heloc-limit {:optional true} Cents]
   [:heloc-drawn {:optional true} Cents]
   [:annual-rate-bps [:int {:min 0 :max 3000}]]
   [:term-months [:int {:min 12 :max 480}]]
   [:monthly-income PositiveCents]
   [:monthly-debts Cents]])

(def ApplicationRequest
  [:and Application
   [:fn {:error/message "a heloc application needs :heloc-limit"}
    (fn [{:keys [product heloc-limit]}] (or (not= product :heloc) (some? heloc-limit)))]
    [:fn {:error/message ":heloc-drawn cannot exceed :heloc-limit"}
     (fn [{:keys [heloc-limit heloc-drawn] :or {heloc-limit 0 heloc-drawn 0}}]
       (<= heloc-drawn heloc-limit))]]
  )

(def DrawRequest [:map [:amount PositiveCents]])

(def decode-json (m/decoder ApplicationRequest (mt/json-transformer)))

(defn explain [x]
  (some-> (m/explain ApplicationRequest x) me/humanize))

(comment
  (def  raw {:applicant-id "prime"
             :product "heloc"
             :occupancy "primary"
             :property-value 50000000
             :first-lien 35000000
             :loan-amount 7000000
             :heloc-limit 7000000
             :annual-rate-bps 850
             :term-months 240
             :monthly-income 1500000
             :monthly-debts 250000
             })

  (m/validate Application raw)

  (def app (decode-json raw))
  (:product app)
  (:occupancy app)

  (m/validate ApplicationRequest app)
  (explain app)
  (explain (assoc app :term-months 6))
  (me/humanize (m/explain ApplicationRequest raw))
  )