import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'api/api_client.dart';
import 'auth/token_storage.dart';

/// Base URL of the Spring Boot backend. Override at build time with
/// `--dart-define=API_BASE_URL=https://api.example.com/api`.
const String apiBaseUrl = String.fromEnvironment(
  'API_BASE_URL',
  defaultValue: 'http://10.0.2.2:8080/api',
);

final apiClientProvider = Provider<ApiClient>((ref) {
  return ApiClient(baseUrl: apiBaseUrl);
});

final tokenStorageProvider = Provider<TokenStorage>((ref) {
  return TokenStorage();
});
