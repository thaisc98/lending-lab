(ns lending-lab.domain.products)

(defmulti rules "Policy limits for a product." :product)

(defmethod rules :conventional [_]
  {:max-ltv 97M :max-cltv 97M :max-dti 45M :min-score 620 :min-above-ltv 80M})
(defmethod rules :jumbo [_]
  {:max-ltv 80M :max-cltv 80M :max-dti 43M :min-score 700})
(defmethod rules :heloc [_]
  {:max-cltv 85M :max-hcltv 85M :max-dti 43M :min-score 680})

(defmethod rules :default  [{:keys [product]}]
  (throw (ex-info "Unknown product" {:type :validation :product product})))
(def occupancy-hierarchy
  (-> (make-hierarchy)
      (derive :second-home :non-owner)
      (derive :investment :non-owner)))
(defmulti ltv-haircut "Points taken off every max ratio." :occupancy
          :hierarchy #'occupancy-hierarchy)
(defmethod ltv-haircut :primary [_] 0M)
(defmethod ltv-haircut :non-owner [_] 10M)


(defn requires-mi? [app ratios]
  (let [{:keys [mi-above-ltv]}  (rules app)]
    (boolean (and mi-above-ltv  (> (:ltv ratios) mi-above-ltv)))))

(defn eligibility [{:keys [score dti] :as app}  ratios]
  (let [{:keys [max-ltv max-cltv max-hcltv max-dti min-score]}
        (rules app)
        haircut (ltv-haircut app)
        limit (fn [m] (when m (- m haircut)))
        checks [[:score-below-minimun (and min-score (< score min-score))]
                [:ltv-above-maximum (when-let [m (limit max-ltv)] (> (:ltv ratios) m))]
                [:cltv-above-maximum (when-let [m (limit max-cltv)] (> (:cltv ratios) m))]
                [:hcltv-above-maximum (when-let [m (limit max-hcltv)] (> (:hcltv ratios) m))]
                [:dti-above-maximum (> dti max-dti)]]
          reasons (into [] (comp (filter second) (map first)) checks)]
    {:elegible? (empty? reasons) :reasons reasons}))
