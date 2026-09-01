import '../../../core/api/api_client.dart';
import '../domain/payment.dart';

/// "Receipts" in this app are simply the recorded Payment entries -
/// there is no separate receipt-document generation in the backend scope.
class PaymentRepository {
  final ApiClient _client;
  PaymentRepository(this._client);

  Future<List<Payment>> getPaymentsForInstallment(int installmentId) async {
    final json = await _client.get('/payments?installmentId=$installmentId');
    return (json as List).map((e) => Payment.fromJson(e as Map<String, dynamic>)).toList();
  }
}
