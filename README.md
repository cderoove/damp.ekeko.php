# damp.ekeko.php

Extends [Ekeko](https://github.com/cderoove/damp.ekeko) with relations for querying PHP projects in an Eclipse workspace, and with functions that compute object-oriented metrics (e.g., weighted method count, tight class cohesion) and detect design flaws (god classes and shotgun surgery) from them.

## Installation

Ekeko for PHP requires Eclipse 2026-12 or later, running on Java 25 or later. It uses the abstract syntax trees and type inference of the [PHP Development Tools](https://eclipse.dev/pdt/) (PDT) 8.4, which are installed from the Eclipse release update site if they are missing.

1. Build the update site (see below).
2. In Eclipse, select *Help > Install New Software... > Add... > Archive...* and choose the zip file in `damp.ekeko.php.repository/target/`.
3. Select *Ekeko for PHP*. The update site includes Ekeko itself.
4. Accept that the plugins are not signed, and restart Eclipse.

## Usage

1. Include a PHP project through *Ekeko > Include all Projects in Queries*.
2. Select *Ekeko > Start nREPL*, which opens the *Ekeko REPL* view.
3. Load the PHP relations, and launch a query:

        (use 'damp.ekeko.php)
        (in-ns 'damp.ekeko.php)
        (ekeko* [?class ?type] (ast|typedeclaration-type ?class ?type))

More example queries can be found at the bottom of [php.clj](damp.ekeko.php.plugin/src/damp/ekeko/php.clj). The metrics each have a namespace of their own:

    (require 'damp.ekeko.php.weightedmethodcount)
    (damp.ekeko.php.weightedmethodcount/weightedmethodcount)

The namespace `damp.ekeko.php.refusedparentrequest` is unfinished and cannot be loaded: it depends on two metrics that were never added to this repository.

## Building from source

Building requires [Maven](https://maven.apache.org) 3.9 and a JDK 25 (`JAVA_HOME`). Build Ekeko first, as it is retrieved from the local Maven repository:

    cd damp.ekeko
    mvn install -DskipTests
    cd ../damp.ekeko.php
    mvn package -DskipTests

Use `mvn verify` to run the tests as well. They open an Eclipse workbench, and therefore need a display.
