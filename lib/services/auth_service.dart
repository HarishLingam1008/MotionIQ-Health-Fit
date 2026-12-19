import 'package:firebase_auth/firebase_auth.dart';
import 'package:firebase_core/firebase_core.dart';
import 'package:flutter/foundation.dart' show debugPrint, kIsWeb;
import 'package:google_sign_in/google_sign_in.dart';

class AuthService {
  static const String _webClientId =
      '759280009859-ceglqtg85m6pi07d7vquhogri4t3q9s4.apps.googleusercontent.com';
  static const Duration _authTimeout = Duration(seconds: 15);

  FirebaseAuth? get _auth =>
      Firebase.apps.isNotEmpty ? FirebaseAuth.instance : null;

  bool get isFirebaseReady => _auth != null;

  GoogleSignIn? _googleSignIn;

  GoogleSignIn get _mobileGoogleSignIn =>
      _googleSignIn ??= GoogleSignIn(clientId: kIsWeb ? _webClientId : null);

  Stream<User?> get authStateChanges {
    final auth = _auth;
    if (auth == null) {
      return Stream<User?>.value(null);
    }
    return auth.authStateChanges();
  }

  User? get currentUser => _auth?.currentUser;

  Future<UserCredential?> signInWithGoogle() async {
    final auth = _auth;
    if (auth == null) {
      throw 'Firebase is not configured for this build. Configure Firebase Web options and rebuild.';
    }

    try {
      if (kIsWeb) {
        final provider = GoogleAuthProvider();
        provider.addScope('email');
        provider.addScope('profile');
        debugPrint('[MotionIQ:Auth] Launching Firebase Web Google popup sign-in.');
        return await auth.signInWithPopup(provider);
      }

      final GoogleSignInAccount? googleUser =
          await _mobileGoogleSignIn.signIn();
      if (googleUser == null) return null; // Cancelled flow

      final GoogleSignInAuthentication googleAuth =
          await googleUser.authentication;

      final OAuthCredential credential = GoogleAuthProvider.credential(
        accessToken: googleAuth.accessToken,
        idToken: googleAuth.idToken,
      );

      return await auth.signInWithCredential(credential).timeout(_authTimeout);
    } on FirebaseAuthException catch (e) {
      throw 'FirebaseException (${e.code}): ${e.message ?? e.toString()}';
    } catch (e) {
      throw 'AuthError: $e';
    }
  }

  Future<UserCredential> signInAnonymously() async {
    final auth = _auth;
    if (auth == null) {
      throw 'Firebase is not configured for this build. Configure Firebase Web options and rebuild.';
    }

    try {
      return await auth.signInAnonymously().timeout(_authTimeout);
    } on FirebaseAuthException catch (e) {
      throw 'FirebaseException (${e.code}): ${e.message ?? e.toString()}';
    } catch (e) {
      throw 'GuestAuthError: $e';
    }
  }

  Future<void> signOut() async {
    try {
      if (!kIsWeb) {
        await _mobileGoogleSignIn.signOut();
      }
    } catch (_) {}
    await _auth?.signOut();
  }
}
