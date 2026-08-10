(ns clojure-basics.review.review-2-composite
  (:require [schema.core :as s]))

; Revisão da Lição 2 — mesmo domínio da review_1 (delivery de comida),
; estendendo o Pedido básico pra um schema composto de verdade. Sem
; esqueleto pronto, de propósito.

; ---------------------------------------------------------------------------
; 1. Map schema fechado por padrão
; ---------------------------------------------------------------------------
; Defina Pedido (agora completo, com s/defschema — maps suportam metadata):
; - :id           s/Int
; - :valor        s/Num
; - :status       um s/enum com :pendente, :preparando, :saiu-para-entrega e :entregue
; - :itens        um vetor de s/Str (nomes dos itens do pedido)
; - :restaurante  um mapa aninhado: {:nome s/Str :cidade s/Str}
; Valide um pedido válido, e depois cheque (s/check, sem exceção) um com
; :status fora do enum.


; ---------------------------------------------------------------------------
; 2. s/optional-key vs s/maybe — previsão antes de rodar
; ---------------------------------------------------------------------------
; Escreva dois schemas pequenos, só pra fixar a diferença:
; - ComChaveOpcional: {(s/optional-key :observacao) s/Str}
; - ComMaybe: {:observacao (s/maybe s/Str)}
; Antes de rodar, escreva sua previsão num comentário: qual dos dois aceita
; {} (mapa vazio)? Qual aceita {:observacao nil}? Depois rode e confirme.

; minha previsão: ...
;s/optional-key -> the keys is optional.Aceita o mapa vazio.
;s/maybe -> The key is required but the value is optional. Aceita {:observacao nil}

; ---------------------------------------------------------------------------
; 3. Map aberto
; ---------------------------------------------------------------------------
; Defina PedidoWebhook: {:id s/Int, s/Keyword s/Any} — igual OpenTransaction
; da lição original, mas pro payload de um webhook de status de entrega.
; Confirme que uma chave extra não declarada não quebra a validação.


; ---------------------------------------------------------------------------
; 4. s/pred
; ---------------------------------------------------------------------------
; Defina TempoEntregaPositivo: (s/pred pos-int? 'pos-int?)
; Valide 30, e cheque -10 (sem exceção).


; ---------------------------------------------------------------------------
; 5. Exercício principal
; ---------------------------------------------------------------------------
; Defina Avaliacao (a nota que o cliente dá pro pedido depois de entregue):
; - :pedido-id  s/Int
; - :nota       um s/pred garantindo um inteiro entre 1 e 5 (inclusive)
; - :comentario OPCIONAL, s/Str
;
; Escreva descreve-avaliacao-validade:
; - recebe um map avaliacao
; - usa s/check contra Avaliacao
; - retorna "válido" se s/check voltar nil, ou a explicação do erro caso contrário

; Exercicio 1
(s/defschema Pedido
  {:id          s/Int
   :valor       s/Num
   :status      (s/enum :pendente :preparando :saiu-para-entrega :entregue)
   :itens       [s/Str]
   :restaurante {:nome   s/Str
                 :cidade s/Str}
   })

(def pedido-valido
  {:id          99
   :valor       19.90
   :status      :pendente
   :itens       ["big mac" "batata grande"]
   :restaurante {:nome   "Mc Donalds"
                 :cidade "Miami"}})

(def pedido-com-status-invalido
  {:id          99
   :valor       19.90
   :status      :perdido
   :itens       ["big mac" "batata grande"]
   :restaurante {:nome   "Mc Donalds"
                 :cidade "Miami"}})

(println (s/validate Pedido pedido-valido))
(println (s/check Pedido pedido-com-status-invalido))

(println "----- Exercicio 2 -----")

;Exercicio 2
(s/defschema ComChaveOpcional
  {(s/optional-key :observacao) s/Str})

(s/defschema ComMaybe
  {:observacao (s/maybe s/Str)})

(def observacao-key-vazia
  {})

(def observacao-key-preenchida
  {:observacao nil})


(println (s/check ComChaveOpcional observacao-key-vazia))   ;valido
(println (s/check ComChaveOpcional observacao-key-preenchida)) ;Imprime erro porque o valor nao é uma string

(println (s/check ComMaybe observacao-key-vazia))           ; erro — :observacao é obrigatória e está faltando
(println (s/check ComMaybe observacao-key-preenchida))

;Exercicio 3
(println "------ Exercício 3 ------")
(s/defschema PedidoWebhook {
                            :id       s/Int
                            s/Keyword s/Any})

(def pedido-webhook-request {
                             :id       99
                             :metadata "abcde"
                             })

(println (s/check PedidoWebhook pedido-webhook-request))    ;retorna nil

;Exercicio 4
(s/defschema TempoEntregaPositivo
  (s/pred pos-int? 'pos-int))


(println (s/validate TempoEntregaPositivo 30))
(println (s/check TempoEntregaPositivo -10))

;Exercicio 5

(s/defschema NotaValida
  (s/pred #(<= 1 % 5) 'nota-esta-entre-1-e-5?))


(s/defschema Avaliacao
  {:pedido-id s/Int
   :nota NotaValida
   (s/optional-key :comentario) s/Str})

(def avaliacao-valida
  {:pedido-id 99
   :nota 4
   :comentario "Muito bom"})

(def avaliacao-valida-sem-comentario
  {:pedido-id 99
   :nota 4})

(def avaliacao-valida-invalid
  {:pedido-id 99
   :nota 0})

(println (s/validate Avaliacao avaliacao-valida))
(println (s/validate Avaliacao avaliacao-valida-sem-comentario))
(println (s/check Avaliacao avaliacao-valida-invalid))


(defn descreve-avaliacao-validade
  [avaliacao]
  (let [msg (s/check Avaliacao avaliacao)]
    (if (nil? msg)
      "válido"
      msg)))

(println (descreve-avaliacao-validade avaliacao-valida))
(println (descreve-avaliacao-validade avaliacao-valida-invalid))