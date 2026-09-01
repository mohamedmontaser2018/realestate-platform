import '../../../core/api/api_client.dart';
import '../domain/unit.dart';

class UnitRepository {
  final ApiClient _client;
  UnitRepository(this._client);

  Future<UnitInfo> getUnit(int unitId) async {
    final json = await _client.get('/units/$unitId');
    return UnitInfo.fromJson(json as Map<String, dynamic>);
  }
}
