(ns clojure-basics.review.review-4-constrained
  (:require [clojure.test.check :as tc]
            [clojure.test.check.generators :as gen]
            [clojure.test.check.properties :as prop]
            [schema-generators.generators :as sg]
            [schema.core :as s]))

; Revisão da Lição 4 (versão nova, com s/constrained) — mesmo domínio das
; revisões anteriores (delivery de comida). Sem esqueleto pronto.

; ---------------------------------------------------------------------------
; 1. s/constrained básico
; ---------------------------------------------------------------------------
; Defina ValorPositivo: um s/constrained em cima de s/Num, garantindo pos?
; Defina TempoEntregaPositivo: um s/constrained em cima de s/Int, garantindo pos-int?
; (repare que já existe uma TempoEntregaPositivo via s/pred na review_2 —
; essa aqui é uma versão nova, com constrained, num namespace diferente,
; então não colide)


; ---------------------------------------------------------------------------
; 2. Previsão antes de rodar
; ---------------------------------------------------------------------------
; Defina Entrega: {:valor ValorPositivo :tempo-estimado TempoEntregaPositivo}
; Antes de rodar (sg/sample 5 Entrega): você espera que funcione direto, ou
; que peça leaf-generators? Escreva sua previsão, depois confirme.

; minha previsão: ...


; ---------------------------------------------------------------------------
; 3. Propriedade sobre a Entrega
; ---------------------------------------------------------------------------
; Escreva custo-por-minuto: recebe uma Entrega, retorna (:valor / :tempo-estimado)
; Escreva a propriedade custo-por-minuto-sempre-positivo: pra toda Entrega
; gerada (sg/generator, sem leaf-generators), o resultado de custo-por-minuto
; é sempre positivo. Rode com tc/quick-check e confira :result true.


; ---------------------------------------------------------------------------
; 4. Exercício principal — PedidoComGorjeta
; ---------------------------------------------------------------------------
; Defina Gorjeta: um s/constrained em cima de s/Num, garantindo que o valor
; está entre 0 e 30 (inclusive) — use um predicado tipo #(<= 0 % 30)
;
; Defina PedidoComGorjeta: {:valor-pedido ValorPositivo :gorjeta Gorjeta}
;
; Escreva valor-total: recebe um PedidoComGorjeta, retorna :valor-pedido + :gorjeta
;
; Escreva a propriedade valor-total-nunca-menor-que-pedido: pra todo
; PedidoComGorjeta gerado, valor-total é sempre >= :valor-pedido (a gorjeta
; nunca pode fazer o total ficar menor que o pedido original — óbvio, mas é
; o tipo de invariante boba que vale testar)
;
; Rode com tc/quick-check e confira :result true
