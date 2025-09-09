import { AppSharing } from './src';

// Basic usage example
export async function shareAppExample() {
  try {
    const result = await AppSharing.shareApp({
      appPackageName: 'com.example.myapp',
      appName: 'My App',
      appVersion: '1.0.0',
      shareMethod: 'default'
    });
    
    if (result.success) {
      console.log('App shared successfully:', result.message);
    } else {
      console.error('Failed to share app:', result.message);
    }
  } catch (error) {
    console.error('Error sharing app:', error);
  }
}

// Check capabilities example
export async function checkCapabilitiesExample() {
  try {
    const result = await AppSharing.canShareApp();
    console.log('Can share apps:', result.canShare);
    console.log('Available methods:', result.availableMethods);
  } catch (error) {
    console.error('Error checking capabilities:', error);
  }
}

// Get installed apps example
export async function getAppsExample() {
  try {
    const result = await AppSharing.getInstalledApps();
    console.log(`Found ${result.count} installed apps`);
  } catch (error) {
    console.error('Error getting installed apps:', error);
  }
}
