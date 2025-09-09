import Foundation
import Capacitor
import UIKit
import Social

@objc(AppSharingPlugin)
public class AppSharingPlugin: CAPPlugin {
    
    @objc func shareApp(_ call: CAPPluginCall) {
        guard let packageName = call.getString("appPackageName") else {
            call.reject("Package name is required")
            return
        }
        
        let shareMethod = call.getString("shareMethod") ?? "default"
        
        // On iOS, we can't directly access APK files, but we can share app information
        // and provide links to the App Store
        let success = shareAppInfo(packageName: packageName, shareMethod: shareMethod)
        
        var result: [String: Any] = [
            "success": success,
            "message": success ? "App information shared successfully" : "Failed to share app information"
        ]
        
        if success {
            result["shareId"] = "share_\(Int(Date().timeIntervalSince1970))"
        }
        
        call.resolve(result)
    }
    
    @objc func canShareApp(_ call: CAPPluginCall) {
        var availableMethods: [String] = ["default", "file-transfer"]
        
        // Check if social sharing is available
        if SLComposeViewController.isAvailable(forServiceType: SLServiceTypeFacebook) ||
           SLComposeViewController.isAvailable(forServiceType: SLServiceTypeTwitter) {
            availableMethods.append("social")
        }
        
        // Check if AirDrop is available (iOS 7+)
        if #available(iOS 7.0, *) {
            availableMethods.append("airdrop")
        }
        
        let result: [String: Any] = [
            "canShare": true,
            "availableMethods": availableMethods
        ]
        
        call.resolve(result)
    }
    
    @objc func getInstalledApps(_ call: CAPPluginCall) {
        // On iOS, we can't get a list of all installed apps due to privacy restrictions
        // We can only get information about our own app
        let result: [String: Any] = [
            "apps": [],
            "count": 0
        ]
        
        call.resolve(result)
    }
    
    private func shareAppInfo(packageName: String, shareMethod: String) -> Bool {
        let appName = getAppName(for: packageName)
        let appStoreLink = getAppStoreLink(for: packageName)
        
        let shareText = "Check out \(appName) on the App Store: \(appStoreLink)"
        
        switch shareMethod {
        case "social":
            return shareViaSocial(shareText: shareText)
        case "airdrop":
            return shareViaAirDrop(shareText: shareText)
        default:
            return shareViaDefault(shareText: shareText)
        }
    }
    
    private func shareViaSocial(shareText: String) -> Bool {
        // Try to share via available social platforms
        if SLComposeViewController.isAvailable(forServiceType: SLServiceTypeFacebook) {
            if let facebookVC = SLComposeViewController(forServiceType: SLServiceTypeFacebook) {
                facebookVC.setInitialText(shareText)
                DispatchQueue.main.async {
                    self.bridge?.viewController?.present(facebookVC, animated: true)
                }
                return true
            }
        }
        
        if SLComposeViewController.isAvailable(forServiceType: SLServiceTypeTwitter) {
            if let twitterVC = SLComposeViewController(forServiceType: SLServiceTypeTwitter) {
                twitterVC.setInitialText(shareText)
                DispatchQueue.main.async {
                    self.bridge?.viewController?.present(twitterVC, animated: true)
                }
                return true
            }
        }
        
        // Fallback to default sharing
        return shareViaDefault(shareText: shareText)
    }
    
    private func shareViaAirDrop(shareText: String) -> Bool {
        let activityVC = UIActivityViewController(activityItems: [shareText], applicationActivities: nil)
        
        // Exclude some activity types that don't make sense for app sharing
        activityVC.excludedActivityTypes = [
            .assignToContact,
            .addToReadingList,
            .openInIBooks,
            .markupAsPDF
        ]
        
        DispatchQueue.main.async {
            self.bridge?.viewController?.present(activityVC, animated: true)
        }
        
        return true
    }
    
    private func shareViaDefault(shareText: String) -> Bool {
        let activityVC = UIActivityViewController(activityItems: [shareText], applicationActivities: nil)
        
        DispatchQueue.main.async {
            self.bridge?.viewController?.present(activityVC, animated: true)
        }
        
        return true
    }
    
    private func getAppName(for packageName: String) -> String {
        // Try to get the app name from the bundle identifier
        if let appName = Bundle.main.object(forInfoDictionaryKey: "CFBundleDisplayName") as? String {
            return appName
        }
        
        if let appName = Bundle.main.object(forInfoDictionaryKey: "CFBundleName") as? String {
            return appName
        }
        
        return packageName
    }
    
    private func getAppStoreLink(for packageName: String) -> String {
        // Generate App Store link based on bundle identifier
        return "https://apps.apple.com/app/\(packageName)"
    }
}
