/**
 * @module @kamarajcalm/react-native-root-detection
 * @description
 * React Native Root Detection Library
 *
 * This library provides advanced root and jailbreak detection for Android and iOS devices.
 * It helps apps verify that they are running in a secure, unmodified environment.
 *
 * ## Features
 * - Detects root (Android) and jailbreak (iOS)
 * - Detects developer options (Android & iOS)
 * - Promise-based API
 *
 * ## Installation
 * ```sh
 * npm install @kamarajcalm/react-native-root-detection
 * ```
 *
 * ## Usage
 * ```typescript
 * import RootDetection from '@kamarajcalm/react-native-root-detection';
 *
 * const isRooted = await RootDetection.isDeviceRooted();
 * const isDevOptions = await RootDetection.isDeveloperOptionsEnabled();
 * ```
 *
 * ## API
 * - {@link RootDetection.isDeviceRooted}
 * - {@link RootDetection.isDeveloperOptionsEnabled}
 */

import type { Spec } from './NativeReactNativeRootDetection';
import { TurboModuleRegistry } from 'react-native';

// Get the native module
const NativeRootDetection = TurboModuleRegistry.getEnforcing<Spec>(
  'ReactNativeRootDetection'
);

/**
 * RootDetection provides static methods for root/jailbreak and developer options detection.
 */
class RootDetection {
  /**
   * Checks if the device is rooted (Android) or jailbroken (iOS).
   *
   * @returns {Promise<boolean>} Resolves to true if the device is rooted/jailbroken, false otherwise.
   * @example
   * ```typescript
   * const isRooted = await RootDetection.isDeviceRooted();
   * ```
   */
  static async isDeviceRooted(): Promise<boolean> {
    try {
      return await NativeRootDetection.isDeviceRooted();
    } catch (error) {
      console.warn('RootDetection: Failed to check root status', error);
      return false;
    }
  }

  /**
   * Checks if developer options are enabled on the device.
   *
   * On Android, this checks system developer settings.
   * On iOS, this checks for debugger attachment and developer environment variables.
   *
   * @returns {Promise<boolean>} Resolves to true if developer options are enabled, false otherwise.
   * @example
   * ```typescript
   * const isDevOptions = await RootDetection.isDeveloperOptionsEnabled();
   * ```
   */
  static async isDeveloperOptionsEnabled(): Promise<boolean> {
    try {
      return await NativeRootDetection.isDeveloperOptionsEnabled();
    } catch (error) {
      console.warn('RootDetection: Failed to check developer options', error);
      return false;
    }
  }
}

export default RootDetection;
