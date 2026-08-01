(ns clojure-basics.challenges.challenge-11)

; Challenge: recursive number cruncher
; Concepts: recursion, loop/recur
; A grab bag of small classics, each naturally recursive. Use loop/recur for
; all of them — see topics/recursion.clj for the pattern (loop sets initial
; bindings, recur jumps back with updated values, no growing call stack).
;
; Requirements:
; 1. Write count-down using loop/recur:
;    - takes a positive number n
;    - returns a vector counting down from n to 1, e.g. n=5 -> [5 4 3 2 1]
; 2. Write sum-digits using loop/recur:
;    - takes a positive number n
;    - returns the sum of its digits, e.g. 12345 -> 15
;    - (hint: quot and rem split off digits one at a time — n=123, (rem n 10)
;       is the last digit, (quot n 10) is the rest)
; 3. Write power using loop/recur:
;    - takes a base and a non-negative integer exponent
;    - returns base raised to that exponent, e.g. (power 2 10) -> 1024
; 4. Write fibonacci using loop/recur:
;    - takes a count n
;    - returns a vector of the first n Fibonacci numbers, e.g.
;      (fibonacci 8) -> [0 1 1 2 3 5 8 13]
; 5. Call each function below and check the printed results against the comments

(defn count-down
  "Returns a vector counting down from n to 1."
  [n]
  nil ; TODO: implement
  )

(defn sum-digits
  "Returns the sum of the digits of n."
  [n]
  nil ; TODO: implement
  )

(defn power
  "Returns base raised to the given exponent."
  [base exp]
  nil ; TODO: implement
  )

(defn fibonacci
  "Returns a vector of the first n Fibonacci numbers."
  [n]
  nil ; TODO: implement
  )

; Try it out once implemented:
(println (count-down 5))                                     ; expect [5 4 3 2 1]
(println (sum-digits 12345))                                 ; expect 15
(println (power 2 10))                                        ; expect 1024
(println (fibonacci 8))                                       ; expect [0 1 1 2 3 5 8 13]