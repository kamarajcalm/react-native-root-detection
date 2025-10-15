import { TurboModuleRegistry, type TurboModule } from 'react-native';

export interface Spec extends TurboModule {
  isDeviceRooted(): Promise<boolean>;
  isDeveloperOptionsEnabled(): Promise<boolean>;
}

export default TurboModuleRegistry.getEnforcing<Spec>(
  'ReactNativeRootDetection'
);
