(ns clojure-basics.challenges.challenge-13
  (:require [clojure.test.check :as tc]
            [clojure.test.check.generators :as gen]
            [clojure.test.check.properties :as prop]
            [schema-generators.generators :as sg]
            [schema.core :as s]))

; Challenge 13 — reteemar a Lição 4 (schema_generative_testing.clj) pro
; domínio Nubank: uma compra parcelada, onde o valor total tem que ser
; sempre positivo. Reproduza os conceitos de memória, num domínio novo.

; ---------------------------------------------------------------------------
; Parte 1 — sg/generate e sg/sample
; ---------------------------------------------------------------------------
; 1. Defina SimplePayment: {:merchant s/Str :amount s/Int}
;    (troque o def abaixo por s/defschema depois de escrever o map de verdade)
(s/defschema SimplePayment
  {:merchant s/Str
   :amount s/Int})

; 2. Gere um valor válido com sg/generate, e depois 3 valores com sg/sample
(println (sg/generate SimplePayment))
(println (sg/sample 3 SimplePayment))


; ---------------------------------------------------------------------------
; Parte 2 — leaf-generators + property sobre uma compra parcelada
; ---------------------------------------------------------------------------
; 3. Defina PositiveAmount: (s/pred pos? 'pos?)
(def PositiveAmount
  (s/pred pos? 'positive-number?))

; 4. Defina PositiveInstallments: (s/pred pos-int? 'pos-int?)
(def PositiveInstallments
  (s/pred pos-int? 'positive-integers?))

; 5. Lembra: sg/generator não sabe gerar valores pra um s/pred sozinho —
;    precisa de um leaf-generators explícito. Monte o mapa aqui:
;    {PositiveAmount ..., PositiveInstallments ...}
(def leaf-generators
  {PositiveAmount (gen/fmap inc gen/nat)
   PositiveInstallments (gen/fmap inc gen/nat)})

; 6. Defina Purchase: {:amount PositiveAmount :installments PositiveInstallments}
(s/defschema Purchase
  {:amount PositiveAmount
    :installments PositiveInstallments})

; 7. Escreva purchase-total: recebe uma Purchase, retorna :amount * :installments
(defn purchase-total
  [purchase]
  (* (:amount purchase) (:installments purchase))
  )

; 8. Escreva a propriedade purchase-total-always-positive: pra toda Purchase
;    gerada (via sg/generator Purchase leaf-generators), o total é sempre positivo
(def purchase-total-always-positive
  (prop/for-all [purchase-line (sg/generator Purchase leaf-generators)]
    (pos? (purchase-total purchase-line))))

; Teste depois de implementar:
(println (tc/quick-check 100 purchase-total-always-positive))  ; expect um map com :result true

; ---------------------------------------------------------------------------
; Parte 3 — Exercício final: Cashback
; ---------------------------------------------------------------------------
; 9. Defina CashbackPercent0to100: (s/pred #(<= 0 % 100) 'percent-0-to-100)
(def CashbackPercent0to100
  (s/pred #(<= 0 % 100) 'cashback-per-0-to-100))

; 10. Defina Cashback: {:transaction-amount PositiveAmount :cashback-percent CashbackPercent0to100}
(s/defschema Cashback
  {:transaction-amount PositiveAmount
   :cashback-percent CashbackPercent0to100})

; 11. Monte cashback-leaf-generators, reaproveitando leaf-generators e
;     acrescentando um gerador pra CashbackPercent0to100 (ex: gen/choose 0 100)
(def cashback-leaf-generators
  (assoc leaf-generators CashbackPercent0to100 (gen/choose 0 100)))

; 12. Escreva value-after-cashback: recebe uma Cashback, retorna
;     transaction-amount - (transaction-amount * cashback-percent / 100)
(defn value-after-cashback
  [cashback]
  (- (:transaction-amount cashback) (* (:transaction-amount cashback) (/ (:cashback-percent cashback) 100.0)))
  )

; 13. Escreva a propriedade value-after-cashback-within-bounds: pra toda
;     Cashback gerada, o valor final está sempre entre 0 e :transaction-amount
(def value-after-cashback-within-bounds
  (prop/for-all [cashback-line (sg/generator Cashback cashback-leaf-generators)]
    (<= 0 (value-after-cashback cashback-line) (:transaction-amount cashback-line)))
  )

; Teste depois de implementar:
(println (tc/quick-check 100 value-after-cashback-within-bounds))  ; expect um map com :result true
