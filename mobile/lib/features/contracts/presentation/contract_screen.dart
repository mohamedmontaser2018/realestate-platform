import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/providers.dart';
import '../../../core/utils/money.dart';
import '../data/contract_repository.dart';
import '../domain/contract.dart';

final contractRepositoryProvider = Provider((ref) => ContractRepository(ref.read(apiClientProvider)));

final contractByIdProvider = FutureProvider.family<Contract, int>((ref, contractId) {
  return ref.read(contractRepositoryProvider).getContract(contractId);
});

class ContractScreen extends ConsumerStatefulWidget {
  const ContractScreen({super.key});

  @override
  ConsumerState<ContractScreen> createState() => _ContractScreenState();
}

class _ContractScreenState extends ConsumerState<ContractScreen> {
  final _contractIdController = TextEditingController();
  int? _contractId;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Contract & Installment Schedule')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Expanded(
                  child: TextField(
                    key: const Key('contractIdField'),
                    controller: _contractIdController,
                    keyboardType: TextInputType.number,
                    decoration: const InputDecoration(labelText: 'Contract ID'),
                  ),
                ),
                const SizedBox(width: 8),
                FilledButton(
                  onPressed: () => setState(() => _contractId = int.tryParse(_contractIdController.text)),
                  child: const Text('Load'),
                ),
              ],
            ),
            const SizedBox(height: 16),
            if (_contractId != null) Expanded(child: _ContractDetails(contractId: _contractId!)),
          ],
        ),
      ),
    );
  }
}

class _ContractDetails extends ConsumerWidget {
  final int contractId;
  const _ContractDetails({required this.contractId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final contractAsync = ref.watch(contractByIdProvider(contractId));
    return contractAsync.when(
      data: (contract) => Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(contract.contractNumber, style: Theme.of(context).textTheme.titleLarge),
          Text('Status: ${contract.status}'),
          Text('Total amount due: ${Money.fromDecimal(contract.totalAmountDue).format()}'),
          const Divider(),
          Expanded(
            child: ListView.builder(
              itemCount: contract.installments.length,
              itemBuilder: (context, index) {
                final installment = contract.installments[index];
                return ListTile(
                  leading: CircleAvatar(child: Text('${installment.installmentNumber}')),
                  title: Text('Due ${installment.dueDate} - ${Money.fromDecimal(installment.amount).format()}'),
                  subtitle: Text('Paid ${Money.fromDecimal(installment.paidAmount).format()} - ${installment.status}'),
                );
              },
            ),
          ),
        ],
      ),
      loading: () => const Center(child: CircularProgressIndicator()),
      error: (err, st) => Text('Failed to load contract: $err'),
    );
  }
}
