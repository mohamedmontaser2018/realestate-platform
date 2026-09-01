class Payment {
  final int id;
  final int installmentId;
  final String paymentDate;
  final num amount;
  final String paymentMethod;
  final String? referenceNumber;

  const Payment({
    required this.id,
    required this.installmentId,
    required this.paymentDate,
    required this.amount,
    required this.paymentMethod,
    this.referenceNumber,
  });

  factory Payment.fromJson(Map<String, dynamic> json) {
    return Payment(
      id: json['id'] as int,
      installmentId: json['installmentId'] as int,
      paymentDate: json['paymentDate'] as String,
      amount: json['amount'] as num,
      paymentMethod: json['paymentMethod'] as String,
      referenceNumber: json['referenceNumber'] as String?,
    );
  }
}
