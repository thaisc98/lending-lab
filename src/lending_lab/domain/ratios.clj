(ns lending-lab.domain.ratios
  (:require [lending-lab.domain.money :refer [pct]]))

(defn ltv [{:keys [property-value first-lien]}]
  (pct first-lien property-value))

(ltv {:property-value 30000000 :first-lien 10000000})

(defn cltv [{:keys [property-value first-lien heloc-drawn] :or {heloc-drawn 0}}]
  (pct (+ first-lien heloc-drawn) property-value))

(defn hcltv [{:keys [property-value first-lien heloc-limit heloc-drawn]
              :or {heloc-drawn 0 heloc-limit 0}}]
 (pct  (+ first-lien (max heloc-limit heloc-drawn)) property-value))

(defn all-ratios [loan]
  (zipmap [:ltv :cltv :hcltv] ((juxt ltv cltv hcltv)  loan ))
  )
