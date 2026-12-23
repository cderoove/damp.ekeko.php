<?php
namespace Modern;

#[\Attribute]
final class Marker {
	public function __construct(public readonly string $why = '') {}
}

enum Suit: string {
	case Hearts = 'H';
	case Spades = 'S';

	const Wild = self::Spades;

	public function color(): string {
		return match ($this) {
			self::Hearts => 'red',
			self::Spades => 'black',
			default => throw new \LogicException('no such suit'),
		};
	}
}

trait Counts {
	private int $counted = 0;

	public function countOne(): static {
		$this->counted++;
		return $this;
	}
}

trait Logs {
	public function countOne() {}
}

#[Marker(why: 'demo')]
class Deck {
	use Counts, Logs {
		Counts::countOne insteadof Logs;
		countOne as protected countAgain;
	}

	public string $title {
		get => strtoupper($this->title);
		set(string $value) { $this->title = trim($value); }
	}

	public private(set) int $size = 52;

	public function pick(int|string $which, ?Deck $other = null, int ...$rest): (\Countable&\Traversable)|null {
		$double = fn(int $x): int => $x * 2;
		$twice = function ($x) use ($which) { return $x . $which; };
		$length = strlen(...);
		[$first, 'k' => $second] = [1, 'k' => $double(2)];
		$all = [...$rest, $other?->size ?? 0];
		$anonymous = new #[Marker] class($first) extends Marker { public $x = 1; };
		list($a, , $b) = $all;
		try {
			@$length(`ls`);
		} catch (\TypeError | \LogicException) {
			return null;
		} finally {
			unset($a);
		}
		$copy = clone $this;
		$text = <<<EOT
Title: {$this->title} ${first}
EOT;
		static $cache;
		global $config;
		goto end;
		end:
		$other instanceof Deck ? $twice(1) : (int) $b;
		return null;
	}

	public function items() {
		yield 1;
		yield 'a' => 2;
		yield from [1, 2];
	}
}
?>
<p>Some <?= $deck->title ?> HTML</p>
