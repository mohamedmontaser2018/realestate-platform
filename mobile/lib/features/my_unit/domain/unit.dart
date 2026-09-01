class UnitInfo {
  final int id;
  final String unitNumber;
  final String? unitType;
  final num? area;
  final int? floor;
  final num price;
  final String status;

  const UnitInfo({
    required this.id,
    required this.unitNumber,
    this.unitType,
    this.area,
    this.floor,
    required this.price,
    required this.status,
  });

  factory UnitInfo.fromJson(Map<String, dynamic> json) {
    return UnitInfo(
      id: json['id'] as int,
      unitNumber: json['unitNumber'] as String,
      unitType: json['unitType'] as String?,
      area: json['area'] as num?,
      floor: json['floor'] as int?,
      price: json['price'] as num,
      status: json['status'] as String,
    );
  }
}
