import { useEffect, useState } from 'react';
import { Text, View, StyleSheet } from 'react-native';

import RootDetection from '@kamarajcalm/react-native-root-detection';
export default function App() {
  const [isRooted, setIsRooted] = useState<boolean | null>(null);
  const [isDeveloperOptionsEnabled, setIsDeveloperOptionsEnabled] = useState<
    boolean | null
  >(null);
  const getDetails = async () => {
    try {
      const rooted: boolean = await RootDetection.isDeviceRooted();

      const developerOptionsEnabled: boolean =
        await RootDetection.isDeveloperOptionsEnabled();

      setIsRooted(rooted);
      setIsDeveloperOptionsEnabled(developerOptionsEnabled);
    } catch (e) {
      console.log(e);
    }
  };

  useEffect(() => {
    getDetails();
  }, []);
  return (
    <View style={styles.container}>
      <Text style={{ width: '100%', textAlign: 'center' }}>
        {isDeveloperOptionsEnabled
          ? 'developer option enabled'
          : 'developer option not enabled'}
      </Text>
      <Text style={{ width: '100%', textAlign: 'center' }}>
        {isRooted ? 'device rooted' : 'device not rooted'}
      </Text>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#fff',
  },
});
