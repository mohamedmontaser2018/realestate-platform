class MaintenanceRequest {
  final int id;
  final int unitId;
  final String description;
  final String priority;
  final String status;

  const MaintenanceRequest({
    required this.id,
    required this.unitId,
    required this.description,
    required this.priority,
    required this.status,
  });

  factory MaintenanceRequest.fromJson(Map<String, dynamic> json) {
    return MaintenanceRequest(
      id: json['id'] as int,
      unitId: json['unitId'] as int,
      description: json['description'] as String,
      priority: json['priority'] as String,
      status: json['status'] as String,
    );
  }
}
