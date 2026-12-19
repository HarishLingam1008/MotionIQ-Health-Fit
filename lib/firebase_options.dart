import 'package:firebase_core/firebase_core.dart' show FirebaseOptions;
import 'package:flutter/foundation.dart'
    show defaultTargetPlatform, kIsWeb, TargetPlatform;

/// Firebase configuration for MotionIQ.
///
/// For production Flutter Web builds, either run `flutterfire configure` to
/// regenerate this file, or pass your Firebase Web config via `--dart-define`:
/// ```
/// flutter build web --release --base-href / \
///   --dart-define=FIREBASE_API_KEY=<your_web_api_key> \
///   --dart-define=FIREBASE_WEB_APP_ID=<your_web_app_id> \
///   --dart-define=FIREBASE_AUTH_DOMAIN=motioniq-2520f.firebaseapp.com \
///   --dart-define=FIREBASE_MEASUREMENT_ID=<optional_measurement_id>
/// ```
class DefaultFirebaseOptions {
  static const String _webApiKey =
      String.fromEnvironment('FIREBASE_API_KEY', defaultValue: '');
  static const String _webAppId =
      String.fromEnvironment('FIREBASE_WEB_APP_ID', defaultValue: '');
  static const String _webAuthDomain = String.fromEnvironment(
    'FIREBASE_AUTH_DOMAIN',
    defaultValue: 'motioniq-2520f.firebaseapp.com',
  );
  static const String _webProjectId = String.fromEnvironment(
    'FIREBASE_PROJECT_ID',
    defaultValue: 'motioniq-2520f',
  );
  static const String _webStorageBucket = String.fromEnvironment(
    'FIREBASE_STORAGE_BUCKET',
    defaultValue: 'motioniq-2520f.firebasestorage.app',
  );
  static const String _webMessagingSenderId = String.fromEnvironment(
    'FIREBASE_MESSAGING_SENDER_ID',
    defaultValue: '759280009859',
  );
  static const String _webMeasurementId =
      String.fromEnvironment('FIREBASE_MEASUREMENT_ID', defaultValue: '');

  static bool get isWebConfigured =>
      _webApiKey.isNotEmpty && _webAppId.isNotEmpty;

  static FirebaseOptions? get currentPlatformOrNull {
    if (kIsWeb) {
      if (!isWebConfigured) return null;
      return const FirebaseOptions(
        apiKey: _webApiKey,
        appId: _webAppId,
        messagingSenderId: _webMessagingSenderId,
        projectId: _webProjectId,
        authDomain: _webAuthDomain,
        storageBucket: _webStorageBucket,
        measurementId: _webMeasurementId == '' ? null : _webMeasurementId,
      );
    }
    switch (defaultTargetPlatform) {
      case TargetPlatform.android:
      case TargetPlatform.iOS:
        // Native mobile platforms load google-services.json / GoogleService-Info.plist automatically.
        return null;
      default:
        return null;
    }
  }
}
