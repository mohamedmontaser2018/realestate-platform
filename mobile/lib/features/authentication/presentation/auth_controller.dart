import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/providers.dart';
import '../data/auth_repository.dart';

enum AuthStatus { unknown, authenticated, unauthenticated }

class AuthState {
  final AuthStatus status;
  final String? username;
  final String? error;

  const AuthState({this.status = AuthStatus.unknown, this.username, this.error});

  AuthState copyWith({AuthStatus? status, String? username, String? error}) {
    return AuthState(
      status: status ?? this.status,
      username: username ?? this.username,
      error: error,
    );
  }
}

class AuthController extends StateNotifier<AuthState> {
  final AuthRepository _repository;
  final Ref _ref;

  AuthController(this._repository, this._ref) : super(const AuthState()) {
    _restoreSession();
  }

  Future<void> _restoreSession() async {
    final storage = _ref.read(tokenStorageProvider);
    final token = await storage.readAccessToken();
    if (token != null) {
      _ref.read(apiClientProvider).setAccessToken(token);
      state = state.copyWith(status: AuthStatus.authenticated);
    } else {
      state = state.copyWith(status: AuthStatus.unauthenticated);
    }
  }

  Future<void> login(String username, String password) async {
    try {
      final result = await _repository.login(username, password);
      await _ref.read(tokenStorageProvider).save(result.accessToken, result.refreshToken);
      _ref.read(apiClientProvider).setAccessToken(result.accessToken);
      state = AuthState(status: AuthStatus.authenticated, username: result.username);
    } catch (e) {
      state = state.copyWith(status: AuthStatus.unauthenticated, error: e.toString());
    }
  }

  Future<void> logout() async {
    await _ref.read(tokenStorageProvider).clear();
    _ref.read(apiClientProvider).setAccessToken(null);
    state = const AuthState(status: AuthStatus.unauthenticated);
  }
}

final authRepositoryProvider = Provider<AuthRepository>((ref) {
  return AuthRepository(ref.read(apiClientProvider));
});

final authControllerProvider = StateNotifierProvider<AuthController, AuthState>((ref) {
  return AuthController(ref.read(authRepositoryProvider), ref);
});
