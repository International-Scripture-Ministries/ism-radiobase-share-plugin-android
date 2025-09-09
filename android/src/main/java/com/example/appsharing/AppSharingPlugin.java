package com.example.appsharing;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.core.content.FileProvider;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@CapacitorPlugin(name = "AppSharing")
public class AppSharingPlugin extends Plugin {

    private static final String TAG = "AppSharingPlugin";

    @PluginMethod
    public void shareApp(PluginCall call) {
        try {
            String packageName = call.getString("appPackageName");
            String shareMethod = call.getString("shareMethod", "default");

            if (packageName == null || packageName.isEmpty()) {
                call.reject("Package name is required");
                return;
            }

            // Get the APK file path
            String apkPath = getApkPath(packageName);
            if (apkPath == null) {
                call.reject("Could not find APK file for package: " + packageName);
                return;
            }

            // Share the APK file
            boolean success = shareApkFile(apkPath, packageName, shareMethod);
            
            JSObject result = new JSObject();
            result.put("success", success);
            result.put("message", success ? "App shared successfully" : "Failed to share app");
            if (success) {
                result.put("shareId", "share_" + System.currentTimeMillis());
            }
            
            call.resolve(result);
            
        } catch (Exception e) {
            Log.e(TAG, "Error sharing app", e);
            call.reject("Error sharing app: " + e.getMessage());
        }
    }

    @PluginMethod
    public void canShareApp(PluginCall call) {
        try {
            JSObject result = new JSObject();
            result.put("canShare", true);
            
            List<String> availableMethods = new ArrayList<>();
            availableMethods.add("default");
            availableMethods.add("file-transfer");
            
            // Check if Bluetooth is available
            if (getContext().getPackageManager().hasSystemFeature("android.hardware.bluetooth")) {
                availableMethods.add("bluetooth");
            }
            
            // Check if WiFi Direct is available (Android 4.0+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
                availableMethods.add("wifi-direct");
            }
            
            result.put("availableMethods", availableMethods);
            call.resolve(result);
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking share capabilities", e);
            call.reject("Error checking share capabilities: " + e.getMessage());
        }
    }

    @PluginMethod
    public void getInstalledApps(PluginCall call) {
        try {
            PackageManager pm = getContext().getPackageManager();
            List<PackageInfo> packages = pm.getInstalledPackages(0);
            
            List<JSObject> apps = new ArrayList<>();
            for (PackageInfo packageInfo : packages) {
                // Only include user-installed apps (not system apps)
                if ((packageInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                    JSObject app = new JSObject();
                    app.put("packageName", packageInfo.packageName);
                    app.put("appName", packageInfo.applicationInfo.loadLabel(pm).toString());
                    app.put("version", packageInfo.versionName != null ? packageInfo.versionName : "Unknown");
                    app.put("size", getAppSize(packageInfo));
                    app.put("installDate", getInstallDate(packageInfo));
                    apps.add(app);
                }
            }
            
            JSObject result = new JSObject();
            result.put("apps", apps);
            result.put("count", apps.size());
            call.resolve(result);
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting installed apps", e);
            call.reject("Error getting installed apps: " + e.getMessage());
        }
    }

    private String getApkPath(String packageName) {
        try {
            PackageManager pm = getContext().getPackageManager();
            ApplicationInfo appInfo = pm.getApplicationInfo(packageName, 0);
            return appInfo.sourceDir;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Package not found: " + packageName, e);
            return null;
        }
    }

    private boolean shareApkFile(String apkPath, String packageName, String shareMethod) {
        try {
            File apkFile = new File(apkPath);
            if (!apkFile.exists()) {
                Log.e(TAG, "APK file does not exist: " + apkPath);
                return false;
            }

            // Copy APK to a temporary location that FileProvider can access
            File tempDir = new File(getContext().getCacheDir(), "apk_sharing");
            if (!tempDir.exists()) {
                tempDir.mkdirs();
            }
            
            File tempApkFile = new File(tempDir, packageName + ".apk");
            
            // Copy the APK file
            java.nio.file.Files.copy(apkFile.toPath(), tempApkFile.toPath(), 
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            
            Log.d(TAG, "APK copied to temp location: " + tempApkFile.getAbsolutePath());

            // Create content URI using FileProvider with the temp file
            Uri apkUri = FileProvider.getUriForFile(
                getContext(),
                getContext().getPackageName() + ".fileprovider",
                tempApkFile
            );

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/vnd.android.package-archive");
            shareIntent.putExtra(Intent.EXTRA_STREAM, apkUri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Sharing APK: " + packageName);
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Here's the APK file for " + packageName);
            
            // Grant temporary permissions
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            // Start the sharing activity
            getContext().startActivity(Intent.createChooser(shareIntent, "Share APK"));
            
            // Clean up temp file after a delay
            tempApkFile.deleteOnExit();
            
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error sharing APK file", e);
            return false;
        }
    }

    private String getAppSize(PackageInfo packageInfo) {
        try {
            File apkFile = new File(packageInfo.applicationInfo.sourceDir);
            long sizeInBytes = apkFile.length();
            long sizeInMB = sizeInBytes / (1024 * 1024);
            return sizeInMB + " MB";
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private String getInstallDate(PackageInfo packageInfo) {
        try {
            File apkFile = new File(packageInfo.applicationInfo.sourceDir);
            long lastModified = apkFile.lastModified();
            return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new java.util.Date(lastModified));
        } catch (Exception e) {
            return "Unknown";
        }
    }
}
