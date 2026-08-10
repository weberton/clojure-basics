(ns clojure-basics.review.review-1-basics
  (:require [schema.core :as s]))

; Revisão da Lição 1 — mesmos conceitos, domínio novo: pedidos de delivery
; de comida. Objetivo: testar se o entendimento passa de um domínio pro
; outro, não só decorou o exemplo do cartão/fatura. Sem esqueleto de função
; pronto de propósito — escreva do zero, olhando a Lição 1 só se travar de
; verdade.

; ---------------------------------------------------------------------------
; 1. Primitivos + s/validate vs s/check
; ---------------------------------------------------------------------------
; - Use s/validate pra confirmar um valor de pedido (ex: 45.9) contra s/Num,
;   e um id de pedido (ex: 1001) contra s/Int.
; - Depois use s/check com um tipo ERRADO de propósito (ex: s/Int com uma
;   string) e confirme que não lança exceção, só devolve a explicação.


; ---------------------------------------------------------------------------
; 2. s/defschema em cima de primitivo — previsão antes de rodar
; ---------------------------------------------------------------------------
; Antes de escrever qualquer código: o que você espera que aconteça se
; tentar (s/defschema DeliveryTimeMinutes s/Int)? Escreva sua previsão aqui
; num comentário. Depois rode de verdade e confira se acertou. Se der erro,
; corrija usando def puro (sem s/defschema).

; minha previsão: ...
;Para tipos primitivos devemos usar o s/def e nao o s/defschema.

; ---------------------------------------------------------------------------
; 3. s/defn simples
; ---------------------------------------------------------------------------
; Escreva add-loyalty-points com s/defn — recebe dois s/Int, retorna a soma
; (s/Int).


; ---------------------------------------------------------------------------
; 4. Exercício principal — igual estrutura da Lição 1, domínio novo
; ---------------------------------------------------------------------------
; 1. Defina DeliveryDiscountPercent como alias pra s/Num (def, não s/defschema)
; 2. Escreva apply-delivery-discount com s/defn:
;    - recebe o valor do pedido (s/Num) e um percentual de desconto (DeliveryDiscountPercent)
;    - retorna o valor final do pedido já com o desconto aplicado (s/Num)
; 3. Chame dentro de s/with-fn-validation e confira o resultado

(s/validate s/Num 45.9)
(s/validate s/Int 1001)

(s/defschema Pedido
  {:id s/Int
   :valor s/Num})


(def pedido-valido
  {:id 99
   :valor 12.90})

(def pedido-invalido
  {:id "dez"
   :valor 15.5})

(println (s/validate Pedido pedido-valido))
;(println (s/validate Pedido pedido-invalido)) ;Exception (ExceptionInfo)

(println (s/check Pedido pedido-valido)) ;nil
(println (s/check Pedido pedido-invalido)) ; print the error message - {:id (not (integer? dez))}


;Exercicio 3

(s/defn add-loyalty-points :- s/Int
  [points1 :- s/Int
   points2 :- s/Int]
  (+ points1 points2))


;Exercicio 4

(def DeliveryDiscountPercent s/Num)

(s/defn apply-delivery-discount :- s/Num
  [valor-pedido :- s/Num
   percentual-disconto :- DeliveryDiscountPercent]
  (- valor-pedido (/ (* valor-pedido percentual-disconto) 100.0 )))

(s/with-fn-validation (println (apply-delivery-discount 100 15)))
;(s/with-fn-validation (println (apply-delivery-discount "100" 50))) ; ExceptionInfo