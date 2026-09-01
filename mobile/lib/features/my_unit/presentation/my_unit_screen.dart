import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/providers.dart';
import '../../../core/utils/money.dart';
import '../data/unit_repository.dart';
import '../domain/unit.dart';

final unitRepositoryProvider = Provider((ref) => UnitRepository(ref.read(apiClientProvider)));

final unitByIdProvider = FutureProvider.family<UnitInfo, int>((ref, unitId) {
  return ref.read(unitRepositoryProvider).getUnit(unitId);
});

/// Shows the customer's unit. In this deployment, customer identity/self
/// service auth is out of scope (backend RBAC auth is staff-only) - the app
/// asks for the unit id to look up, which in a full deployment would come
/// from the authenticated customer's active contract instead.
class MyUnitScreen extends ConsumerStatefulWidget {
  const MyUnitScreen({super.key});

  @override
  ConsumerState<MyUnitScreen> createState() => _MyUnitScreenState();
}

class _MyUnitScreenState extends ConsumerState<MyUnitScreen> {
  final _unitIdController = TextEditingController();
  int? _unitId;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('My Unit')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Expanded(
                  child: TextField(
                    key: const Key('unitIdField'),
                    controller: _unitIdController,
                    keyboardType: TextInputType.number,
                    decoration: const InputDecoration(labelText: 'Unit ID'),
                  ),
                ),
                const SizedBox(width: 8),
                FilledButton(
                  onPressed: () => setState(() => _unitId = int.tryParse(_unitIdController.text)),
                  child: const Text('Load'),
                ),
              ],
            ),
            const SizedBox(height: 16),
            if (_unitId != null) _UnitDetails(unitId: _unitId!),
          ],
        ),
      ),
    );
  }
}

class _UnitDetails extends ConsumerWidget {
  final int unitId;
  const _UnitDetails({required this.unitId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final unitAsync = ref.watch(unitByIdProvider(unitId));
    return unitAsync.when(
      data: (unit) => Card(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text('Unit ${unit.unitNumber}', style: Theme.of(context).textTheme.titleLarge),
              Text('Type: ${unit.unitType ?? '-'}'),
              Text('Floor: ${unit.floor ?? '-'}'),
              Text('Area: ${unit.area ?? '-'} m²'),
              Text('Price: ${Money.fromDecimal(unit.price).format()}'),
              Text('Status: ${unit.status}'),
            ],
          ),
        ),
      ),
      loading: () => const Center(child: CircularProgressIndicator()),
      error: (err, st) => Text('Failed to load unit: $err'),
    );
  }
}
