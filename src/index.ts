import { registerPlugin } from '@capacitor/core';

export interface AppSharingPlugin {
  shareApp(options: ShareAppOptions): Promise<ShareAppResult>;
  canShareApp(): Promise<CanShareAppResult>;
  getInstalledApps(): Promise<InstalledAppsResult>;
}

export interface ShareAppOptions {
  appPackageName?: string;
  appName?: string;
  appVersion?: string;
  appSize?: string;
  appDescription?: string;
  shareMethod?: 'bluetooth' | 'wifi-direct' | 'file-transfer' | 'default';
}

export interface ShareAppResult {
  success: boolean;
  message: string;
  shareId?: string;
}

export interface CanShareAppResult {
  canShare: boolean;
  availableMethods: string[];
  reason?: string;
}

export interface InstalledAppsResult {
  apps: AppInfo[];
  count: number;
}

export interface AppInfo {
  packageName: string;
  appName: string;
  version: string;
  size: string;
  installDate: string;
}

const AppSharing = registerPlugin<AppSharingPlugin>('AppSharing');

export * from './definitions';
export { AppSharing };
