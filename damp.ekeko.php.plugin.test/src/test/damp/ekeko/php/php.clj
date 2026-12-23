(ns 
  ^{:doc "Test suite for the PHP relations and metrics of Ekeko."}
  test.damp.ekeko.php.php
  (:refer-clojure :exclude [== type])
  (:require 
    [clojure.string]
    [clojure.core.logic :as l]
    [test.damp [ekeko :as test]]
    [damp.ekeko]
    [damp.ekeko [gui :as gui] [logic :as el]]
    [damp.ekeko.workspace [workspace :as ws]]
    [damp.ekeko.php]
    [damp.ekeko.php 
     [ast :as ast]
     [astnode :as astnode]
     [astbindings :as astbindings]
     [aststructure :as aststructure]
     [accestoforeigndata :as atfd]
     [averagemethodweight :as amw]
     [changingclasses :as cc]
     [changingmethods :as cm]
     [godclass :as godclass]
     [numberofmethods :as nom]
     [numberofprotectedmembers :as nprotm]
     [shotgunsurgery :as shotgunsurgery]
     [tightclasscohesion :as tcc]
     [weightedmethodcount :as wmc]])
  (:import 
    [org.eclipse.php.core.ast.nodes Expression ReturnType]
    [damp.ekeko.php.plugin PHPLabelProvider])
  (:use clojure.test))

(def projectname "TestCase-PHP")

(defn- 
  names
  "Source text of each node in a collection of nodes."
  [nodes]
  (set (map astnode/node-string|source nodes)))

(defn-
  named
  "Replaces the class declaration nodes of a metric by their names."
  [metric]
  (into {} (for [[node value] metric]
             [(-> node .getName .getName) value])))


;; AST relations

(deftest
  ^{:doc "All files are parsed without errors, including those with PHP 8 syntax."}
  parses
  (is (= 3 (count (damp.ekeko/ekeko [?p] (ast/ast|program ?p)))))
  (is (empty? (damp.ekeko/ekeko [?e] (ast/ast :ASTError ?e))))
  (doseq [kind [:EnumDeclaration :MatchExpression :ArrowFunctionDeclaration :AsCallableExpression
                :PropertyHook :AttributeGroup :TraitAlias :AnonymousClassDeclaration :DNFType]]
    (is (seq (damp.ekeko/ekeko [?ast] (ast/ast kind ?ast))) kind)))

(deftest
  reification-ast
  (test/nonemptytuples-are
    (damp.ekeko/ekeko [?kind ?ast] (ast/ast ?kind ?ast))
    (damp.ekeko/ekeko [?kind ?ast] (ast/ast ?kind ?ast) (ast/ast ?kind ?ast))))

(deftest
  ^{:doc "Every node can be reached from its program, through properties whose values can be retrieved."}
  reification-has
  ;the :returnType of a function is the name of the type, rather than the ReturnType node around it
  (is (= (set (remove (partial instance? ReturnType) (astnode/asts)))
         (into #{} (mapcat (fn [[p]] (filter astnode/ast? (cons p (astnode/nodeorvalue-offspring p)))) 
                           (damp.ekeko/ekeko [?p] (ast/ast|program ?p))))))
  (doseq [node (astnode/asts)]
    (is (map? (astnode/node-ekeko-prop2val node)))))

(deftest
  ^{:doc "Tests has/3 with only its last argument bound."}
  reification-has-owner
  (doseq [[owner child] (damp.ekeko/ekeko [?owner ?child] 
                                          (l/fresh [?p ?q ?node]
                                            (ast/ast :MethodDeclaration ?node)
                                            (ast/has ?p ?node ?child)
                                            (ast/has ?q ?owner ?child)))]
    (is (= owner (astnode/owner child)))))

(deftest
  expressions
  (let [expressions (map second (damp.ekeko/ekeko [?k ?e] (ast/ast|expression ?k ?e)))]
    (is (= (set (filter (partial instance? Expression) (astnode/asts)))
           (set expressions)))
    (is (seq (damp.ekeko/ekeko [?k ?e] 
                               (ast/ast :FunctionInvocation ?e)
                               (ast/ast|expression ?k ?e))))))

(deftest
  printing
  (is (= #{"greet('world')" "label()" "strlen($rectangle->label())"}
         (names (map first (damp.ekeko/ekeko [?i] 
                                             (ast/ast :FunctionInvocation ?i)
                                             (el/equals "functions.php" (-> ?i .getRoot .getSourceModule .getElementName)))))))
  (let [[printer] (astnode/class-by-name "Printer")]
    (is (= (clojure.string/replace 
             "class Printer { private $last; public function show(Rectangle $r) {
                $this->last = $r->width . 'x' . $r->height; return $r->label(); } }"
             #"\s" "")
           (clojure.string/replace (astnode/node-string|source printer) #"\s" ""))))
  (let [provider (PHPLabelProvider.)]
    (doseq [node (astnode/asts)]
      (is (string? (.getText provider node)))
      (doseq [value (astnode/node-propertyvalues node)]
        (is (string? (.getText provider value)))))))


;; Bindings

(deftest
  expression-types
  (is (contains? (set (for [[e t] (damp.ekeko/ekeko [?e ?t] (l/fresh [?k] (aststructure/ast|expression-type ?k ?e ?t)))] 
                        [(astnode/node-string|source e) (.getElementName t)]))
                 ["$rectangle" "Rectangle"])))

(deftest
  typedeclaration-types
  (let [tuples (damp.ekeko/ekeko [?d ?t] (aststructure/ast|typedeclaration-type ?d ?t))]
    (is (= #{"Shape" "NamedShape" "Rectangle" "Printer" "Marker" "Suit" "Counts" "Logs" "Deck"}
           (set (map (fn [[_ t]] (.getElementName t)) tuples))))
    (doseq [[_ type] tuples]
      (is (seq (damp.ekeko/ekeko [?d] (aststructure/ast|typedeclaration-type ?d type)))))))

(deftest
  invocation-bindings
  (is (= #{"greet"}
         (set (for [[i b] (damp.ekeko/ekeko [?i ?b] (astbindings/ast|functioninvocation-binding ?i ?b))
                    :when (.startsWith (astnode/node-string|source i) "greet")]
                (.getName b)))))
  (is (= #{"describe" "label"}
         (set (for [[i b] (damp.ekeko/ekeko [?i ?b] (astbindings/ast|methodinvocation-binding|method ?i ?b))]
                (.getName b)))))
  (doseq [relation [astbindings/ast|identifier-binding astbindings/ast|namespacename-binding
                    astbindings/ast|include-binding astbindings/ast|variable-binding
                    astbindings/ast|typedeclaration-binding|type astbindings/ast|staticmethodinvocation-binding
                    astbindings/ast|classinstancecreation-binding|constructor astbindings/ast|fieldaccess-binding
                    astbindings/ast|staticfieldaccess-binding astbindings/ast|staticconstantaccess-binding
                    astbindings/ast|methoddeclaration-binding astbindings/ast|functiondeclaration-binding]]
    (is (seq (damp.ekeko/ekeko [?ast ?b] (relation ?ast ?b))) relation)))


;; Metrics

(deftest
  metrics
  (is (= {"NamedShape" 3 "Rectangle" 3 "Printer" 1 "Marker" 1 "Deck" 2} (named (nom/numberofmethods))))
  (is (= {"NamedShape" 3 "Rectangle" 8 "Printer" 1} (select-keys (named (wmc/weightedmethodcount)) ["NamedShape" "Rectangle" "Printer"])))
  (is (= 1.0 (get (named (amw/averagemethodweight)) "NamedShape")))
  (is (= {"NamedShape" 3 "Rectangle" 0 "Printer" 0} (select-keys (named (nprotm/numberofprotectedmembers)) ["NamedShape" "Rectangle" "Printer"])))
  (is (= {"NamedShape" 0 "Printer" 2} (select-keys (named (atfd/accesstoforeigndata)) ["NamedShape" "Printer"])))
  (is (= {"Printer" 0 "NamedShape" 2/3} (select-keys (named (tcc/tightclasscohesion)) ["NamedShape" "Printer"])))
  (let [label (first (astnode/method-by-name "label"))]
    (is (= 2 (get (cm/changingmethods) label)))
    (is (pos? (get (cc/changingclasses) label))))
  (is (empty? (godclass/godclass)))
  (is (empty? (shotgunsurgery/shotgunsurgery))))


;; Graphical user interface

(deftest
  query-view
  (let [view (promise)]
    (.syncExec (org.eclipse.swt.widgets.Display/getDefault)
      (fn []
        (deliver view (gui/open-barista-results-viewer* "query" ['?m] 
                                                        (damp.ekeko/ekeko [?m] (ast/ast :MethodDeclaration ?m)) 0 1))))
    (is (instance? baristaui.views.queryResult.QueryView @view))))


;; Changes to the workspace

(deftest
  ^{:doc "Query results follow the changes that are made to a file."}
  incremental
  (let [file (.getFile (ws/workspace-project-named projectname) "src/added.php")
        contents (fn [s] (java.io.ByteArrayInputStream. (.getBytes s)))
        functions (fn []
                    (ws/workspace-wait-for-builds-to-finish)
                    (sort (filter (fn [name] (.startsWith name "added"))
                                  (map (fn [[f]] (-> f .getFunctionName .getName))
                                       (damp.ekeko/ekeko [?f] (ast/ast :FunctionDeclaration ?f))))))]
    (try
      (is (= [] (functions)))
      (.create file (contents "<?php function added1() {} function added2() {}") true nil)
      (is (= ["added1" "added2"] (functions)))
      (.setContents file (contents "<?php function added1() {}") true false nil)
      (is (= ["added1"] (functions)))
      (.delete file true nil)
      (is (= [] (functions)))
      (finally
        (when (.exists file)
          (.delete file true nil))))))


(deftest
  test-suite
  (parses)
  (reification-ast)
  (reification-has)
  (reification-has-owner)
  (expressions)
  (printing)
  (expression-types)
  (typedeclaration-types)
  (invocation-bindings)
  (metrics)
  (query-view)
  (incremental))

(defn 
  test-ns-hook 
  [] 
  (test/with-ekeko-disabled 
    (fn [] (test/against-project-named projectname false test-suite))))
