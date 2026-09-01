import 'package:flutter_test/flutter_test.dart';
import 'package:realestate_mobile/core/utils/money.dart';

void main() {
  group('Money', () {
    test('fromDecimal converts to exact cents', () {
      expect(Money.fromDecimal(1234.56).cents, 123456);
      expect(Money.fromDecimal(0.01).cents, 1);
      expect(Money.fromDecimal(100).cents, 10000);
    });

    test('asDouble round-trips exactly for clean values', () {
      final money = Money.fromDecimal(999.99);
      expect(money.asDouble, 999.99);
    });

    test('addition and subtraction operate on integer cents', () {
      final a = Money.fromDecimal(10.50);
      final b = Money.fromDecimal(5.25);
      expect((a + b).cents, 1575);
      expect((a - b).cents, 525);
    });

    test('format renders a currency string', () {
      final money = Money.fromDecimal(1500);
      expect(money.format(), contains('1,500.00'));
    });

    test('isNegative detects negative balances', () {
      final a = Money.fromDecimal(5);
      final b = Money.fromDecimal(10);
      expect((a - b).isNegative, isTrue);
      expect((b - a).isNegative, isFalse);
    });
  });
}
