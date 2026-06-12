//
//  SyncManager.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/12/26.
//

import Foundation

actor SyncManager {
    private let localDatasource: LocalDatasource
    private let remoteDatasource: RemoteDatasource
    private var isSyncing: Bool = false
    
    init() throws {
        print("Sync Manager initialized")
        self.localDatasource = try TodoLocalDatasource()
        self.remoteDatasource = TodoSyncActor()
        self.setTimer()
    }
    
    private func setTimer() {
        Timer.scheduledTimer(
            withTimeInterval: 5.0,
            repeats: true
        ) { _ in
            print("Sync Fired")
            Task {
                guard await !self.isSyncing else { return }
                try await self.syncWithRemote()
            }
        }
    }
    
    private func syncWithRemote() async throws {
        defer { self.isSyncing = false }
        let syncData = try await localDatasource.readSyncTable()
        guard !syncData.isEmpty else { return }
        for data in syncData {
            switch data.tableStatus {
            case .created:
                try await remoteDatasource.create(todo: data.toTodo())
                break
            case .updated:
                try await remoteDatasource.create(todo: data.toTodo())
                break
            case .deleted:
                try await remoteDatasource.delete(todo: data.toTodo())
                try await localDatasource.deleteSyncEntry(syncData: data)
                break
            }
        }
    }
    
    func forceSync() async throws {
       print("Force sync")
       try await self.syncWithRemote()
    }
}
