<?php
require_once 'shapes.php';

use Shapes\Rectangle;

function greet($name) {
	return "Hello $name";
}

$rectangle = new Rectangle(2, 3);
echo greet('world');
echo strlen($rectangle->label());
