^:kindly/hide-code
(ns reliability
  (:require [scicloj.kindly.v4.kind :as kind]
            [libpython-clj2.require :refer [require-python]]
            [tablecloth.api :as tc]
            [scicloj.tableplot.v1.plotly :as plotly]
            [libpython-clj2.python :refer [py. py.. py.-] :as py])
  (:import [fuzzy4j.sets TriangularFunction]
           [fuzzy4j.negation ZadehNegation]
           [fuzzy4j.flc ControllerBuilder Term Variable InputInstance]))

^:kindly/hide-code
(comment
  (require '[scicloj.clay.v2.api :as clay])
  (clay/make!
   {:source-path "notebooks/reliability.clj"}))

(def f (TriangularFunction. 0.7 1.0 1.3))
f
(ZadehNegation. f)

(defn negation [arr] (ZadehNegation. arr))

;; Define terms
(def cold  (Term/term "cold" 10 40 70))
(def ok    (Term/term "ok" 40 70 100))
(def hot   (Term/term "hot" 70 100 130))


;; Define input variable
(def room (-> (Variable/input "room" (into-array [cold ok hot]))
              (.start 40)
              (.end 100)))

;; Define output terms
(def low   (Term/term "low" -50 0 50))
(def medi  (Term/term "medium" 0 50 100))
(def high  (Term/term "high" 50 100 150))

;; Define output variable
(def effort (-> (Variable/output "effort" (into-array [low medi high]))
                (.start -50)
                (.end 150)))

;;
;;```java
;;  .when().var(room).is(cold).then().var(effort).is(high)
;;        .when().var(room).is(ok).then().var(effort).is(medi)
;;        .when().var(room).is(hot).then().var(effort).is(low)
;;```
;;
;;
;;

;; Build controller
(def impl (-> (ControllerBuilder/newBuilder)
              .when
              (.var room)
              (.is
              cold)
              .then
              (.var effort)
              (.is high)
              .when
              (.var room)
              (.is ok)
              .then
              (.var effort)
              (.is medi)
              .when
              (.var room)
              (.is hot)
              .then
              (.var effort)
              (.is low)
              .create))

;; Create input instance
(def instance (-> (InputInstance.) (.is room 60)))

;; Apply fuzzy logic
(println "fuzzy =" (.applyFuzzy impl instance))

;; Apply crisp logic
(def crisp (.apply impl instance))
(println "crisp =" crisp)

(prn crisp)

;; # Defining example fuzzy expert system for pitchdeck analysis
;; Team Composition
(def very-strong-skills  (Term/term "very strong" 8 9 10))
(def strong-skills  (Term/term "strong" 7 8 9))
(def moderate-skills (Term/term "moderate" 4 5 8))
(def weak-skills   (Term/term "weak" 0 2 5))
(def skill (-> (Variable/input "skills" (into-array [very-strong-skills strong-skills moderate-skills weak-skills]))
                (.start 0)
                (.end 10)))
;; Market Potential
(def high-potential  (Term/term "high" 7 9 10))
(def moderate-potential  (Term/term "moderate" 4 6 8))
(def low-potential  (Term/term "low" 1 3 6))
(def market (-> (Variable/input "market" (into-array [high-potential moderate-potential low-potential]))
                (.start 1)
                (.end 10)))

;; Allocating budget
(def high-budget  (Term/term "high budget" 7 9 10))
(def above-medium-budget  (Term/term "above medium budget" 5 7 8))
(def medium-budget  (Term/term "medium budget" 4 5 6))
(def below-medium-budget  (Term/term "below medium budget" 2 4 6))
(def low-budget  (Term/term "low budget" 1 2 5))
(def invest-opportunity (-> (Variable/output "invest-opportunity" (into-array [high-budget above-medium-budget medium-budget below-medium-budget low-budget]))
                 (.start 1)
                 (.end 10)))

;; Controller for pitchdeck analysis
(def pitchdeck-controller-2d
  (-> (ControllerBuilder/newBuilder)
      ;; very strong skills
      .when
      (.var skill)
      (.is very-strong-skills)
      .and
      (.var market)
      (.is high-potential)
      .then
      (.var invest-opportunity)
      (.is high-budget)
      .when
      (.var skill)
      (.is very-strong-skills)
      .and
      (.var market)
      (.is moderate-potential)
      .then
      (.var invest-opportunity)
      (.is above-medium-budget)
      .when
      (.var skill)
      (.is very-strong-skills)
      .and
      (.var market)
      (.is low-potential)
      .then
      (.var invest-opportunity)
      (.is medium-budget)
      ;; strong skills
      .when
      (.var skill)
      (.is strong-skills)
      .and
      (.var market)
      (.is high-potential)
      .then
      (.var invest-opportunity)
      (.is above-medium-budget)
      .when
      (.var skill)
      (.is strong-skills)
      .and
      (.var market)
      (.is moderate-potential)
      .then
      (.var invest-opportunity)
      (.is above-medium-budget)
      .when
      (.var skill)
      (.is strong-skills)
      .and
      (.var market)
      (.is low-potential)
      .then
      (.var invest-opportunity)
      (.is medium-budget)
      ;; moderate skills
      .when
      (.var skill)
      (.is moderate-skills)
      .and
      (.var market)
      (.is high-potential)
      .then
      (.var invest-opportunity)
      (.is above-medium-budget)
      .when
      (.var skill)
      (.is moderate-skills)
      .and
      (.var market)
      (.is moderate-potential)
      .then
      (.var invest-opportunity)
      (.is above-medium-budget)
      .when
      (.var skill)
      (.is moderate-skills)
      .and
      (.var market)
      (.is low-potential)
      .then
      (.var invest-opportunity)
      (.is below-medium-budget)
      ;; low skill
      .when
      (.var skill)
      (.is weak-skills)
      .and
      (.var market)
      (.is high-potential)
      .then
      (.var invest-opportunity)
      (.is high-budget)
      .when
      (.var skill)
      (.is weak-skills)
      .and
      (.var market)
      (.is moderate-potential)
      .then
      (.var invest-opportunity)
      (.is below-medium-budget)
      .when
      (.var skill)
      (.is weak-skills)
      .and
      (.var market)
      (.is low-potential)
      .then
      (.var invest-opportunity)
      (.is low-budget)
      .create))


(def pitchdeck-controller
  ;; market & skill based investment
  (-> (ControllerBuilder/newBuilder)
      .when
      (.var skill)
      (.is very-strong-skills)

      .then
      (.var invest-opportunity)
      (.is high-budget)
      .when
      (.var skill)
      (.is strong-skills)
      .then
      (.var invest-opportunity)
      (.is medium-budget)
      .when
      (.var skill)
      (.is moderate-skills)
      .then
      (.var invest-opportunity)
      (.is low-budget)
      .when
      (.var skill)
      (.is weak-skills)
      .then
      (.var invest-opportunity)
      (.is low-budget)
      .create))

(def pitch-deck-instance (-> (InputInstance.) 
                             (.is skill 10) 
                             #_(.is market 10) ))
pitch-deck-instance
;; Apply fuzzy logic
(println "Pitch deck =" (.applyFuzzy pitchdeck-controller pitch-deck-instance))

;; Apply crisp logic
(def pitch-analysis-result (.apply pitchdeck-controller pitch-deck-instance))

pitch-analysis-result

(defn pitch-result [skill-score ]
  (let [instance (-> (InputInstance.) 
                     (.is skill skill-score) 
                     #_(.is market market-score))]
    (get (.apply pitchdeck-controller instance) invest-opportunity)))

(def pitch-results
  (map (fn [skill-score] {:skill skill-score
                           :investment (pitch-result skill-score)})
       (range 1 10)))

(def ds (tc/dataset pitch-results))

ds

;; ## showing graph

(-> ds
    (plotly/layer-line
     {:=x :skill
      :=y :investment
      :=mark-opacity 0.6}))


(defn pitch-result-2d [skill-score market-score]
  (let [instance (-> (InputInstance.)
                     (.is skill skill-score)
                     (.is market market-score))]
    (get (.apply pitchdeck-controller-2d instance) invest-opportunity)))

(def pitch-2d-results
  (for [skill (range 1 10)
        market (range 1 10)]
    {:skill skill
     :market market
     :investment (pitch-result-2d skill market)}))

;; To view as a dataset:
(def ds-2d (tc/dataset pitch-2d-results))
ds-2d

(-> {:z (for [i (range 10)]
          (for [j (range 10)]
            (pitch-result-2d i j)))}
    tc/dataset
    (plotly/layer-surface {:=colorscale :Viridis}))

