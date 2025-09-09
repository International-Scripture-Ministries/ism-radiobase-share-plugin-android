#import <Foundation/Foundation.h>
#import <Capacitor/Capacitor.h>

// Define the plugin using the CAP_PLUGIN macro
CAP_PLUGIN(AppSharingPlugin, "AppSharing",
           CAP_PLUGIN_METHOD(shareApp, CAPPluginReturnPromise);
           CAP_PLUGIN_METHOD(canShareApp, CAPPluginReturnPromise);
           CAP_PLUGIN_METHOD(getInstalledApps, CAPPluginReturnPromise);
)
