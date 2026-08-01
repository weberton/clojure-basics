(ns clojure-basics.topics.recursion)

; Recursion — a function that calls itself to break a problem into smaller
; pieces. Clojure leans on recursion more than Java does, because the idiomatic
; alternative to a Java for-loop over mutable state is often a recursive
; function or the loop/recur pair from topics/loops.clj.

; ---------------------------------------------------------------------------
; Plain recursion — a function calling itself directly.
; This works, but each call waits on the next one to return, so it uses one
; stack frame per call. In Java this is the same tradeoff: deep plain
; recursion risks a StackOverflowError, and the JVM (which Clojure also runs
; on) does not optimize tail calls away automatically.
; ---------------------------------------------------------------------------

(defn factorial
  "Computes n! by calling itself with a smaller n each time."
  [n]
  (if (<= n 1)
    1
    (* n (factorial (dec n)))))


(println (factorial 5))                                       ; prints 120 — 5*4*3*2*1

; Try (factorial 100000) in a REPL sometime and you'll hit a StackOverflowError —
; each pending multiplication has to stay on the stack until the base case returns.


; ---------------------------------------------------------------------------
; recur — jumps back to the nearest loop or fn without growing the stack.
; Rewriting factorial with an accumulator lets recur replace the pending
; multiplication with a single updated value, so the stack never grows no
; matter how large n is. This is Clojure's answer to tail-call optimization,
; something the JVM itself doesn't provide.
; ---------------------------------------------------------------------------

(defn factorial-safe
  "Computes n! using recur, so the call stack stays constant regardless of n."
  [n]
  (loop [current n
         acc 1]
    (if (<= current 1)
      acc
      (recur (dec current) (* acc current)))))

(println (factorial-safe 5))                                  ; prints 120 — same result, stack-safe
(println (factorial-safe 20))                                 ; prints 2432902008176640000 — fine even though it's much bigger


; ---------------------------------------------------------------------------
; Recursion over a collection — walking a list one element at a time.
; ---------------------------------------------------------------------------

(defn sum-list
  "Sums a collection by recursing on first/rest — not stack-safe for huge lists."
  [items]
  (if (empty? items)
    0
    (+ (first items) (sum-list (rest items)))))

(println (sum-list [1 2 3 4 5]))                               ; prints 15

; The recur version — loop tracks the remaining items and a running total
(defn sum-list-safe
  "Sums a collection using recur, so it stays stack-safe for large collections."
  [items]
  (loop [remaining items
         total 0]
    (if (empty? remaining)
      total
      (recur (rest remaining) (+ total (first remaining))))))

(println (sum-list-safe [1 2 3 4 5]))                          ; prints 15 — same result, stack-safe

; In real code, prefer reduce (topics/map_filter_reduce.clj) for this exact
; case — (reduce + items) does the same thing and is simpler to read. Manual
; recursion earns its keep when the "next state" isn't a simple accumulation,
; like walking a tree or a nested structure.