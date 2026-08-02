(ns clojure-basics.topics.schema-generative-testing
  (:require [clojure.test.check :as tc]
            [clojure.test.check.generators :as gen]
            [clojure.test.check.properties :as prop]
            [schema-generators.generators :as sg]
            [schema.core :as s]))

; Lição 4 — generative testing: em vez de escrever exemplos de dados à mão
; (o que tende a testar só os casos que você já pensou), usamos o próprio
; schema pra GERAR muitos valores válidos aleatórios, e testamos se uma
; propriedade (invariante) continua verdadeira pra todos eles.

; ---------------------------------------------------------------------------
; sg/generate — gera UM valor válido a partir de um schema
; ---------------------------------------------------------------------------

(s/defschema Person
  {:name s/Str
   :age  s/Int})

(println (sg/generate Person))                              ; prints um map aleatório tipo {:name "", :age -3} — sempre bate com o schema

; Repare: s/Int permite qualquer inteiro, incluindo negativos e zero — os
; valores gerados vão refletir isso. Se você quer só positivos, o schema
; precisa dizer isso explicitamente (veremos abaixo).


; ---------------------------------------------------------------------------
; sg/sample — gera VÁRIOS valores válidos de uma vez
; ---------------------------------------------------------------------------

(println (sg/sample 3 Person))                              ; prints um vetor com 3 maps, todos válidos pro schema Person


; ---------------------------------------------------------------------------
; sg/generator — devolve o gerador "cru" do test.check, pra combinar com as
; ferramentas de teste baseado em propriedades (property-based testing)
; ---------------------------------------------------------------------------

; Reaproveitando a ideia de predicado customizado da Lição 2 (s/pred), pra
; restringir os valores gerados a algo realista:
(s/defschema PositiveNum
  (s/pred pos? 'pos?))

(s/defschema PositiveInt
  (s/pred pos-int? 'pos-int?))

; sg/generator NÃO sabe gerar valores para um s/pred sozinho — ele não
; consegue "adivinhar" quais valores fazem pos? (ou qualquer predicado
; arbitrário) retornar true. Pra schemas assim, você tem que dizer
; explicitamente qual gerador do test.check usar, através de um mapa
; leaf-generators: {schema gerador, ...}. Sem isso, sg/generate/sg/sample/
; sg/generator lançam "You must provide a leaf generator for ...".
(def leaf-generators
  {PositiveInt (gen/fmap inc gen/nat)                       ; gen/nat gera 0,1,2,...; inc garante sempre >= 1
   PositiveNum (gen/fmap inc gen/nat)})                     ; inteiro positivo também é um Num positivo válido

(s/defschema OrderLine
  {:price    PositiveNum
   :quantity PositiveInt})

(s/defn line-total :- s/Num
  [line :- OrderLine]
  (* (:price line) (:quantity line)))

; Uma propriedade: "não importa qual OrderLine válida eu gerar, o total
; sempre vai ser positivo" — porque price e quantity são sempre positivos.
; Repare no terceiro argumento de sg/generator: é o mapa leaf-generators.
(def line-total-always-positive
  (prop/for-all [line (sg/generator OrderLine leaf-generators)]
    (pos? (line-total line))))

(println (tc/quick-check 100 line-total-always-positive))   ; expect um map com :result true — rodou 100 casos gerados, nenhum quebrou a propriedade

; tc/quick-check roda a propriedade N vezes (100, nesse caso) com dados
; diferentes gerados a cada rodada. Se algum caso falhar, o resultado inclui
; o valor exato que quebrou (:fail) e uma versão minimizada dele (:shrunk) —
; o test.check tenta simplificar o contraexemplo pro menor caso que ainda falha.


; ---------------------------------------------------------------------------
; Exercício — testar uma propriedade real com dados gerados
; ---------------------------------------------------------------------------
; O schema Discount abaixo já está pronto: um preço original (PositiveNum)
; e um percentual de desconto que vai de 0 a 100 (usamos s/pred pra isso).
; Sua tarefa:
; 1. Escreva final-price:
;    - recebe um map Discount
;    - retorna o preço já com o desconto aplicado:
;      original-price - (original-price * discount-percent / 100)
; 2. Escreva a propriedade final-price-within-bounds usando prop/for-all:
;    - gera valores de Discount via sg/generator, passando discount-leaf-generators
;      como segundo argumento (igual fizemos acima com OrderLine)
;    - verifica que (final-price discount) está sempre entre 0 e o
;      original-price (inclusive) — nunca fica negativo, nunca passa do
;      preço original
; 3. Rode (tc/quick-check 100 final-price-within-bounds) e confira :result true

(s/defschema Percent0to100
  (s/pred #(<= 0 % 100) 'percent-0-to-100))

(s/defschema Discount
  {:original-price   PositiveNum
   :discount-percent Percent0to100})

; Discount usa dois schemas baseados em s/pred (PositiveNum e Percent0to100),
; então precisamos de leaf-generators pros dois. Reaproveitamos o de
; PositiveNum já definido acima e acrescentamos o de Percent0to100 —
; gen/choose gera um inteiro dentro de um intervalo fechado [min, max].
(def discount-leaf-generators
  (assoc leaf-generators Percent0to100 (gen/choose 0 100)))

(defn final-price
  [discount]
  (- (:original-price discount) (* (:original-price discount) (/ (:discount-percent discount) 100)))
  )

(def final-price-within-bounds
  (prop/for-all [discount (sg/generator Discount discount-leaf-generators)]
    (<= 0 (final-price discount) (:original-price discount)))
  )

; Teste depois de implementar (deixei comentado porque final-price-within-bounds
; ainda é nil — chamar quick-check com nil no lugar da propriedade quebra
; o carregamento do arquivo. Descomente depois de implementar os dois TODOs acima):
 (println (tc/quick-check 100 final-price-within-bounds))     ; expect um map com :result true
