<?php
namespace Shapes;

interface Shape {
	const UNIT = 'cm';
	public function area(): float;
}

abstract class NamedShape implements Shape {
	protected $name = 'shape';
	protected $tags = [];
	private $id;

	public function __construct($name) {
		$this->name = $name;
	}

	protected function describe() {
		return $this->name . ' in ' . self::UNIT;
	}

	public function label() {
		return $this->describe();
	}
}

class Rectangle extends NamedShape {
	public $width;
	public $height;
	public static $count = 0;

	public function __construct($width, $height) {
		parent::__construct('rectangle');
		$this->width = $width;
		$this->height = $height;
		self::$count++;
	}

	public function area(): float {
		return $this->width * $this->height;
	}

	public function kind($strict) {
		if ($this->width == $this->height) {
			return 'square';
		}
		foreach ($this->tags as $tag) {
			while ($strict) {
				$strict = false;
			}
		}
		switch ($strict) {
			case 1:
				return 'one';
			case 2:
				return 'two';
		}
		return 'rectangle';
	}
}

class Printer {
	private $last;

	public function show(Rectangle $r) {
		$this->last = $r->width . 'x' . $r->height;
		return $r->label();
	}
}
