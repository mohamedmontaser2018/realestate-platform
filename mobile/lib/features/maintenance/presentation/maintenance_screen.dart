import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/providers.dart';
import '../data/maintenance_repository.dart';
import '../domain/maintenance_request.dart';

final maintenanceRepositoryProvider = Provider((ref) => MaintenanceRepository(ref.read(apiClientProvider)));

final maintenanceRequestsProvider =
    FutureProvider.autoDispose<List<MaintenanceRequest>>((ref) => ref.read(maintenanceRepositoryProvider).list());

class MaintenanceScreen extends ConsumerStatefulWidget {
  const MaintenanceScreen({super.key});

  @override
  ConsumerState<MaintenanceScreen> createState() => _MaintenanceScreenState();
}

class _MaintenanceScreenState extends ConsumerState<MaintenanceScreen> {
  final _unitIdController = TextEditingController();
  final _descriptionController = TextEditingController();
  bool _submitting = false;
  String? _error;

  Future<void> _submit() async {
    final unitId = int.tryParse(_unitIdController.text);
    if (unitId == null || _descriptionController.text.trim().isEmpty) {
      setState(() => _error = 'Unit ID and description are required.');
      return;
    }
    setState(() {
      _submitting = true;
      _error = null;
    });
    try {
      await ref.read(maintenanceRepositoryProvider).create(
            unitId: unitId,
            description: _descriptionController.text.trim(),
          );
      _descriptionController.clear();
      ref.invalidate(maintenanceRequestsProvider);
    } catch (e) {
      setState(() => _error = e.toString());
    } finally {
      if (mounted) setState(() => _submitting = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final requestsAsync = ref.watch(maintenanceRequestsProvider);
    return Scaffold(
      appBar: AppBar(title: const Text('Maintenance Requests')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            TextField(
              key: const Key('maintenanceUnitIdField'),
              controller: _unitIdController,
              keyboardType: TextInputType.number,
              decoration: const InputDecoration(labelText: 'Unit ID'),
            ),
            const SizedBox(height: 8),
            TextField(
              key: const Key('maintenanceDescriptionField'),
              controller: _descriptionController,
              decoration: const InputDecoration(labelText: 'Describe the issue'),
              maxLines: 3,
            ),
            const SizedBox(height: 8),
            if (_error != null) Text(_error!, style: const TextStyle(color: Colors.red)),
            FilledButton(
              onPressed: _submitting ? null : _submit,
              child: Text(_submitting ? 'Submitting...' : 'Submit Request'),
            ),
            const Divider(height: 32),
            Expanded(
              child: requestsAsync.when(
                data: (requests) => ListView.builder(
                  itemCount: requests.length,
                  itemBuilder: (context, index) {
                    final r = requests[index];
                    return ListTile(
                      title: Text(r.description),
                      subtitle: Text('Unit ${r.unitId} - ${r.priority} - ${r.status}'),
                    );
                  },
                ),
                loading: () => const Center(child: CircularProgressIndicator()),
                error: (err, st) => Text('Failed to load requests: $err'),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
