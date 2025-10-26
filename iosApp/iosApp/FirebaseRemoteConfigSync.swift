import SwiftUI
import FirebaseRemoteConfig
import shared

/// Bridge to sync Firebase Remote Config with Kotlin shared module
class FirebaseRemoteConfigSync {
    private let remoteConfig = RemoteConfig.remoteConfig()
    
    init() {
        let settings = RemoteConfigSettings()
        settings.minimumFetchInterval = 3600
        remoteConfig.configSettings = settings
        
        let defaults: [String: NSObject] = [
            "dark_theme_enabled": NSNumber(value: true)
        ]
        remoteConfig.setDefaults(defaults as [String: NSObject])
    }
    
    func fetchAndActivate() {
        remoteConfig.fetchAndActivate { status, error in
            if status == .successFetchedFromRemote || status == .successUsingPreFetchedData {
                print("Firebase Remote Config fetched successfully")
                self.syncToKotlin()
            } else if let error = error {
                print("Firebase Remote Config error: \(error.localizedDescription)")
            }
        }
    }
    
    func syncToKotlin() {
        let darkThemeEnabled = getBoolean(key: "dark_theme_enabled", defaultValue: true)
        print("Syncing 'dark_theme_enabled' = \(darkThemeEnabled) to Kotlin")
        let manager = RemoteConfigManager_iosKt.createRemoteConfigManager()
        manager.syncRemoteConfigValue(key: "dark_theme_enabled", value: darkThemeEnabled)
    }
    
    func getBoolean(key: String, defaultValue: Bool) -> Bool {
        let configValue = remoteConfig.configValue(forKey: key)
        return configValue.source == .remote ? configValue.boolValue : defaultValue
    }
}

