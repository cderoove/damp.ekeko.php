(ns 
  damp.ekeko.php.astbindings
  (:refer-clojure :exclude [== type])
  (:require [clojure.core [logic :as cl]])
  (:require 
    [damp.ekeko [logic :as el]])
  (:require
    [damp.ekeko.php [ast :as ast] [bindings :as bindings]])
  (:import 
    [org.eclipse.core.runtime AssertionFailedException]
    [org.eclipse.php.core.ast.nodes Identifier Include Variable 
     TypeDeclaration StaticMethodInvocation StaticFieldAccess MethodInvocation MethodDeclaration FunctionInvocation FunctionDeclaration
     FormalParameter FieldsDeclaration FieldAccess Expression ClassInstanceCreation StaticConstantAccess NamespaceName Program])
  )



(defmacro
  ^:private
  nil-if-unresolvable
  "PDT throws an exception instead of returning nil for some of the nodes it cannot
   resolve a binding for (e.g., for variables within a closure)."
  [exp]
  `(try 
     ~exp
     (catch NullPointerException e# nil)
     (catch AssertionFailedException e# nil)))

;; The functions of one argument resolve the binding of a given node.
;; The relations of two arguments relate nodes to their bindings, and can be used in queries.

(defn
  ast|binding
  [ast]
  (nil-if-unresolvable (.resolveBinding ast)))

(defn
  ast|identifier-binding
  [?ast ?binding]
  (cl/all 
    (ast/ast|identifier ?ast)
    (cl/!= nil ?binding)
    (el/equals ?binding (ast|binding ?ast))))

(defn
  ast|namespacename-binding
  [?ast ?binding]
  (cl/all 
    (ast/ast|namespacename ?ast)
    (cl/!= nil ?binding)
    (el/equals ?binding (ast|binding ?ast))))

(defn
  ast|include-binding
  [?ast ?binding]
  (cl/all 
    (ast/ast|include ?ast)
    (cl/!= nil ?binding)
    (el/equals ?binding (ast|binding ?ast))))


(defn
  ast|variable-binding
  ([ast]
    (nil-if-unresolvable (.resolveVariableBinding ast)))
  ([?ast ?binding]
    (cl/all 
      (ast/ast|variable ?ast)
      (cl/!= nil ?binding)
      (el/equals ?binding (ast|variable-binding ?ast)))))

(defn
  ast|typedeclaration-binding|type
  ([ast]
    (nil-if-unresolvable (.resolveTypeBinding ast)))
  ([?ast ?binding]
    (cl/all 
      (ast/ast|typedeclaration ?ast)
      (cl/!= nil ?binding)
      (el/equals ?binding (ast|typedeclaration-binding|type ?ast)))))


(defn
  ast|methodinvocation-binding|method
  ([ast]
    (nil-if-unresolvable (.resolveMethodBinding ast)))
  ([?ast ?binding]
    (cl/all 
      (ast/ast|methodinvocation ?ast)
      (cl/!= nil ?binding)
      (el/equals ?binding (ast|methodinvocation-binding|method ?ast)))))

(defn
  ast|staticmethodinvocation-binding
  [?ast ?binding]
  (cl/all 
    (ast/ast|staticmethodinvocation ?ast)
    (cl/!= nil ?binding)
    (el/equals ?binding (ast|methodinvocation-binding|method ?ast))))


(defn
  ast|methodinvocation-binding|constructor
  [ast]
  (nil-if-unresolvable (.resolveConstructorBinding ast)))

(defn
  ast|classinstancecreation-binding|constructor
  [?ast ?binding]
  (cl/all 
    (ast/ast|classinstancecreation ?ast)
    (cl/!= nil ?binding)
    (el/equals ?binding (nil-if-unresolvable (.resolveConstructorBinding ^ClassInstanceCreation ?ast)))))


(defn
  ast|fieldaccess-binding
  ([ast]
    (nil-if-unresolvable (.resolveFieldBinding ast)))
  ([?ast ?binding]
    (cl/all 
      (ast/ast|fieldaccess ?ast)
      (cl/!= nil ?binding)
      (el/equals ?binding (ast|fieldaccess-binding ?ast)))))

(defn
  ast|staticfieldaccess-binding
  [?ast ?binding]
  (cl/all 
    (ast/ast|staticfieldaccess ?ast)
    (cl/!= nil ?binding)
    (el/equals ?binding (ast|fieldaccess-binding ?ast))))

(defn
  ast|staticconstantaccess-binding
  [?ast ?binding]
  (cl/all 
    (ast/ast|staticconstantaccess ?ast)
    (cl/!= nil ?binding)
    (el/equals ?binding (ast|fieldaccess-binding ?ast))))


(defn
  ast|methoddeclaration-binding
  ([ast]
    (nil-if-unresolvable (.resolveMethodBinding ast)))
  ([?ast ?binding]
    (cl/all 
      (ast/ast|methoddeclaration ?ast)
      (cl/!= nil ?binding)
      (el/equals ?binding (ast|methoddeclaration-binding ?ast)))))


(defn
  ast|functioninvocation-binding
  ([ast]
    (nil-if-unresolvable (.resolveFunctionBinding ast)))
  ([?ast ?binding]
    (cl/all 
      (ast/ast|functioninvocation ?ast)
      (cl/!= nil ?binding)
      (el/equals ?binding (ast|functioninvocation-binding ?ast)))))

(defn
  ast|functiondeclaration-binding
  [?ast ?binding]
  (cl/all 
    (ast/ast|functiondeclaration ?ast)
    (cl/!= nil ?binding)
    (el/equals ?binding (nil-if-unresolvable (.resolveFunctionBinding ^FunctionDeclaration ?ast)))))


(defn
  ast|expression-binding|type
  [?keyw ?ast ?binding]
  (cl/all
    (ast/ast|expression ?keyw ?ast)
    (cl/!= nil ?binding)
    (el/equals ?binding (nil-if-unresolvable (.resolveTypeBinding ^Expression ?ast)))))


(defn 
  fieldbindingsmethods
  [method2fieldacceslist]
  (reduce
    (fn [newmapsofar [method fieldaccesslist]]
      (assoc newmapsofar method (map (fn [access] 
                                       (try 
                                         (.resolveFieldBinding access)
                                         (catch Exception e nil)))
                                     fieldaccesslist)))
    {}
    method2fieldacceslist))
    
   

  
(defn
  ast|correctbinding
  [ast]
  (if  
    (or (instance? FieldAccess  ast) (instance? StaticConstantAccess ast) (instance? StaticFieldAccess ast))
     (ast|fieldaccess-binding ast)
     (if
       (or (instance? MethodDeclaration ast) (instance? MethodInvocation ast))
       (ast|methoddeclaration-binding ast)
       (ast|typedeclaration-binding|type ast))))
  

  