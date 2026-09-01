class AuthResult {
  final String accessToken;
  final String refreshToken;
  final String username;

  const AuthResult({
    required this.accessToken,
    required this.refreshToken,
    required this.username,
  });

  factory AuthResult.fromJson(Map<String, dynamic> json) {
    return AuthResult(
      accessToken: json['accessToken'] as String,
      refreshToken: json['refreshToken'] as String,
      username: json['username'] as String,
    );
  }
}
