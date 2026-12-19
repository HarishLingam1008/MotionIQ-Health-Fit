import 'package:firebase_auth/firebase_auth.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../main.dart' show startupProvider;
import '../services/auth_service.dart';

final authServiceProvider = Provider<AuthService>((ref) => AuthService());

final authStateProvider = StreamProvider<User?>((ref) {
  final startup = ref.watch(startupProvider);
  if (startup.isInitializing) {
    debugPrint('[MotionIQ:Auth] Startup still initializing; emitting null auth state.');
    return Stream<User?>.value(null);
  }
  if (!startup.firebaseReady) {
    debugPrint('[MotionIQ:Auth] Firebase unavailable; emitting null auth state.');
    return Stream<User?>.value(null);
  }

  final authService = ref.watch(authServiceProvider);
  debugPrint('[MotionIQ:Auth] Subscribing to Firebase authStateChanges stream.');
  return authService.authStateChanges.handleError((Object error) {
    debugPrint('[MotionIQ:Auth] authStateChanges stream error: $error');
  });
});

class AuthControllerState {
  final bool isLoading;
  final String? errorMessage;

  AuthControllerState({
    this.isLoading = false,
    this.errorMessage,
  });

  AuthControllerState copyWith({
    bool? isLoading,
    String? errorMessage,
  }) {
    return AuthControllerState(
      isLoading: isLoading ?? this.isLoading,
      errorMessage: errorMessage,
    );
  }
}

class AuthController extends StateNotifier<AuthControllerState> {
  final AuthService _authService;

  AuthController(this._authService) : super(AuthControllerState());

  void clearError() {
    state = state.copyWith(errorMessage: null);
  }

  Future<void> signInWithGoogle() async {
    state = state.copyWith(isLoading: true, errorMessage: null);
    try {
      debugPrint('[MotionIQ:Auth] Starting Google Sign-In flow...');
      final credential = await _authService.signInWithGoogle();
      if (credential == null) {
        debugPrint('[MotionIQ:Auth] Google Sign-In cancelled.');
        state = state.copyWith(isLoading: false);
      } else {
        debugPrint('[MotionIQ:Auth] Google Sign-In succeeded.');
        state = state.copyWith(isLoading: false, errorMessage: null);
      }
    } catch (e) {
      debugPrint('[MotionIQ:Auth] Google Sign-In error: $e');
      state = state.copyWith(
        isLoading: false,
        errorMessage: e.toString(),
      );
    }
  }

  Future<void> signInAnonymously() async {
    state = state.copyWith(isLoading: true, errorMessage: null);
    try {
      debugPrint('[MotionIQ:Auth] Starting Guest sign-in flow...');
      await _authService.signInAnonymously();
      debugPrint('[MotionIQ:Auth] Guest sign-in succeeded.');
      state = state.copyWith(isLoading: false, errorMessage: null);
    } catch (e) {
      debugPrint('[MotionIQ:Auth] Guest sign-in error: $e');
      state = state.copyWith(
        isLoading: false,
        errorMessage: e.toString(),
      );
    }
  }

  Future<void> signOut() async {
    state = state.copyWith(isLoading: true);
    try {
      debugPrint('[MotionIQ:Auth] Signing out...');
      await _authService.signOut();
      state = state.copyWith(isLoading: false);
    } catch (e) {
      debugPrint('[MotionIQ:Auth] Sign-out error: $e');
      state = state.copyWith(isLoading: false, errorMessage: e.toString());
    }
  }
}

final authControllerProvider =
    StateNotifierProvider<AuthController, AuthControllerState>((ref) {
  final authService = ref.watch(authServiceProvider);
  return AuthController(authService);
});
