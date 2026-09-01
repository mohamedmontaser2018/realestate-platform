import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/providers.dart';
import '../../../core/utils/money.dart';
import '../data/payment_repository.dart';
import '../domain/payment.dart';

final paymentRepositoryProvider = Provider((ref) => PaymentRepository(ref.read(apiClientProvider)));

final paymentsByInstallmentProvider = FutureProvider.family<List<Payment>, int>((ref, installmentId) {
  return ref.read(paymentRepositoryProvider).getPaymentsForInstallment(installmentId);
});

class PaymentHistoryScreen extends ConsumerStatefulWidget {
  const PaymentHistoryScreen({super.key});

  @override
  ConsumerState<PaymentHistoryScreen> createState() => _PaymentHistoryScreenState();
}

class _PaymentHistoryScreenState extends ConsumerState<PaymentHistoryScreen> {
  final _installmentIdController = TextEditingController();
  int? _installmentId;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Payment History & Receipts')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Expanded(
                  child: TextField(
                    key: const Key('installmentIdField'),
                    controller: _installmentIdController,
                    keyboardType: TextInputType.number,
                    decoration: const InputDecoration(labelText: 'Installment ID'),
                  ),
                ),
                const SizedBox(width: 8),
                FilledButton(
                  onPressed: () => setState(() => _installmentId = int.tryParse(_installmentIdController.text)),
                  child: const Text('Load'),
                ),
              ],
            ),
            const SizedBox(height: 16),
            if (_installmentId != null) Expanded(child: _PaymentList(installmentId: _installmentId!)),
          ],
        ),
      ),
    );
  }
}

class _PaymentList extends ConsumerWidget {
  final int installmentId;
  const _PaymentList({required this.installmentId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final paymentsAsync = ref.watch(paymentsByInstallmentProvider(installmentId));
    return paymentsAsync.when(
      data: (payments) => payments.isEmpty
          ? const Center(child: Text('No payments recorded yet.'))
          : ListView.builder(
              itemCount: payments.length,
              itemBuilder: (context, index) {
                final p = payments[index];
                return ListTile(
                  leading: const Icon(Icons.receipt_long),
                  title: Text(Money.fromDecimal(p.amount).format()),
                  subtitle: Text('${p.paymentMethod} - ${p.paymentDate}${p.referenceNumber != null ? ' - ${p.referenceNumber}' : ''}'),
                );
              },
            ),
      loading: () => const Center(child: CircularProgressIndicator()),
      error: (err, st) => Text('Failed to load payments: $err'),
    );
  }
}
