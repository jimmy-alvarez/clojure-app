(ns clojure-app.core
  (:gen-class)
  (:require
   [clojure.string :as str]))

(defn -main
  "I don't do a whole lot ... yet."
  [& _args]
  (println "Hello, World!"))

(def transactions
  [{:item "Apple"  :qty 10 :price 1.20}
   {:item "Banana" :qty 20 :price 0.50}
   {:item "Apple"  :qty 5  :price 1.50}
   {:item "Banana" :qty 5  :price 0.40}
   {:item "Cherry" :qty 100 :price 0.10}])

(def grouped (group-by :item transactions))

(into {} (map (fn [[k v]]
                (let [total-qty (->> v
                                     (map :qty)
                                     (reduce +))
                      total-price (->> v
                                       (map #(* (:qty %) (:price %)))
                                       (reduce +))]
                  [k {:total-qty total-qty  :avg-price (/ total-price total-qty)}])) grouped))

(def raw-events
  [{:id 1 :user "alice" :action "login" :status "success"}
   {:id 2 :user "bob"   :action "login" :status "fail"}
   {:id 3 :user "alice" :action "delete_file"} ;; Missing :status!
   {:id 4 :user "guest" :action "login" :status "success"}
   {:id 5 :user "admin" :action "login" :status "success"}
   {:id 6 :user nil     :action "login" :status "fail"}]) ;; Missing :user!

(let [user-exist? #(contains? % :user)
      status-exist? #(contains? % :status)
      is-guest? #(not= "guest" (:user %))]
  (->> raw-events
       (filter (every-pred is-guest? status-exist? user-exist?))
       (map (fn [{:keys [user action status]}]
              (str "User " user " performed " action " with result " status)))))

(:user {:id 1 :user "alice" :action "login" :status "success"})

(def my-func (fn [item]
               (str "User " (:user item) " performed " (:action item) " with result " (:status item))))

(my-func {:id 4 :user "guest" :action "login" :status "success"})

((comp (partial = "guest") :user) {:id 1 :user "guest" :action "login" :status "success"})

(def department
  {:name "Engineering"
   :manager "Alice"
   :employees [{:id 1 :name "Bob"   :details {:salary 5000 :bonus 500}}
               {:id 2 :name "Eve"   :details {:salary 6000}} ;; No bonus!
               {:id 3 :name "Mallory" :details {:salary 4500 :bonus 1000}}]})

(->> department
     :employees
     (map :details)
     (map #(+ (:salary %) (or (:bonus %) 0)))
     (reduce +))

(def users
  [{:id 101 :name "Alice"}
   {:id 102 :name "Bob"}
   {:id 103 :name "Charlie"}])

(def permissions
  [{:id 101 :role "Admin"  :access [:read :write]}
   {:id 102 :role "Editor" :access [:read]}])

(->> permissions
     (group-by :id))

(into {} (map (juxt :id identity) permissions))

((juxt :id identity) {:id 101 :role "Admin"  :access [:read :write]})

(let [perms-by-id (into {} (map (juxt :id identity) permissions))]
  (into {}
        (map (fn [user]
               (let [id (:id user)
                     user-perms (get perms-by-id id)
                     merged (merge {:role "Guest" :access []} user user-perms)]
                 [id merged]))
             users)))

;; Challenge: "The Monthly Expense Report"
;; You have a list of expenses. You need to create a report that shows
;; the total spent per category and the count of transactions in that category.
;; (Implement code to summarize expenses by category.)

(def expenses
  [{:id 1 :amount 50.0  :category :food}
   {:id 2 :amount 100.0 :category :rent}
   {:id 3 :amount 25.0  :category :food}
   {:id 4 :amount 40.0  :category :gas}
   {:id 5 :amount 10.0  :category :food}])

(->> expenses
     (group-by :category)
     (map (fn [[key-value whole-vec]]
            (let [total-amount (->> whole-vec (map :amount) (reduce +))
                  item-count (count whole-vec)]
              [key-value {:total-amount total-amount :item-count item-count}])))
     (into {}))

(let [grouped-values (->> expenses (group-by :category))]
  (update-vals grouped-values (fn [values]
                                (let [total-amount (->> values (map :amount) (reduce +))
                                      item-count (count values)]
                                  {:total-amount total-amount
                                   :item-count item-count}))))

;; Challenge: "The API Response Sanitizer"
;; Description:
;; In real-world Clojure applications, you'll often handle data from external systems,
;; such as JSON payloads from APIs. These usually arrive in the form of vectors of maps,
;; with keys as strings, frequently in snake_case (e.g., "user_id") rather than Clojure's
;; preferred kebab-case (e.g., :user-id).
;;
;; Furthermore, such data can contain values as strings which should be numbers or booleans.
;;
;; Your Task:
;; - Given a vector of maps (payload), convert all map keys from snake_case strings
;;   to kebab-case keywords.
;; - For selected fields, convert string values to more suitable Clojure types:
;;     - "true"/"false" to booleans,
;;     - numeric strings to numbers,
;;     - and leave the rest as strings.
;;
;; This will help sanitize incoming API data for use in idiomatic Clojure code.

(def legacy-payload
  [{"user_id" "101" "full_name" "Alice" "total_spend" "150.50" "active" "true"}
   {"user_id" "102" "full_name" "Bob"   "total_spend" "0.00"   "active" "false"}
   {"user_id" "103" "full_name" "Eve"   "total_spend" "99.99"  "active" "true"}])

(->> legacy-payload
     (map (fn [item]
            (update-keys item (comp keyword #(str/replace % "_" "-")))))
     (map (fn [{:keys [active total-spend user-id full-name] :or {active "false" total-spend "0.0"}}]
            {:active  (= "true" active)
             :total-spend (Double/parseDouble total-spend)
             :user-id user-id
             :full-name full-name}))
     (into []))

;; Challenge: "The Real-Time Inventory Tracker"
;; Description:
;; Imagine you are building a backend for a store. You have an atom that holds the inventory of products.
;; Different "workers" (simulated by threads or just multiple function calls) are processing orders simultaneously.
;; Your goal is to safely update and track inventory in real-time as orders are processed concurrently.

(def inventory (atom {:apples  10
                      :bananas 20
                      :oranges 15}
                     :validator (fn [inventory] (every? #(not (zero? %))
                                                        (->> inventory vals)))))
(def order {:item :apples :quantity 1})

(defn process-order
  [inventory-atom order]
  (swap! inventory-atom (fn [inventory]
                          (let [item-quantity ((:item order) inventory)
                                order-quantity (:quantity order)]
                            (if (>= (- item-quantity order-quantity) 0)
                              (update inventory (:item order) #(- % order-quantity))
                              inventory)))))

(process-order inventory order)
