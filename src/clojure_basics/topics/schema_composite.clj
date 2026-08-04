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

(s/defschema Transaction
  {:id                            s/Int
   :description                   s/Str
   :amount                        s/Num
   :category                      (s/enum :groceries :travel :services :transfer)
   (s/optional-key :installments) s/Int
   :tags                          [s/Str]
   :merchant                      {:name s/Str
                                    :city s/Str}})

; s/defschema funciona aqui sem problema — maps SUPORTAM metadata,
; diferente das classes Java cruas da Lição 1.

(def valid-transaction
  {:id          1001
   :description "Compra no mercado"
   :amount      89.9
   :category    :groceries
   :tags        ["debito" "essencial"]
   :merchant    {:name "Supermercado Bom Preço" :city "São Paulo"}})

(println (s/validate Transaction valid-transaction))         ; prints o próprio map — passou (repare: sem :installments, e tudo bem, é opcional)

; Agora um inválido: categoria fora do enum
(def invalid-transaction (assoc valid-transaction :category :leisure))

(println (s/check Transaction invalid-transaction))          ; prints a explicação do erro em :category, sem lançar exceção


; ---------------------------------------------------------------------------
; s/optional-key — a CHAVE pode estar ausente do map
; ---------------------------------------------------------------------------

(println (s/check Transaction (assoc valid-transaction :installments 3))) ; prints nil — :installments presente e válido, passou
(println (s/check Transaction (dissoc valid-transaction :installments)))  ; prints nil — :installments ausente, também passou (é opcional)


; ---------------------------------------------------------------------------
; s/maybe vs s/optional-key — pegadinha clássica
; optional-key: a CHAVE pode faltar no map
; s/maybe: a CHAVE deve estar presente, mas o VALOR pode ser nil
; ---------------------------------------------------------------------------

(s/defschema WithOptionalKey
  {(s/optional-key :card-nickname) s/Str})

(s/defschema WithMaybe
  {:card-nickname (s/maybe s/Str)})

(println (s/check WithOptionalKey {}))                      ; prints nil — chave ausente, ok (é opcional)
(println (s/check WithOptionalKey {:card-nickname nil}))    ; prints erro — chave presente mas nil não é s/Str

(println (s/check WithMaybe {:card-nickname nil}))          ; prints nil — nil é aceito, maybe permite
(println (s/check WithMaybe {}))                            ; prints erro — chave é obrigatória e está faltando


; ---------------------------------------------------------------------------
; Map "aberto" — permitir chaves extras não declaradas
; Útil pra payloads externos onde você só quer validar os campos que importam
; (ex: um webhook de uma adquirente/gateway de pagamento)
; ---------------------------------------------------------------------------

(s/defschema OpenTransaction
  {:id       s/Int
   s/Keyword s/Any})                                        ; qualquer outra chave-keyword, com qualquer valor

(println (s/check OpenTransaction {:id 1 :gateway-metadata "ok"})) ; prints nil — chave extra permitida


; ---------------------------------------------------------------------------
; s/pred — predicado customizado quando os schemas prontos não bastam
; ---------------------------------------------------------------------------

(s/defschema PositiveInstallments
  (s/pred pos-int? 'pos-int?))                              ; segundo arg é só o nome pra mensagens de erro

(println (s/validate PositiveInstallments 5))                ; prints 5
(println (s/check PositiveInstallments -5))                  ; prints a explicação do erro — falhou o predicado pos-int?


; ---------------------------------------------------------------------------
; Exercício — juntar tudo num schema de fatura (invoice)
; ---------------------------------------------------------------------------
; 1. Defina um schema `Invoice` com:
;    - :invoice-id    s/Int
;    - :cardholder    s/Str
;    - :transactions  um vetor de s/Str (descrições das transações)
;    - :status        um s/enum com :open, :closed e :paid
;    - :notes         OPCIONAL, s/Str (use s/optional-key)
; 2. Escreva describe-invoice-validity:
;    - recebe um map `invoice`
;    - usa s/check contra o schema Invoice
;    - retorna a string "válido" se s/check voltar nil,
;      ou a explicação do erro (o que s/check retornou) caso contrário

; def funciona bem aqui. Se preferir, troque para s/defschema depois de
; substituir o nil por um map schema de verdade (maps suportam metadata,
; então não vai bater no mesmo erro da Lição 1) — não é obrigatório, é só
; para mensagens de erro mais bonitas.
(def Invoice
  {:invoice-id               s/Int
   :cardholder               s/Str
   :transactions             [s/Str]
   :status                   (s/enum :open :closed :paid)
   (s/optional-key :notes)   s/Str}
  )

(defn describe-invoice-validity
  [invoice]
  (let [msg (s/check Invoice invoice)]
    (if (nil? msg)
      "Válido"
      msg))
  )

; Teste depois de implementar:
(def sample-invoice
  {:invoice-id   42
   :cardholder   "Weberton"
   :transactions ["Uber" "Supermercado" "Netflix"]
   :status       :open})

(println (describe-invoice-validity sample-invoice))            ; expect "válido"
(println (describe-invoice-validity (assoc sample-invoice :status :overdue))) ; expect a explicação do erro em :status
