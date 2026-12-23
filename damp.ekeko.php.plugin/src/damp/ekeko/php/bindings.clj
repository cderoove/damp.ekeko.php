(ns damp.ekeko.php.bindings
  (:refer-clojure :exclude [== type])
  (:require [clojure.core [logic :as cl]])
  (:require 
    [damp.ekeko [logic :as el]])
  (:import 
    [org.eclipse.php.core.ast.nodes IBinding]))
   
(defn 
  binding|element
  [binding]
   (.getPHPElement binding))

(defn
  binding|declaringclass
  [binding]
  (.getDeclaringClass binding))


(defn 
  binding-element
  "Relation between a given binding and the DLTK model element it stands for."
  [?ibinding ?imodelelement]
  (cl/all
    (el/v+ ?ibinding)
    (cl/!= nil ?imodelelement)
    (el/equals ?imodelelement (binding|element ?ibinding))))
