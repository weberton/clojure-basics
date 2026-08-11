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
; s/constrained — a ferramenta certa pra restringir um schema que já existe
; ---------------------------------------------------------------------------
; s/constrained pega um schema-base e adiciona uma condição extra, checada
; DEPOIS que o schema-base já validou. Diferença pra s/pred (Lição 2): s/pred
; é um predicado solto, sem nenhum tipo por trás; s/constrained embrulha um
; schema de verdade (aqui, s/Num e s/Int).

(s/defschema PositiveNum
  (s/constrained s/Num pos? 'pos?))

(s/defschema PositiveInt
  (s/constrained s/Int pos-int? 'pos-int?))

(s/defschema OrderLine
  {:price    PositiveNum
   :quantity PositiveInt})

; Previsão antes de rodar: você acha que (sg/sample 5 OrderLine) vai
; funcionar direto, ou vai pedir um leaf-generators manual (igual a Lição 2
; te ensinou a esperar de qualquer schema com predicado)?

(println (sg/sample 5 OrderLine))                           ; confira sua previsão

; Se funcionou sem leaf-generators, é porque s/constrained NÃO cria um
; "leaf" opaco pro schema-generators. Por baixo dos panos, s/constrained
; compila pra um VariantSpec (o mesmo tipo de spec que s/conditional usa,
; se você já viu a Lição 5) com UMA única opção: o schema-base (s/Num ou
; s/Int, que o schema-generators já sabe gerar sozinho) mais uma checagem
; extra depois. Ou seja: ele gera um s/Num normal, e filtra com pos? por
; cima — sem precisar que você ensine "como gerar um s/Num" do zero, porque
; isso o schema-generators já sabe fazer.
;
; Ressalva importante: isso não é mágica. Por baixo, o filtro ainda usa
; gen/such-that (a mesma técnica de "gera e descarta se não bater"), com um
; número limitado de tentativas. Se a condição extra for muito restritiva
; ou "rara" em relação ao schema-base (ex: "só números pares" tem 50% de
; chance, mas "só números primos" fica bem mais raro conforme o valor
; cresce), a geração ainda pode falhar por esgotar as tentativas. s/constrained
; resolve o problema de "não tem gerador nenhum" (o erro que a Lição 2 te
; ensinou), não o problema de "o filtro é ineficiente".

(s/defn line-total :- s/Num
  [line :- OrderLine]
  (* (:price line) (:quantity line)))

; Uma propriedade: "não importa qual OrderLine válida eu gerar, o total
; sempre vai ser positivo" — porque price e quantity são sempre positivos.
; Repare: sg/generator SEM terceiro argumento nenhum — não precisa de
; leaf-generators.
(def line-total-always-positive
  (prop/for-all [line (sg/generator OrderLine)]
    (pos? (line-total line))))

(println (tc/quick-check 100 line-total-always-positive))   ; expect um map com :result true — rodou 100 casos gerados, nenhum quebrou a propriedade

; tc/quick-check roda a propriedade N vezes (100, nesse caso) com dados
; diferentes gerados a cada rodada. Se algum caso falhar, o resultado inclui
; o valor exato que quebrou (:fail) e uma versão minimizada dele (:shrunk) —
; o test.check tenta simplificar o contraexemplo pro menor caso que ainda falha.


; ---------------------------------------------------------------------------
; E o s/pred da Lição 2? Ainda existe, mas agora é o caso de exceção
; ---------------------------------------------------------------------------
; s/pred continua fazendo sentido quando NÃO existe um schema-base natural
; pra embrulhar — só uma checagem solta sobre o valor cru. Nesse caso, o
; schema-generators realmente não tem de onde gerar sozinho, e você precisa
; de leaf-generators manual (o que a Lição 2 já te ensinou a fazer):

(s/defschema Palindromo
  (s/pred #(= (seq %) (reverse (seq %))) 'palindromo?))

; Repare: mesmo com leaf-generators, um filtro "gera string aleatória e
; verifica se é palíndromo" tem chance pertíssimo de zero de acertar — é
; exatamente a ressalva de eficiência que vimos acima, só que no extremo.
; Na prática, pra esse tipo de schema você geraria o valor já "de trás pra
; frente" (um gerador escrito à mão que monta o palíndromo direto), não um
; filtro por cima de valores aleatórios soltos. Fica só como exemplo de
; quando s/pred ainda é a ferramenta certa: regra sem nenhum tipo-base óbvio.


; ---------------------------------------------------------------------------
; Exemplo completo — o Discount da versão anterior, agora com s/constrained
; ---------------------------------------------------------------------------
; Você já implementou esse exercício uma vez com s/pred (e de novo no
; challenge_13, no domínio Nubank) — a lógica de final-price e da
; propriedade não muda. O que muda é só a definição dos schemas abaixo:
; PositiveNum e Percent0to100 agora vêm de s/constrained, então
; sg/generator funciona direto, sem o leaf-generators manual que a versão
; anterior deste arquivo exigia.

(s/defschema Percent0to100
  (s/constrained s/Int #(<= 0 % 100) 'percent-0-to-100))

; Bônus pra notar: diferente do s/pred original (que não checava tipo
; nenhum antes de chamar <=), esse Percent0to100 valida s/Int PRIMEIRO. Se
; alguém passar uma string aqui, o erro vai ser uma mensagem clara de schema
; ("not an Int"), em vez de uma ClassCastException vinda do <= tentando
; comparar uma string com número. Isso é a tal "mensagem de erro melhor"
; que a docstring do constrained promete.

(s/defschema Discount
  {:original-price   PositiveNum
   :discount-percent Percent0to100})

(defn final-price
  [discount]
  (- (:original-price discount) (* (:original-price discount) (/ (:discount-percent discount) 100)))
  )

(def final-price-within-bounds
  (prop/for-all [discount (sg/generator Discount)]
    (<= 0 (final-price discount) (:original-price discount)))
  )

; Teste depois de implementar (deixei comentado porque final-price-within-bounds
; ainda é nil — chamar quick-check com nil no lugar da propriedade quebra
; o carregamento do arquivo. Descomente depois de implementar os dois TODOs acima):
 (println (tc/quick-check 100 final-price-within-bounds))     ; expect um map com :result true
