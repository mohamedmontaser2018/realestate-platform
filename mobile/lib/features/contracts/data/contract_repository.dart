import '../../../core/api/api_client.dart';
import '../domain/contract.dart';

class ContractRepository {
  final ApiClient _client;
  ContractRepository(this._client);

  Future<Contract> getContract(int contractId) async {
    final json = await _client.get('/contracts/$contractId');
    return Contract.fromJson(json as Map<String, dynamic>);
  }
}
