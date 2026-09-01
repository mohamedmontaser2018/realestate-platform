import 'package:flutter_test/flutter_test.dart';
import 'package:realestate_mobile/core/api/api_client.dart';

void main() {
  group('ApiClient', () {
    test('setAccessToken does not throw and accepts null', () {
      final client = ApiClient(baseUrl: 'http://localhost:8080/api');
      expect(() => client.setAccessToken('token-123'), returnsNormally);
      expect(() => client.setAccessToken(null), returnsNormally);
    });

    test('ApiException carries status code and message', () {
      final ex = ApiException(409, 'Unit no longer available');
      expect(ex.statusCode, 409);
      expect(ex.message, 'Unit no longer available');
      expect(ex.toString(), contains('409'));
    });
  });
}
