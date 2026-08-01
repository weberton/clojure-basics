(ns clojure-basics.topics.schema-composite
  (:require [schema.core :as s]))

; Lição 2 — schemas compostos: maps, chaves opcionais, enum, maybe, vetores
; e predicados customizados. Isso é o que você realmente usa no dia a dia
; pra descrever payloads, respostas de API, configs, etc.

; ---------------------------------------------------------------------------
; Map schema básico — {:chave Schema, ...}
; Por padrão, TODAS as chaves são obrigatórias e o map é FECHADO: chaves
; extras que não estão no schema fazem a validação falhar.
; ---------------------------------------------------------------------------

(s/defschema Product
  {:id                        s/Int
   :name                      s/Str
   :price                     s/Num
   :category                  (s/enum :electronics :books :clothing)
   (s/optional-key :discount) s/Num
   :tags                      [s/Str]
   :dimensions                {:width  s/Num
                               :height s/Num}})

; s/defschema funciona aqui sem problema — maps SUPORTAM metadata,
; diferente das classes Java cruas da Lição 1.

(def valid-product
  {:id         1
   :name       "Clojure Mug"
   :price      19.9
   :category   :books
   :tags       ["clojure" "merch"]
   :dimensions {:width 10 :height 12}})

(println (s/validate Product valid-product))                ; prints o próprio map — passou (repare: sem :discount, e tudo bem, é opcional)

; Agora um inválido: categoria fora do enum
(def invalid-product (assoc valid-product :category :furniture))

(println (s/check Product invalid-product))                 ; prints a explicação do erro em :category, sem lançar exceção


; ---------------------------------------------------------------------------
; s/optional-key — a CHAVE pode estar ausente do map
; ---------------------------------------------------------------------------

(println (s/check Product (assoc valid-product :discount 5.0))) ; prints nil — :discount presente e válido, passou
(println (s/check Product (dissoc valid-product :discount))) ; prints nil — :discount ausente, também passou (é opcional)


; ---------------------------------------------------------------------------
; s/maybe vs s/optional-key — pegadinha clássica
; optional-key: a CHAVE pode faltar no map
; s/maybe: a CHAVE deve estar presente, mas o VALOR pode ser nil
; ---------------------------------------------------------------------------

(s/defschema WithOptionalKey
  {(s/optional-key :nickname) s/Str})

(s/defschema WithMaybe
  {:nickname (s/maybe s/Str)})

(println (s/check WithOptionalKey {}))                      ; prints nil — chave ausente, ok (é opcional)
(println (s/check WithOptionalKey {:nickname nil}))         ; prints erro — chave presente mas nil não é s/Str

(println (s/check WithMaybe {:nickname nil}))               ; prints nil — nil é aceito, maybe permite
(println (s/check WithMaybe {}))                            ; prints erro — chave é obrigatória e está faltando


; ---------------------------------------------------------------------------
; Map "aberto" — permitir chaves extras não declaradas
; Útil pra payloads externos onde você só quer validar os campos que importam
; ---------------------------------------------------------------------------

(s/defschema OpenProduct
  {:id       s/Int
   s/Keyword s/Any})                                        ; qualquer outra chave-keyword, com qualquer valor

(println (s/check OpenProduct {:id 1 :whatever-extra-field "ok"})) ; prints nil — chave extra permitida


; ---------------------------------------------------------------------------
; s/pred — predicado customizado quando os schemas prontos não bastam
; ---------------------------------------------------------------------------

(s/defschema PositiveInt
  (s/pred pos-int? 'pos-int?))                              ; segundo arg é só o nome pra mensagens de erro

(println (s/validate PositiveInt 5))                        ; prints 5
(println (s/check PositiveInt -5))                          ; prints a explicação do erro — falhou o predicado pos-int?


; ---------------------------------------------------------------------------
; Exercício — juntar tudo num schema de pedido (order)
; ---------------------------------------------------------------------------
; 1. Defina um schema `Order` com:
;    - :order-id     s/Int
;    - :customer     s/Str
;    - :items        um vetor de s/Str (nomes dos itens)
;    - :status       um s/enum com :pending, :shipped e :delivered
;    - :notes        OPCIONAL, s/Str (use s/optional-key)
; 2. Escreva describe-order-validity:
;    - recebe um map `order`
;    - usa s/check contra o schema Order
;    - retorna a string "válido" se s/check voltar nil,
;      ou a explicação do erro (o que s/check retornou) caso contrário

; def funciona bem aqui. Se preferir, troque para s/defschema depois de
; substituir o nil por um map schema de verdade (maps suportam metadata,
; então não vai bater no mesmo erro da Lição 1) — não é obrigatório, é só
; para mensagens de erro mais bonitas.
(def Order
  {:order-id               s/Int
   :customer               s/Str
   :items                  [s/Str]
   :status                 (s/enum :pending :shipped :delivered)
   (s/optional-key :notes) s/Str}
  )

(defn describe-order-validity
  [order]
  (let [msg (s/check Order order)]
    (if (nil? msg)
      "Válido"
      msg))
  )

; Teste depois de implementar:
(def sample-order
  {:order-id 42
   :customer "Weberton"
   :items    ["Clojure Mug" "Sticker Pack"]
   :status   :pending})

(println (describe-order-validity sample-order))            ; expect "válido"
(println (describe-order-validity (assoc sample-order :status :cancelled))) ; expect a explicação do erro em :status
