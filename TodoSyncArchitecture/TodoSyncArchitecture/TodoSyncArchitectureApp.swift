//
//  TodoSyncArchitectureApp.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import SwiftUI

@main
struct TodoSyncArchitectureApp: App {
    @Environment(\.scenePhase) private var scenePhase
    @State private var syncManager: SyncManager?
    var body: some Scene {
        WindowGroup {
            ContentView()
                .onAppear {
                    syncManager = try? SyncManager()
                }
        }
        .onChange(of: scenePhase) { _, newValue in
            if case .inactive = scenePhase {
                // Don't care
            } else {
                Task {
                    try? await syncManager?.forceSync()
                }
            }
        }
    }
}
