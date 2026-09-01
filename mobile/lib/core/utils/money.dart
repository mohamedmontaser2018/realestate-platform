import 'package:intl/intl.dart';

/// Money helpers mirroring the backend's exact-cents discipline: amounts are
/// parsed/stored as integer cents internally so formatting never introduces
/// floating point rounding error, even though the API exchanges plain
/// decimal numbers (which Dart's `num` already represents adequately for
/// display - the backend, not this app, owns the source of truth for
/// financial precision).
class Money {
  final int cents;

  const Money(this.cents);

  factory Money.fromDecimal(num amount) => Money((amount * 100).round());

  double get asDouble => cents / 100;

  static final NumberFormat _formatter = NumberFormat.currency(symbol: r'$', decimalDigits: 2);

  String format() => _formatter.format(asDouble);

  Money operator +(Money other) => Money(cents + other.cents);

  Money operator -(Money other) => Money(cents - other.cents);

  bool get isNegative => cents < 0;

  @override
  String toString() => format();
}
