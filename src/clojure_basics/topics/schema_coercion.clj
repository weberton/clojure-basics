(ns clojure-basics.topics.schema-coercion
  (:require [schema.core :as s]
            [schema.coerce :as coerce]
            [schema.utils :as su]))

; Lição 3 — coerção: transformar dados "meio tipados" (tudo string, como
; query params HTTP ou form data) no formato que o schema espera, ANTES de
; validar. É extremamente comum em projetos legados que recebem payloads
; de fora do sistema — Java faria isso manualmente parseando cada campo;
; schema.coerce faz isso de forma declarativa, guiado pelo próprio schema.

; ---------------------------------------------------------------------------
; coerce/coercer — recebe um schema + um "matcher" de coerção, devolve uma
; função. Essa função tenta converter os valores e DEPOIS valida o resultado.
; ---------------------------------------------------------------------------

(s/defschema Person
  {:name s/Str
   :age  s/Int})

; string-coercion-matcher sabe converter strings para os tipos primitivos
; mais comuns (Int, Double, Bool, Keyword...) — pensado pra dados que chegam
; como string (ex: query params, onde tudo em uma URL é texto).
(def person-coercer (coerce/coercer Person coerce/string-coercion-matcher))

(def raw-person {:name "Alice" :age "30"})                    ; :age chegou como string

(println (person-coercer raw-person))                         ; prints {:name Alice, :age 30} — :age virou Int de verdade


; ---------------------------------------------------------------------------
; Quando a coerção falha — o resultado é um objeto de erro, não uma exceção
; ---------------------------------------------------------------------------

(def unparseable-person {:name "Alice" :age "not-a-number"})

(def coercion-result (person-coercer unparseable-person))

(println (su/error? coercion-result))                         ; prints true — "not-a-number" não virou Int, restou inválido
(println coercion-result)                                     ; prints o objeto de erro, com a explicação de qual campo falhou

; Regra prática: sempre cheque (su/error? resultado) antes de usar o
; resultado de um coercer — ele não lança exceção sozinho.


; ---------------------------------------------------------------------------
; coerce/coercer! — a versão que LANÇA exceção se o resultado final for inválido
; ---------------------------------------------------------------------------

(def person-coercer! (coerce/coercer! Person coerce/string-coercion-matcher))

(println (person-coercer! raw-person))                        ; prints {:name Alice, :age 30} — igual ao coercer, mas...

; Descomente para ver a exceção:
; (person-coercer! unparseable-person)
; -> ExceptionInfo: value does not match schema


; ---------------------------------------------------------------------------
; string-coercion-matcher também converte booleanos e keywords
; ---------------------------------------------------------------------------

(s/defschema Settings
  {:page   s/Int
   :active s/Bool})

(def settings-coercer (coerce/coercer Settings coerce/string-coercion-matcher))

(println (settings-coercer {:page "2" :active "true"}))       ; prints {:page 2, :active true}


; ---------------------------------------------------------------------------
; json-coercion-matcher — irmão do string-coercion-matcher, pensado pra dados
; que já vieram de um JSON parseado (números e booleanos já são do tipo certo,
; mas geralmente faltam coisas como keywordizar chaves). Mesma ideia, matcher
; diferente — troque coerce/string-coercion-matcher por coerce/json-coercion-matcher
; quando a origem dos dados for JSON já decodificado em vez de strings soltas.
; ---------------------------------------------------------------------------


; ---------------------------------------------------------------------------
; Exercício — coerção de um schema de filtros de busca
; ---------------------------------------------------------------------------
; O schema Filters abaixo já está pronto. Sua tarefa:
; 1. Escreva parse-filters:
;    - recebe um map "cru" (valores como string, ex: vindo de query params)
;    - usa coerce/coercer com Filters e coerce/string-coercion-matcher
;    - se o resultado for válido (su/error? retorna false), retorna o map coercido
;    - se for inválido, retorna a string "filtros inválidos"

(s/defschema Filters
  {:min-price s/Num
   :max-price s/Num
   :in-stock  s/Bool})

(def filters-coercer (coerce/coercer Filters coerce/string-coercion-matcher))

(defn parse-filters
  [raw-filters]
  (let [coercer-result (filters-coercer raw-filters)]
    (if (su/error? coercer-result)
      "Filtros inválidos"
      coercer-result))
  )

; Teste depois de implementar:
(println (parse-filters {:min-price "10" :max-price "50" :in-stock "true"}))  ; expect {:min-price 10, :max-price 50, :in-stock true}
(println (parse-filters {:min-price "abc" :max-price "50" :in-stock "true"})) ; expect "filtros inválidos"
