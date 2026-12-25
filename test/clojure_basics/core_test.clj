(ns clojure-basics.core-test
  (:require [clojure.test :refer :all]
            [clojure-basics.core :refer :all]))

(deftest main-prints-greeting
  (testing "-main prints Hello, World!"
    (is (= "Hello, World!\n" (with-out-str (-main))))))
