class Installment {
  final int id;
  final int installmentNumber;
  final String dueDate;
  final num amount;
  final num paidAmount;
  final String status;

  const Installment({
    required this.id,
    required this.installmentNumber,
    required this.dueDate,
    required this.amount,
    required this.paidAmount,
    required this.status,
  });

  num get amountDue => amount - paidAmount;

  factory Installment.fromJson(Map<String, dynamic> json) {
    return Installment(
      id: json['id'] as int,
      installmentNumber: json['installmentNumber'] as int,
      dueDate: json['dueDate'] as String,
      amount: json['amount'] as num,
      paidAmount: json['paidAmount'] as num,
      status: json['status'] as String,
    );
  }
}

class Contract {
  final int id;
  final String contractNumber;
  final String contractDate;
  final num totalAmount;
  final num downPayment;
  final String status;
  final List<Installment> installments;

  const Contract({
    required this.id,
    required this.contractNumber,
    required this.contractDate,
    required this.totalAmount,
    required this.downPayment,
    required this.status,
    required this.installments,
  });

  num get totalAmountDue => installments.fold<num>(0, (sum, i) => sum + i.amountDue);

  factory Contract.fromJson(Map<String, dynamic> json) {
    return Contract(
      id: json['id'] as int,
      contractNumber: json['contractNumber'] as String,
      contractDate: json['contractDate'] as String,
      totalAmount: json['totalAmount'] as num,
      downPayment: json['downPayment'] as num,
      status: json['status'] as String,
      installments: (json['installments'] as List)
          .map((e) => Installment.fromJson(e as Map<String, dynamic>))
          .toList(),
    );
  }
}
