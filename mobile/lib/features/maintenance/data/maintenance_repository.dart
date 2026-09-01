import '../../../core/api/api_client.dart';
import '../domain/maintenance_request.dart';

class MaintenanceRepository {
  final ApiClient _client;
  MaintenanceRepository(this._client);

  Future<List<MaintenanceRequest>> list() async {
    final json = await _client.get('/maintenance-requests');
    return (json as List).map((e) => MaintenanceRequest.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<MaintenanceRequest> create({required int unitId, required String description, String priority = 'MEDIUM'}) async {
    final json = await _client.post('/maintenance-requests', {
      'unitId': unitId,
      'description': description,
      'priority': priority,
    });
    return MaintenanceRequest.fromJson(json as Map<String, dynamic>);
  }
}
