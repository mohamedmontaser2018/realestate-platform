import 'package:flutter/material.dart';
import '../../features/contracts/presentation/contract_screen.dart';
import '../../features/maintenance/presentation/maintenance_screen.dart';
import '../../features/my_unit/presentation/my_unit_screen.dart';
import '../../features/payments/presentation/payment_history_screen.dart';
import '../../features/profile/presentation/profile_screen.dart';

class AppRoutes {
  static const myUnit = '/my-unit';
  static const contracts = '/contracts';
  static const payments = '/payments';
  static const maintenance = '/maintenance';
  static const profile = '/profile';
}

class HomeShell extends StatefulWidget {
  const HomeShell({super.key});

  @override
  State<HomeShell> createState() => _HomeShellState();
}

class _HomeShellState extends State<HomeShell> {
  int _index = 0;

  static const _screens = [
    MyUnitScreen(),
    ContractScreen(),
    PaymentHistoryScreen(),
    MaintenanceScreen(),
    ProfileScreen(),
  ];

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: IndexedStack(index: _index, children: _screens),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index,
        onDestinationSelected: (i) => setState(() => _index = i),
        destinations: const [
          NavigationDestination(icon: Icon(Icons.home_work_outlined), label: 'My Unit'),
          NavigationDestination(icon: Icon(Icons.description_outlined), label: 'Contract'),
          NavigationDestination(icon: Icon(Icons.payments_outlined), label: 'Payments'),
          NavigationDestination(icon: Icon(Icons.build_outlined), label: 'Maintenance'),
          NavigationDestination(icon: Icon(Icons.person_outline), label: 'Profile'),
        ],
      ),
    );
  }
}
