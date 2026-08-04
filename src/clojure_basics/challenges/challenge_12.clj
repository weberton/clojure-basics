(ns clojure-basics.challenges.challenge-12
  (:require [schema.core :as s]
            [schema.coerce :as coerce]
            [schema.utils :as su]))

; Challenge 12 — reteemar a Lição 3 (schema_coercion.clj) pro domínio
; Nubank: payloads de transação chegando como strings (ex: webhook de uma
; adquirente/gateway de pagamento), precisando de coerção pros tipos certos
; antes de validar. Você já implementou essa lição inteira uma vez — a ideia
; aqui é reproduzir os mesmos conceitos de memória, num domínio novo.

; ---------------------------------------------------------------------------
; Parte 1 — CardTransaction
; ---------------------------------------------------------------------------
; 1. Defina CardTransaction: {:merchant s/Str :amount s/Int}
;    (troque o def abaixo por s/defschema depois de escrever o map de verdade)
(s/defschema CardTransaction
  {:merchant s/Str
   :amount s/Int})

; 2. Crie um coercer pra CardTransaction usando coerce/string-coercion-matcher
(def card-transaction-coercer (coerce/coercer CardTransaction coerce/string-coercion-matcher))

; 3. Teste com um map "cru", tipo {:merchant "Uber" :amount "45"} — :amount
;    deve virar Int de verdade depois da coerção
 (println (card-transaction-coercer {:merchant "Uber" :amount "45"}))

; 4. Agora um caso inválido: {:merchant "Uber" :amount "quarenta e cinco"}.
;    Use su/error? pra confirmar que o resultado é um erro, sem lançar exceção
 (println (su/error? (card-transaction-coercer {:merchant "Uber" :amount "quarenta e cinco"})))


; ---------------------------------------------------------------------------
; Parte 2 — PaymentStatus (coerção de booleano)
; ---------------------------------------------------------------------------
; 5. Defina PaymentStatus: {:installments s/Int :approved s/Bool}
(s/defschema PaymentStatus
  {:installments s/Int
   :approved s/Bool})

(def payment-status-coercer (coerce/coercer PaymentStatus coerce/string-coercion-matcher))

; 6. Teste a coerção de booleano com {:installments "2" :approved "true"}
 (println (payment-status-coercer {:installments "2" :approved "true"}))


; ---------------------------------------------------------------------------
; Parte 3 — Exercício final: TransactionFilters
; ---------------------------------------------------------------------------
; 7. Defina TransactionFilters: {:min-amount s/Num :max-amount s/Num :approved-only s/Bool}
(s/defschema TransactionFilters
  {:min-amount s/Num
   :max-amount s/Num
   :approved-only s/Bool})

(def transaction-filter-coercer (coerce/coercer TransactionFilters coerce/string-coercion-matcher))

; 8. Escreva parse-transaction-filters:
;    - recebe um map "cru" (valores como string, ex: vindo de query params)
;    - usa coerce/coercer com TransactionFilters e coerce/string-coercion-matcher
;    - se o resultado for válido (su/error? retorna false), retorna o map coercido
;    - se for inválido, retorna a string "filtros inválidos"
(defn parse-transaction-filters
  [raw-filters]
  (let [coercer-filter (transaction-filter-coercer raw-filters)]
    (if (su/error? coercer-filter)
      "filtros inválidos"
      coercer-filter))
  )

; Teste depois de implementar:
 (println (parse-transaction-filters {:min-amount "10" :max-amount "500" :approved-only "true"}))  ; expect map coercido
 (println (parse-transaction-filters {:min-amount "abc" :max-amount "500" :approved-only "true"}))  ; expect "filtros inválidos"
