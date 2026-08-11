(ns clojure-basics.topics.schema-conditional
  (:require [clojure.test.check :as tc]
            [clojure.test.check.properties :as prop]
            [schema-generators.generators :as sg]
            [schema.core :as s]))

; Lição 5 — schemas condicionais: quando a "forma" de um mapa depende do
; valor de outro campo dele mesmo. Caso real: um mapa hero-callout onde
; :dismiss-label só é obrigatório quando :style é :critical. Isso NÃO é um
; s/pred solto no mapa inteiro — é modelado como duas "formas" possíveis de
; mapa, escolhidas por um predicado, com s/conditional (equivalente a um
; cond de schemas).

; ---------------------------------------------------------------------------
; s/conditional — testa predicados em ordem (como cond), valida contra o
; primeiro schema cujo predicado bateu
; ---------------------------------------------------------------------------

(s/defschema HeroCallout
  (s/conditional
    #(= (:style %) :critical)
    {:description   s/Str
     :style         (s/eq :critical)
     :dismiss-label s/Str}

    :else
    {:description s/Str
     :style       s/Keyword}))

; Repare: no branch :critical, fixamos :style com s/eq (só aceita ESSE valor
; exato), em vez de deixar como s/Keyword solto. Isso importa pra geração:
; por baixo dos panos, s/conditional vira um "VariantSpec", que o
; schema-generators SABE gerar sozinho (sorteia um dos branches e gera a
; partir do schema dele) — diferente do s/pred puro, que exige
; leaf-generators manual. Mas depois de gerar, ele confere se o predicado do
; branch realmente bate, tentando de novo até 10x se não bater. Se :style
; fosse só s/Keyword no branch :critical, a chance de sortear exatamente
; :critical seria baixa e a geração podia falhar depois de várias tentativas.
; Fixando com s/eq, o branch já nasce satisfazendo seu próprio predicado.

(println (sg/sample 5 HeroCallout))                            ; prints 5 maps — alguns com :dismiss-label (style :critical), outros sem


; ---------------------------------------------------------------------------
; s/if — atalho pra quando só existem dois branches (if/else)
; ---------------------------------------------------------------------------

(s/defschema HeroCalloutViaIf
  (s/if #(= (:style %) :critical)
    {:description s/Str :style (s/eq :critical) :dismiss-label s/Str}
    {:description s/Str :style s/Keyword}))


; ---------------------------------------------------------------------------
; Testando a condição com generative testing (Lição 4)
; ---------------------------------------------------------------------------

; Uma propriedade juntando tudo: "todo HeroCallout gerado tem :dismiss-label
; SE E SOMENTE SE seu :style for :critical":
(def hero-callout-dismiss-label-matches-style
  (prop/for-all [hero (sg/generator HeroCallout)]
    (= (= (:style hero) :critical)
       (contains? hero :dismiss-label))))

(println (tc/quick-check 100 hero-callout-dismiss-label-matches-style)) ; expect um map com :result true


; ---------------------------------------------------------------------------
; Exercício — sua própria condição
; ---------------------------------------------------------------------------
; O schema Notification abaixo já está pronto: quando :channel é :sms, o
; campo :phone é obrigatório; quando é :email, o campo :email-address é
; obrigatório (e o outro não aparece).
;
; Vamos construir a propriedade em 3 passos pequenos, em vez de um só bloco
; grande — cada passo é testável sozinho, sem precisar dos outros.

(s/defschema Notification
  (s/conditional
    #(= (:channel %) :sms)
    {:channel s/Keyword :phone s/Str}

    #(= (:channel %) :email)
    {:channel s/Keyword :email-address s/Str}))

; Antes de qualquer coisa, dá uma olhada em valores gerados de verdade — isso
; ajuda a enxergar o que a função vai precisar checar:
(println (sg/sample 5 Notification))

; ---------------------------------------------------------------------------
; Passo 1 — sms-notification?
; Uma função comum (sem s/pred, sem nada de schema), que recebe um mapa
; Notification já gerado e responde: "esse mapa TEM CARA de notificação por
; sms?". Regra: tem que ter a chave :phone (use contains?).
(defn sms-notification?
  [notification]
  (contains? notification :phone)
  )

; Teste manual, com mapas escritos à mão (sem gerar nada ainda) — isso te dá
; um jeito rápido de saber se a lógica do passo 1 está certa, ANTES de
; misturar com geração aleatória:
(println (sms-notification? {:channel :sms :phone "11999999999"}))   ; expect true
(println (sms-notification? {:channel :email :email-address "a@b.com"})) ; expect false


; ---------------------------------------------------------------------------
; Passo 2 — email-notification?
; Mesma ideia do passo 1, mas checando :email-address.
(defn email-notification?
  [notification]
  (contains? notification :email-address)
  )

(println (email-notification? {:channel :email :email-address "a@b.com"})) ; expect true
(println (email-notification? {:channel :sms :phone "11999999999"}))       ; expect false


; ---------------------------------------------------------------------------
; Passo 3 — juntando tudo na propriedade
; Agora que sms-notification? e email-notification? já existem e você já
; confirmou que funcionam nos testes manuais acima, a propriedade fica só
; uma decisão simples com if — "qual das duas funções eu devo checar,
; dependendo do :channel do valor gerado?":

(def notification-matches-channel
  (prop/for-all [n (sg/generator Notification)]
    (if (= (:channel n) :sms)
      (sms-notification? n)
      (email-notification? n))))

; Teste depois de implementar (deixei comentado porque notification-matches-channel
; ainda é nil — chamar quick-check com nil no lugar da propriedade quebra o
; carregamento do arquivo):
 (println (tc/quick-check 100 notification-matches-channel))  ; expect um map com :result true


; ---------------------------------------------------------------------------
; s/constrained num mapa inteiro — outra forma de resolver o mesmo problema
; ---------------------------------------------------------------------------
; s/conditional (lá em cima) resolve "campo depende de outro" duplicando a
; forma do mapa em dois branches inteiros. s/constrained resolve diferente:
; UM schema só, mais uma função extra checando a relação entre os campos
; depois que o resto já validou. Vale mais a pena quando os campos
; compartilhados são muitos — com só 2-3 campos em comum, como aqui, a
; diferença é pequena; com um mapa de 10 campos, duplicar tudo em
; s/conditional fica ruim rápido.

; Em vez de escrever a condição como uma lambda crua dentro do
; s/constrained (que fica ilegível — é fácil cair na mesma armadilha do
; "não-A-ou-B" que já vimos ser confuso), decompomos numa função nomeada,
; igual fizemos com sms-notification?/email-notification? no exercício:
(defn dismiss-label-presente-se-critical?
  [hero-callout]
  (if (= (:style hero-callout) :critical)
    (contains? hero-callout :dismiss-label)
    true))

(s/defschema HeroCalloutViaConstrained
  (s/constrained
    {:description                    s/Str
     :style                          (s/enum :info :critical)
     (s/optional-key :dismiss-label) s/Str}
    dismiss-label-presente-se-critical?
    'dismiss-label-presente-se-critical?))

; Reparou que :style usa (s/enum :info :critical) aqui, e não s/Keyword
; solto? Isso não é opcional. Se :style fosse um keyword totalmente livre,
; o gerador quase NUNCA sortearia exatamente :critical por acaso (chance
; praticamente zero) — a propriedade abaixo "passaria" sempre, mas sem
; nunca testar de verdade o caso que importa. Isso é um jeito sutil de um
; teste de propriedade mentir pra você: parece que está cobrindo o caso
; :critical, mas na prática nunca gerou um. Restringir :style a um enum
; pequeno garante que os dois casos apareçam com frequência real nos 100
; testes do quick-check.

(println (sg/sample 5 HeroCalloutViaConstrained))            ; prints 5 maps — alguns :info, alguns :critical (com :dismiss-label)

(def hero-callout-constrained-always-valid
  (prop/for-all [hero (sg/generator HeroCalloutViaConstrained)]
    (dismiss-label-presente-se-critical? hero)))

(println (tc/quick-check 100 hero-callout-constrained-always-valid)) ; expect um map com :result true
