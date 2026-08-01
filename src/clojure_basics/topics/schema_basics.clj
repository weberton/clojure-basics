(ns clojure-basics.topics.schema-basics
  (:require [schema.core :as s]))

; schema.core (Prismatic/Plumatic Schema) é uma biblioteca para descrever e
; validar a "forma" dos seus dados — tipos primitivos, maps, funções, etc.
; Pensa nela como um contrato: "esse valor deve ser uma string", "esse map
; deve ter essas chaves com esses tipos".

; ---------------------------------------------------------------------------
; Schemas primitivos — os blocos básicos
; s/Str, s/Int, s/Num, s/Bool, s/Keyword, s/Any são os schemas prontos mais comuns
; ---------------------------------------------------------------------------

(println (s/validate s/Str "hello"))                          ; prints "hello" — validou, retorna o próprio valor
(println (s/validate s/Int 42))                                ; prints 42
(println (s/validate s/Bool true))                              ; prints true

; s/validate LANÇA uma exceção se o valor não bater com o schema.
; Descomente a linha abaixo para ver o erro:
; (s/validate s/Str 42)
; -> ExceptionInfo: "Value does not match schema: (not (instance? java.lang.String 42))"


; ---------------------------------------------------------------------------
; s/check — a versão que NÃO lança exceção
; Retorna nil se passou, ou uma explicação do erro se falhou
; ---------------------------------------------------------------------------

(println (s/check s/Str "hello"))                              ; prints nil — passou
(println (s/check s/Str 42))                                   ; prints (not (instance? java.lang.String 42)) — explica o erro

(defn print-check-and-validate
  []
  (println (s/check s/Str 42))
  (println "Hello - no exceptions")
  (println (s/validate s/Int "1"))
  (println "We should not see this line."))

; Regra prática: use s/check quando você só quer inspecionar/logar o problema
; sem parar a execução; use s/validate quando um dado inválido deveria
; realmente interromper o fluxo (ex: dentro de testes, ou em fronteiras
; críticas do sistema).


; ---------------------------------------------------------------------------
; s/defschema — dá nome a um schema para reutilizar em vários lugares
; ---------------------------------------------------------------------------

; Cuidado: s/defschema tenta anexar metadata ao schema para melhorar
; mensagens de erro. Isso funciona bem para schemas compostos (maps, records),
; mas primitivos como s/Int e s/Num são, por baixo dos panos, classes Java
; cruas (s/Int = java.lang.Long, s/Num = java.lang.Number) — e uma classe
; Java não sabe carregar metadata. Tentar (s/defschema Age s/Int) lança:
; "Named schema ... must support metadata: class java.lang.Class"
;
; Para apelidar um primitivo, use def normal em vez de s/defschema:
(def Age s/Int)

(println (s/validate Age 30))                                  ; prints 30

; s/defschema volta a funcionar normalmente a partir da Lição 2, quando
; nomeamos schemas compostos (maps) — esses sim suportam metadata.


; ---------------------------------------------------------------------------
; s/defn — funções com schema nos argumentos e no retorno
; A sintaxe usa :- para anotar o tipo esperado
; ---------------------------------------------------------------------------

; (s/with-fn-validation (sum-two-numbers 1 2))
(s/defn sum-two-numbers :- s/Int
  [a :- s/Int b :- s/Int]
  (+ a b))

(s/defn double-it :- s/Int
  [x :- s/Int]
  (* x 2))

(println (double-it 21))                                       ; prints 42

; Se você chamar (double-it "21"), schema.core NÃO valida automaticamente em
; produção por padrão — a validação de s/defn só roda quando está "ligada"
; (veja s/set-fn-validation! ou s/with-fn-validation). Isso é proposital:
; em produção você não quer o custo de validar toda chamada de função; em
; desenvolvimento/teste, você liga a validação pra pegar bugs cedo.

(s/with-fn-validation
  (println (double-it 21)))                                    ; prints 42 — ainda passa, é um Int válido

; Descomente para ver a validação de s/defn pegando o erro:
; (s/with-fn-validation
;   (double-it "21"))
; -> ExceptionInfo: input schema validation failed


; ---------------------------------------------------------------------------
; Exercício rápido — fixar o que acabamos de ver
; ---------------------------------------------------------------------------
; 1. Defina um schema nomeado `Percentage` como um alias para s/Num
; 2. Escreva uma função `apply-discount` com s/defn:
;    - recebe um preço (s/Num) e um percentual de desconto (Percentage)
;    - retorna o preço já com o desconto aplicado (s/Num)
;    - fórmula: price - (price * discount / 100)
; 3. Chame a função dentro de s/with-fn-validation e confira o resultado

(def Percentage s/Num)

(s/defn apply-discount :- s/Num
  [price :- s/Num
   discount :- Percentage]
  (- price (* price (/ discount 100.0))))

; Teste depois de implementar:
(s/with-fn-validation
  (println (apply-discount 100 10)))                           ; expect 90.0
