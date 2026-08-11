(ns clojure-basics.review.review-3-coercion
  (:require [schema.core :as s]
            [schema.coerce :as coerce]
            [schema.utils :as su]))

; Revisão da Lição 3 — mesmo domínio das revisões anteriores (delivery de
; comida), agora coerção: payloads chegando como string (ex: webhook de
; status de entrega), precisando virar os tipos certos antes de validar.
; Sem esqueleto pronto, de propósito.

; ---------------------------------------------------------------------------
; 1. coerce/coercer básico
; ---------------------------------------------------------------------------
; Defina PedidoBasico: {:id s/Int :valor s/Num}
; Crie um coercer com coerce/string-coercion-matcher, e teste com um map
; "cru" tipo {:id "101" :valor "45.90"} — :id e :valor devem virar
; número de verdade depois da coerção.


; ---------------------------------------------------------------------------
; 2. Caso de erro — sem exceção
; ---------------------------------------------------------------------------
; Teste o mesmo coercer com {:id "101" :valor "quarenta e cinco"}.
; Use su/error? pra confirmar que o resultado é um erro, sem lançar exceção.


; ---------------------------------------------------------------------------
; 3. coerce/coercer! — a versão que lança exceção
; ---------------------------------------------------------------------------
; Antes de escrever: o que você espera que aconteça se chamar essa versão
; com o mesmo map inválido do item 2? Escreva sua previsão num comentário,
; depois confirme rodando (com o map válido primeiro, pra ver que funciona
; igual ao coercer normal).

; minha previsão: ... ExceptionInfo

; ---------------------------------------------------------------------------
; 4. Coerção de booleano
; ---------------------------------------------------------------------------
; Defina StatusEntrega: {:tempo-estimado s/Int :prioritario s/Bool}
; Crie o coercer e teste com {:tempo-estimado "20" :prioritario "true"}.


; ---------------------------------------------------------------------------
; 5. Exercício principal — FiltrosPedido
; ---------------------------------------------------------------------------
; Defina FiltrosPedido: {:valor-min s/Num :valor-max s/Num :apenas-entregues s/Bool}
;
; Escreva parse-filtros-pedido:
; - recebe um map "cru" (valores como string, ex: vindo de query params)
; - usa coerce/coercer com FiltrosPedido e coerce/string-coercion-matcher
; - se o resultado for válido (su/error? retorna false), retorna o map coercido
; - se for inválido, retorna a string "filtros inválidos"
;
; Teste com {:valor-min "10" :valor-max "80" :apenas-entregues "true"} (válido)
; e com {:valor-min "abc" :valor-max "80" :apenas-entregues "true"} (inválido)

(s/defschema PedidoBasico
  {:id s/Int
   :valor s/Num})

(def pedido-basico-coercer
  (coerce/coercer PedidoBasico coerce/string-coercion-matcher))

(println (pedido-basico-coercer {:id "101" :valor "14.90"}))

;Exercicio 2

(println (su/error? (pedido-basico-coercer {:id "101" :valor "quarenta e cinco"})))

; Exercicio 3

(println "Exercicio 3")

(def pedido-basico-coercer-com-excecao!
  (coerce/coercer! PedidoBasico coerce/string-coercion-matcher))

(println (pedido-basico-coercer-com-excecao! {:id "101" :valor "14.90"}))
;(println (pedido-basico-coercer-com-excecao! {:id "101" :valor "quarenta e cinco"}))


; Exercicio 4
(println "Exercicio 4")

(s/defschema StatusEntrega
  {:tempo-estimado s/Int
   :prioritario s/Bool})

(def status-entrega-coercer
  (coerce/coercer StatusEntrega coerce/string-coercion-matcher))

(println (status-entrega-coercer {:tempo-estimado "20" :prioritario "true"}))
(println (su/error? (status-entrega-coercer {:tempo-estimado "20" :prioritario "true"} )))


; ---------------------------------------------------------------------------
; 5. Exercício principal — FiltrosPedido
; ---------------------------------------------------------------------------
; Defina FiltrosPedido: {:valor-min s/Num :valor-max s/Num :apenas-entregues s/Bool}
;
; Escreva parse-filtros-pedido:
; - recebe um map "cru" (valores como string, ex: vindo de query params)
; - usa coerce/coercer com FiltrosPedido e coerce/string-coercion-matcher
; - se o resultado for válido (su/error? retorna false), retorna o map coercido
; - se for inválido, retorna a string "filtros inválidos"
;
; Teste com {:valor-min "10" :valor-max "80" :apenas-entregues "true"} (válido)
; e com {:valor-min "abc" :valor-max "80" :apenas-entregues "true"} (inválido)

(s/defschema FiltrosPedido
  {:valor-min s/Num
   :valor-max s/Num
   :apenas-entregues s/Bool})

(def filtros-pedido-parser
  (coerce/coercer FiltrosPedido coerce/string-coercion-matcher))

(def filtros-pedidos1
  {:valor-min "10"
   :valor-max "100"
   :apenas-entregues "false"})

(def filtros-pedidos-invalido
  {:valor-min "cem"
   :valor-max "100"
   :apenas-entregues "false"})

(defn parse-filtro-pedidos
  [filtro-pedidos]
  (let [resultado (filtros-pedido-parser filtro-pedidos)]
    (if (su/error? resultado)
      "filtros inválidos"
      resultado)))

(println (parse-filtro-pedidos filtros-pedidos1))
(println (parse-filtro-pedidos filtros-pedidos-invalido))