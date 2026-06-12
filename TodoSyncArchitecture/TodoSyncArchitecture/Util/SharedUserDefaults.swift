//
//  SharedUserDefaults.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/12/26.
//

import Foundation

enum SharedUserDefaults {
    private static let userDefaults = UserDefaults(suiteName: "group.com.seanveal.Todo")
    
    static func set(value: Any?, key: String) {
        userDefaults?.set(value, forKey: key)
    }
    
    static func get(key: String) -> Any? {
        userDefaults?.object(forKey: key)
    }
}
