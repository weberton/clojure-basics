(ns clojure-basics.topics.schema-gen-let
  (:require [clojure.test.check :as tc]
            [clojure.test.check.generators :as gen]
            [clojure.test.check.properties :as prop]))

; Lição 6 — gen/let: geração condicional SEM passar pelo schema.core. Tudo
; que vimos até aqui (s/conditional, s/constrained) parte de um schema e
; deixa o schema-generators construir o gerador pra você. gen/let é o nível
; abaixo disso — test.check puro, sem nenhuma dependência de schema.core.
; Serve pra quando a lógica condicional é complexa demais pra caber
; naturalmente num schema, ou quando você quer controle fino sobre a
; distribuição dos valores gerados (algo que s/conditional/s/constrained
; não te dão).

; ---------------------------------------------------------------------------
; gen/let — igual um let normal, mas os valores vêm de geradores
; ---------------------------------------------------------------------------
; gen/let é açúcar sintático sobre gen/bind (e por baixo, gen/fmap): cada
; binding gera um valor de verdade, e bindings mais tarde podem DEPENDER do
; valor sorteado num binding anterior — isso é o que chamamos de "bind
; monádico", e é o que torna a ramificação condicional possível aqui.

(def hero-callout-gen
  (gen/let [style (gen/elements [:info :critical])
            dismiss-label (if (= style :critical)
                             (gen/fmap (fn [s] {:dismiss-label s}) gen/string-alphanumeric)
                             (gen/one-of [(gen/return {})
                                          (gen/fmap (fn [s] {:dismiss-label s}) gen/string-alphanumeric)]))]
    (merge {:description "Confira sua fatura" :style style} dismiss-label)))

(println (gen/sample hero-callout-gen 5))                   ; prints 5 maps — quando :style é :critical, sempre vem com :dismiss-label

; Repare no segundo binding: o valor de `style` (sorteado no PRIMEIRO
; binding) decide qual gerador usar no segundo. Se style for :critical, o
; :dismiss-label é sempre gerado (obrigatório). Se não, ele aparece só às
; vezes (gen/one-of entre "sem a chave" e "com a chave") — igual ao
; optional-key da Lição 2, só que expresso à mão, sem schema nenhum por
; trás validando isso depois.
;
; Diferença importante em relação a s/conditional/s/constrained: aqui NINGUÉM
; garante que o resultado bate com um schema formal — gen/let só gera o
; dado, não valida nada. Se você quer as duas coisas (gerar E garantir que
; bate com um contrato), ainda vale a pena rodar s/validate por cima do
; valor gerado, ou manter um schema.core separado só pra validação.


; ---------------------------------------------------------------------------
; Controle de distribuição — algo que schema-generators não oferece fácil
; ---------------------------------------------------------------------------
; Com gen/elements, :info e :critical saem ~50/50. Mas na vida real,
; callouts críticos são raros. gen/frequency deixa você pesar isso:

(def hero-callout-realista-gen
  (gen/let [style (gen/frequency [[9 (gen/return :info)]
                                   [1 (gen/return :critical)]])
            dismiss-label (if (= style :critical)
                             (gen/fmap (fn [s] {:dismiss-label s}) gen/string-alphanumeric)
                             (gen/return {}))]
    (merge {:description "Confira sua fatura" :style style} dismiss-label)))

(println (gen/sample hero-callout-realista-gen 10))          ; prints 10 maps — a maioria :info, poucos :critical

; s/conditional/s/constrained não têm um jeito direto de dizer "quero 90%
; de chance desse branch, 10% do outro" — eles sorteiam entre as opções de
; forma uniforme (gen/one-of por baixo). Se a distribuição realista importa
; pro seu teste, gen/let + gen/frequency é a ferramenta certa.


; ---------------------------------------------------------------------------
; gen/let se conecta com prop/for-all igual sg/generator conectava
; ---------------------------------------------------------------------------
; Não muda nada na hora de escrever a propriedade — prop/for-all não se
; importa de onde o gerador veio, só que seja um gerador de verdade:

(def hero-callout-gen-dismiss-label-matches-style
  (prop/for-all [hero hero-callout-gen]
    (= (= (:style hero) :critical)
       (contains? hero :dismiss-label))))

(println (tc/quick-check 100 hero-callout-gen-dismiss-label-matches-style)) ; expect um map com :result true


; ---------------------------------------------------------------------------
; Exercício — Refund via gen/let
; ---------------------------------------------------------------------------
; Reescreva o Refund do exercício da Lição 5 (channel :pix exige :pix-key,
; channel :bank-transfer exige :account-number), agora com gen/let puro,
; sem schema.core:
; 1. Escreva refund-gen com gen/let:
;    - primeiro binding: sorteia :method entre :pix e :bank-transfer
;      (gen/elements)
;    - segundo binding: se :method for :pix, gera um map {:pix-key ...}
;      (use gen/fmap com gen/string-alphanumeric); se for :bank-transfer,
;      gera {:account-number ...}
;    - corpo: merge de {:method method} com o resultado do segundo binding
; 2. Rode (gen/sample refund-gen 5) e confira visualmente que bate

(def refund-gen
  nil ; TODO: implementar com gen/let
  )

; Teste depois de implementar:
; (println (gen/sample refund-gen 5))
