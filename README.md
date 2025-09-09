# Capacitor App Sharing Plugin

A Capacitor plugin for sharing APK files and app information between devices. This plugin provides functionality to share installed apps via various methods including Bluetooth, WiFi Direct, and standard file sharing.

## Features

- **Share APK files** between Android devices
- **Multiple sharing methods**: Bluetooth, WiFi Direct, file transfer, and default sharing
- **App information retrieval**: Get details about installed apps
- **Cross-platform support**: Android and iOS (with platform-specific limitations)
- **Permission handling**: Automatic permission requests for required features

## Installation

### 1. Install the plugin

```bash
npm install capacitor-app-sharing-plugin
```

### 2. Add the plugin to your Capacitor project

```bash
npx cap sync
```

### 3. Platform-specific setup

#### Android

The plugin will automatically add the required permissions to your `AndroidManifest.xml`. Make sure to handle runtime permissions in your app:

```typescript
import { AppSharing } from 'capacitor-app-sharing-plugin';

// Request permissions before using the plugin
const requestPermissions = async () => {
  // Request storage permissions for Android 6.0+
  if (Capacitor.getPlatform() === 'android') {
    // Handle permission requests here
  }
};
```

#### iOS

No additional setup required. The plugin will use iOS's built-in sharing capabilities.

## Usage

### Basic App Sharing

```typescript
import { AppSharing } from 'capacitor-app-sharing-plugin';

// Share an app by package name
const shareApp = async () => {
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
};
```

### Check Sharing Capabilities

```typescript
const checkCapabilities = async () => {
  try {
    const result = await AppSharing.canShareApp();
    
    if (result.canShare) {
      console.log('Available sharing methods:', result.availableMethods);
    } else {
      console.log('Cannot share apps:', result.reason);
    }
  } catch (error) {
    console.error('Error checking capabilities:', error);
  }
};
```

### Get Installed Apps

```typescript
const getApps = async () => {
  try {
    const result = await AppSharing.getInstalledApps();
    
    console.log(`Found ${result.count} installed apps`);
    result.apps.forEach(app => {
      console.log(`- ${app.appName} (${app.packageName}) - ${app.version}`);
    });
  } catch (error) {
    console.error('Error getting installed apps:', error);
  }
};
```

### Advanced Sharing with Custom Options

```typescript
const shareWithCustomOptions = async () => {
  try {
    const result = await AppSharing.shareApp({
      appPackageName: 'com.example.myapp',
      appName: 'My Awesome App',
      appVersion: '2.1.0',
      appSize: '15.2 MB',
      appDescription: 'A fantastic app for productivity',
      shareMethod: 'bluetooth' // or 'wifi-direct', 'file-transfer', 'default'
    });
    
    console.log('Share result:', result);
  } catch (error) {
    console.error('Error:', error);
  }
};
```

## API Reference

### Methods

#### `shareApp(options: ShareAppOptions): Promise<ShareAppResult>`

Shares an app using the specified method.

**Parameters:**
- `options.appPackageName` (string, required): The package name of the app to share
- `options.appName` (string, optional): Display name of the app
- `options.appVersion` (string, optional): Version of the app
- `options.appSize` (string, optional): Size of the app
- `options.appDescription` (string, optional): Description of the app
- `options.shareMethod` (string, optional): Sharing method ('bluetooth', 'wifi-direct', 'file-transfer', 'default')

**Returns:**
- `success` (boolean): Whether the sharing was successful
- `message` (string): Success or error message
- `shareId` (string, optional): Unique identifier for the share operation

#### `canShareApp(): Promise<CanShareAppResult>`

Checks if the device can share apps and what methods are available.

**Returns:**
- `canShare` (boolean): Whether apps can be shared
- `availableMethods` (string[]): List of available sharing methods
- `reason` (string, optional): Reason why sharing is not available

#### `getInstalledApps(): Promise<InstalledAppsResult>`

Gets a list of installed apps on the device.

**Returns:**
- `apps` (AppInfo[]): Array of app information
- `count` (number): Total number of apps

### Types

#### `AppInfo`
```typescript
interface AppInfo {
  packageName: string;
  appName: string;
  version: string;
  size: string;
  installDate: string;
}
```

## Platform Differences

### Android
- Full APK file sharing support
- Access to installed app information
- Multiple sharing methods (Bluetooth, WiFi Direct, file transfer)
- FileProvider integration for secure file sharing

### iOS
- Limited to sharing app information and App Store links
- No direct APK file access due to platform restrictions
- Uses native sharing sheet with AirDrop support
- Social media integration (Facebook, Twitter)

## Permissions

### Android Permissions
- `READ_EXTERNAL_STORAGE`: Read APK files
- `WRITE_EXTERNAL_STORAGE`: Write to external storage
- `INTERNET`: Network access for file transfer
- `BLUETOOTH`: Bluetooth sharing
- `ACCESS_WIFI_STATE`: WiFi Direct sharing

### iOS Permissions
- No additional permissions required
- Uses system sharing capabilities

## Troubleshooting

### Common Issues

1. **Permission Denied**: Ensure all required permissions are granted
2. **File Not Found**: Verify the package name exists and is accessible
3. **Sharing Failed**: Check if the sharing method is supported on the device

### Debug Mode

Enable debug logging to troubleshoot issues:

```typescript
// Enable console logging for debugging
console.log('Plugin loaded:', AppSharing);
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

MIT License - see LICENSE file for details.

## Support

For issues and questions:
- Create an issue on GitHub
- Check the troubleshooting section
- Review the API documentation
