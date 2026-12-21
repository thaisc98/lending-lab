(ns lending-lab.playground)

(comment
  ;; expirements
  (def application
    {:applicat-id "prime" :product :heloc :occupacy :primary
     :property-value 50000000 :first-lien 35000000
     :heloc-limit 10000000 :monthly-income 1500000})

  (:product application)
  (get application :credit-score 0)
  (assoc application :heloc-limit 7000000)
  (update application :heloc-limit - 3000000)
  (select-keys application [:property-value :first-lien])

  (+ 0.1 0.2)
  (+ 0.1M 0.2M)
  (class 42)
  (class 1798.65M)
  (class 1/3)
  (* 1/3 3)
  (/ 35000000 50000000)

  (def non-owner #{:second-home :investment})
  (non-owner :investment)
  (non-owner :primary)

  (def rate-sheet (sorted-map 360 650 180 590 120 575))
  (println rate-sheet)
  (first (subseq rate-sheet >= 150))

  (def book [{:id 1 :product :heloc :amount 7000000}
    {:id 2 :product :conventional :amount 40000000}
    {:id 3 :product :heloc :amount 5000000}])

  (->> book
       (filter #(= :heloc (:product %))) (map :amount)
       (reduce +))

  (transduce (comp (filter #(= :heloc (:product %)))
                   (map :amount)) + 0 book)
                   (group-by :product book)
  (frequencies (map :product book))

  (into {} (map (juxt :id identity)) book)

  (let [{:keys [property-value first-lien]}
        application]
      (- property-value first-lien)
    )
  (defrecord Lien [position balance])
  (def first-lien (->Lien 1 35000000))
  (:balance first-lien)
  (class first-lien)
  (class (dissoc first-lien :balance))

  (def retries (conj
                 clojure.lang.PersistentQueue/EMPTY :app-1 :app-2))
  (peek retries)
  (seq (pop retries))


  )