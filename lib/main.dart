import 'dart:async';
import 'dart:ui';

import 'package:firebase_core/firebase_core.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import 'firebase_options.dart';
import 'providers/auth_provider.dart';
import 'providers/fitness_provider.dart';
import 'screens/activity_screen.dart';
import 'screens/home_dashboard_screen.dart';
import 'screens/login_screen.dart';
import 'screens/main_shell_screen.dart';
import 'screens/nutrition_screen.dart';
import 'screens/profile_screen.dart';
import 'screens/settings_screen.dart';
import 'utils/app_theme.dart';

const Duration _firebaseInitTimeout = Duration(seconds: 6);

/// Tracks one-time startup initialization state without blocking first frame rendering.
class StartupState {
  final bool isInitializing;
  final bool firebaseReady;
  final String? errorMessage;

  const StartupState({
    required this.isInitializing,
    required this.firebaseReady,
    this.errorMessage,
  });

  StartupState copyWith({
    bool? isInitializing,
    bool? firebaseReady,
    String? errorMessage,
    bool clearError = false,
  }) {
    return StartupState(
      isInitializing: isInitializing ?? this.isInitializing,
      firebaseReady: firebaseReady ?? this.firebaseReady,
      errorMessage: clearError ? null : (errorMessage ?? this.errorMessage),
    );
  }
}

class StartupNotifier extends StateNotifier<StartupState> {
  StartupNotifier()
      : super(const StartupState(
          isInitializing: true,
          firebaseReady: false,
        )) {
    initialize();
  }

  Future<void>? _activeInit;

  Future<void> initialize({bool isRetry = false}) {
    // Prevent duplicate concurrent initialization.
    if (_activeInit != null) {
      debugPrint('[MotionIQ:Startup] Initialization already in progress; skipping duplicate call.');
      return _activeInit!;
    }
    if (!isRetry && state.firebaseReady && !state.isInitializing) {
      debugPrint('[MotionIQ:Startup] Already initialized; skipping.');
      return Future<void>.value();
    }

    state = state.copyWith(isInitializing: true, clearError: true);
    final future = _runInit();
    _activeInit = future;
    future.whenComplete(() => _activeInit = null);
    return future;
  }

  Future<void> _runInit() async {
    debugPrint('[MotionIQ:Startup] Starting initialization (web=$kIsWeb)...');

    if (Firebase.apps.isNotEmpty) {
      debugPrint('[MotionIQ:Firebase] Existing Firebase app detected; skipping re-init.');
      state = const StartupState(
        isInitializing: false,
        firebaseReady: true,
      );
      return;
    }

    try {
      final options = DefaultFirebaseOptions.currentPlatformOrNull;
      if (kIsWeb && options == null) {
        const msg =
            'Firebase Web config is missing. Run flutterfire configure or build with --dart-define=FIREBASE_API_KEY=... and --dart-define=FIREBASE_WEB_APP_ID=...';
        debugPrint('[MotionIQ:Firebase] $msg');
        state = const StartupState(
          isInitializing: false,
          firebaseReady: false,
          errorMessage: msg,
        );
        return;
      }

      debugPrint('[MotionIQ:Firebase] Calling Firebase.initializeApp() with ${_firebaseInitTimeout.inSeconds}s timeout...');
      if (options != null) {
        await Firebase.initializeApp(options: options)
            .timeout(_firebaseInitTimeout);
      } else {
        await Firebase.initializeApp().timeout(_firebaseInitTimeout);
      }

      debugPrint('[MotionIQ:Firebase] Initialization succeeded.');
      state = const StartupState(
        isInitializing: false,
        firebaseReady: true,
      );
    } on TimeoutException {
      const msg =
          'Firebase initialization timed out. Check your internet connection or Firebase Web configuration and tap Retry.';
      debugPrint('[MotionIQ:Firebase] ERROR: $msg');
      state = const StartupState(
        isInitializing: false,
        firebaseReady: false,
        errorMessage: msg,
      );
    } catch (e, stack) {
      final msg = 'Firebase initialization failed: $e';
      debugPrint('[MotionIQ:Firebase] ERROR: $msg\n$stack');
      state = StartupState(
        isInitializing: false,
        firebaseReady: false,
        errorMessage: msg,
      );
    }
  }
}

final startupProvider =
    StateNotifierProvider<StartupNotifier, StartupState>((ref) {
  return StartupNotifier();
});

/// Compatibility provider exposing any non-fatal startup error to LoginScreen.
final firebaseInitErrorProvider = Provider<String?>((ref) {
  return ref.watch(startupProvider).errorMessage;
});

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  debugPrint('[MotionIQ:Startup] main() invoked.');

  FlutterError.onError = (FlutterErrorDetails details) {
    FlutterError.presentError(details);
    debugPrint('[MotionIQ:Error] FlutterError: ${details.exceptionAsString()}');
  };

  PlatformDispatcher.instance.onError = (Object error, StackTrace stack) {
    debugPrint('[MotionIQ:Error] Uncaught platform error: $error\n$stack');
    return true;
  };

  // Mount the app immediately so `flutter-first-frame` always fires and never hangs on HTML loader.
  runApp(
    const ProviderScope(
      child: MotionIQApp(),
    ),
  );
}

class _RouterRefreshNotifier extends ChangeNotifier {
  void refresh() => notifyListeners();
}

final routerProvider = Provider<GoRouter>((ref) {
  final refreshNotifier = _RouterRefreshNotifier();
  ref.onDispose(refreshNotifier.dispose);

  ref.listen(authStateProvider, (prev, next) {
    debugPrint('[MotionIQ:Auth] authStateProvider changed -> hasValue=${next.hasValue}, hasError=${next.hasError}, isAuthenticated=${next.valueOrNull != null}');
    refreshNotifier.refresh();
  });

  ref.listen(startupProvider, (prev, next) {
    if (prev?.isInitializing != next.isInitializing ||
        prev?.firebaseReady != next.firebaseReady) {
      debugPrint('[MotionIQ:Router] startupProvider changed -> isInitializing=${next.isInitializing}, firebaseReady=${next.firebaseReady}');
      refreshNotifier.refresh();
    }
  });

  return GoRouter(
    initialLocation: '/login',
    refreshListenable: refreshNotifier,
    errorBuilder: (context, state) {
      debugPrint('[MotionIQ:Router] Unknown route "${state.uri}"; showing LoginScreen.');
      return const LoginScreen();
    },
    redirect: (context, state) {
      final startup = ref.read(startupProvider);
      final authState = ref.read(authStateProvider);
      final user = authState.valueOrNull;
      final loggingIn = state.matchedLocation == '/login';

      if (startup.isInitializing) {
        debugPrint('[MotionIQ:Router] Startup initializing; staying on /login route.');
        return loggingIn ? null : '/login';
      }

      if (user == null) {
        debugPrint('[MotionIQ:Router] Unauthenticated user -> routing to /login.');
        return loggingIn ? null : '/login';
      }

      if (loggingIn) {
        debugPrint('[MotionIQ:Router] Authenticated user -> routing to /home.');
        return '/home';
      }

      debugPrint('[MotionIQ:Router] Allowing route ${state.matchedLocation}.');
      return null;
    },
    routes: [
      GoRoute(
        path: '/login',
        builder: (context, state) => const LoginScreen(),
      ),
      StatefulShellRoute.indexedStack(
        builder: (context, state, navigationShell) {
          return MainShellScreen(navigationShell: navigationShell);
        },
        branches: [
          StatefulShellBranch(
            routes: [
              GoRoute(
                path: '/home',
                builder: (context, state) {
                  debugPrint('[MotionIQ:Dashboard] Building HomeDashboardScreen.');
                  return const HomeDashboardScreen();
                },
              ),
            ],
          ),
          StatefulShellBranch(
            routes: [
              GoRoute(
                path: '/activity',
                builder: (context, state) => const ActivityScreen(),
              ),
            ],
          ),
          StatefulShellBranch(
            routes: [
              GoRoute(
                path: '/nutrition',
                builder: (context, state) => const NutritionScreen(),
              ),
            ],
          ),
          StatefulShellBranch(
            routes: [
              GoRoute(
                path: '/profile',
                builder: (context, state) => const ProfileScreen(),
              ),
            ],
          ),
          StatefulShellBranch(
            routes: [
              GoRoute(
                path: '/settings',
                builder: (context, state) => const SettingsScreen(),
              ),
            ],
          ),
        ],
      ),
    ],
  );
});

class MotionIQApp extends ConsumerWidget {
  const MotionIQApp({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final router = ref.watch(routerProvider);
    final fitnessState = ref.watch(fitnessProvider);

    return MaterialApp.router(
      title: 'MotionIQ',
      debugShowCheckedModeBanner: false,
      theme: AppTheme.lightTheme,
      darkTheme: AppTheme.darkTheme,
      themeMode: fitnessState.isDarkMode ? ThemeMode.dark : ThemeMode.light,
      routerConfig: router,
    );
  }
}
